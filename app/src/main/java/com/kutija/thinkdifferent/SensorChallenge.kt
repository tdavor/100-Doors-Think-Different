package com.kutija.thinkdifferent

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioRecord
import android.media.AudioFormat
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.*
import kotlin.math.*

/** Pure detector: sustained, moderately loud broadband noise, not speech recognition. */
object BreathRules {
    fun qualifies(rms:Double,crossings:Double,baseline:Double)=rms>=max(400.0,baseline*2.7)&&crossings>=.09
}

@Composable fun SensorChallenge(kind:String,illustration:String,enabled:Boolean,onSuccess:()->Unit){
    val ctx=LocalContext.current
    val view=LocalView.current
    val manager=remember{ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager}
    val type=when(kind){"dark"->Sensor.TYPE_LIGHT;"near"->Sensor.TYPE_PROXIMITY;"tilt","shake","faceup","facedown","rotate"->Sensor.TYPE_ACCELEROMETER;else->null}
    val sensor=remember(kind){type?.let{manager.getDefaultSensor(it)}}
    var foreground by remember{mutableStateOf(false)}
    var running by remember{mutableStateOf(false)}
    var alternate by remember(kind){mutableStateOf(type!=null&&sensor==null)}
    var progress by remember(kind){mutableFloatStateOf(0f)}
    var phase by remember(kind){mutableIntStateOf(0)}
    var error by remember(kind){mutableStateOf("")}
    var fired by remember(kind){mutableStateOf(false)}
    val complete by rememberUpdatedState(onSuccess)
    val active by rememberUpdatedState(enabled)
    fun finish(){if(!fired&&active){fired=true;running=false;complete()}}
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(granted)running=true else{alternate=true;error="Microphone access declined. Alternative control available."}}
    DisposableEffect(ctx){
        val lifecycle=(ctx as? LifecycleOwner)?.lifecycle
        val observer=LifecycleEventObserver{_,event->when(event){Lifecycle.Event.ON_RESUME->foreground=true;Lifecycle.Event.ON_PAUSE,Lifecycle.Event.ON_STOP->{foreground=false;running=false};else->Unit}}
        lifecycle?.addObserver(observer);foreground=lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED)==true
        onDispose{lifecycle?.removeObserver(observer)}
    }
    DisposableEffect(kind,sensor,alternate,enabled,foreground){
        var baseline=Float.NaN
        var hits=0;var lastHit=0L;var since=0L
        val listener=object:SensorEventListener{
            override fun onAccuracyChanged(s:Sensor?,a:Int){}
            override fun onSensorChanged(e:SensorEvent){
                if(!active||fired||!view.hasWindowFocus())return
                val x=e.values[0]
                when(kind){
                    "dark"->{if(!baseline.isFinite())baseline=x;val goal=(baseline*.30f).coerceAtLeast(3f);if(x<=goal){hits++;progress=(hits/4f).coerceAtMost(1f);if(hits>=4)finish()}else{hits=0;progress=0f}}
                    "near"->{if(x<(sensor?.maximumRange?:5f)){phase=1;progress=.5f}else if(phase==1)finish()}
                    "tilt"->{if(x>6.5f){phase=1;progress=.5f}else if(x< -6.5f&&phase==1)finish()}
                    "faceup","facedown","rotate"->{val (a,b,c)=e.values;val ok=when(kind){"faceup"->c>8.5f&&abs(a)<3&&abs(b)<3;"facedown"->c< -8.5f&&abs(a)<3&&abs(b)<3;else->b< -7f&&abs(a)<5f};val now=android.os.SystemClock.elapsedRealtime();if(ok){if(since==0L)since=now;progress=((now-since)/750f).coerceIn(0f,1f);if(now-since>=750)finish()}else{since=0;progress=0f}}
                    "shake"->{val (a,b,c)=e.values;val now=android.os.SystemClock.elapsedRealtime();if(sqrt(a*a+b*b+c*c)>16.5f&&now-lastHit>150){hits=if(now-lastHit<1300)hits+1 else 1;lastHit=now;progress=(hits/3f).coerceAtMost(1f);if(hits>=3)finish()}}
                }
            }
        }
        if(sensor!=null&&!alternate&&enabled&&foreground)manager.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_GAME)
        onDispose{manager.unregisterListener(listener)}
    }
    LaunchedEffect(kind,running,foreground,enabled,alternate){
        if(kind!="blow"||!running||!foreground||!enabled||alternate)return@LaunchedEffect
        if(ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){running=false;alternate=true;return@LaunchedEffect}
        try{
            val found=withContext(Dispatchers.IO){
                val rate=16000
                val min=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
                require(min>0)
                val recorder=AudioRecord(MediaRecorder.AudioSource.MIC,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,max(min,6400))
                try{
                    check(recorder.state==AudioRecord.STATE_INITIALIZED)
                    recorder.startRecording()
                    val buffer=ShortArray(1600);var baseline=0.0;var blocks=0;var streak=0
                    val deadline=android.os.SystemClock.elapsedRealtime()+18000
                    var success=false
                    while(isActive&&android.os.SystemClock.elapsedRealtime()<deadline){
                        if(!view.hasWindowFocus())break
                        val n=recorder.read(buffer,0,buffer.size)
                        if(n<=0)continue
                        var sum=0.0;var changes=0
                        for(i in 0 until n){val v=buffer[i].toDouble();sum+=v*v;if(i>0&&(buffer[i]>=0)!=(buffer[i-1]>=0))changes++}
                        val rms=sqrt(sum/n);val crossings=changes.toDouble()/n
                        if(blocks<5){baseline+=rms/5;blocks++}else{
                            streak=if(BreathRules.qualifies(rms,crossings,baseline))streak+1 else (streak-1).coerceAtLeast(0)
                            withContext(Dispatchers.Main){progress=(streak/5f).coerceIn(0f,1f)}
                            if(streak>=5){success=true;break}
                        }
                    }
                    success
                }finally{runCatching{recorder.stop()};recorder.release()}
            }
            if(found)finish()else{running=false;error="No sustained airflow-like sound detected. Try again or use the alternative."}
        }catch(e:CancellationException){throw e}
        catch(e:Exception){running=false;alternate=true;error="Microphone unavailable. Alternative control available."}
    }
    val teal=Color(0xFF247E70);val ink=Color(0xFF233449);val gold=Color(0xFFFFC45C)
    Column(horizontalAlignment=Alignment.CenterHorizontally){
        Canvas(Modifier.size(86.dp)){
            val c=Offset(size.width/2,size.height/2);val rad=size.width*.39f
            when(illustration){
                "FAN"->{drawCircle(ink,rad,c);for(i in 0..3){val a=i*PI/2+progress*PI;val end=Offset(c.x+cos(a).toFloat()*rad*.68f,c.y+sin(a).toFloat()*rad*.68f);drawLine(gold,c,end,15.dp.toPx(),cap=androidx.compose.ui.graphics.StrokeCap.Round)};drawCircle(teal,10.dp.toPx(),c)}
                "CANDLE"->{drawLine(ink,Offset(c.x,c.y+10),Offset(c.x,c.y+rad),26.dp.toPx());drawCircle(gold,rad*.48f*(1-progress*.7f),Offset(c.x,c.y-rad*.32f))}
                "EYE"->{drawOval(ink,Offset(5f,c.y-rad*.5f),androidx.compose.ui.geometry.Size(size.width-10,rad));drawCircle(gold,rad*.36f,c);drawCircle(ink,rad*.18f,c)}
                "JAR","TUBE","COMPASS"->{drawCircle(ink,rad,c,style=androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx()));drawCircle(gold,rad*.22f,Offset(c.x+(progress-.5f)*rad,c.y))}
                else->{for(i in 0..4){drawRoundRect(if(i%2==0)gold else teal,Offset(c.x-rad+i*5,c.y-rad*.5f+i*8),androidx.compose.ui.geometry.Size(rad*1.5f,rad*.5f),alpha=(1-progress*.7f).coerceIn(.1f,1f))}}
            }
        }
        LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().padding(vertical=5.dp))
        if(kind=="blow"&&!alternate&&!fired){
            if(running){LText("Listening locally…",fontSize=12.sp);TextButton(onClick={running=false;progress=0f}){LText("Stop")}}
            else OutlinedButton(onClick={error="";progress=0f;if(ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)running=true else permission.launch(Manifest.permission.RECORD_AUDIO)},enabled=enabled){LText("Activate microphone")}
            LText("No audio is saved or sent.",fontSize=11.sp)
        }
        if(!alternate&&!fired)TextButton(onClick={running=false;alternate=true;phase=0;progress=0f}){LText("Accessibility alternative")}
        if(alternate&&!fired){
            when(kind){
                "near","tilt"->Row{OutlinedButton(onClick={phase=1;progress=.5f}){LText(if(kind=="near")"Near" else "Left")};OutlinedButton(onClick={if(phase==1)finish()}){LText(if(kind=="near")"Far" else "Right")}}
                else->{Slider(value=progress,onValueChange={progress=it});Button(onClick={if(progress>=.95f)finish()},enabled=progress>=.95f){LText("Apply")}}
            }
        }
        if(error.isNotBlank())LText(error,fontSize=12.sp)
    }
}
