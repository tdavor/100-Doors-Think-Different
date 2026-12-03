package com.kutija.thinkdifferent

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

private fun snapshot(ctx:Context):DeviceSnapshot {
    val now=LocalDateTime.now()
    val battery=runCatching{ctx.registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))}.getOrNull()
    val level=battery?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1)?:-1
    val scale=battery?.getIntExtra(BatteryManager.EXTRA_SCALE,-1)?:-1
    val plug=battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED,-1)?:-1
    val dm=ctx.resources.displayMetrics
    val audio=ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    return DeviceSnapshot(
        if(level>=0&&scale>0)(level*100/scale).coerceIn(0,100) else null,
        if(plug>=0)plug!=0 else null,now.hour,now.minute,now.dayOfMonth,
        now.dayOfWeek.getDisplayName(TextStyle.FULL,Locale.ENGLISH),
        if(dm.widthPixels<dm.heightPixels)"Tall" else if(dm.widthPixels>dm.heightPixels)"Wide" else "Square",
        ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES,
        runCatching{Settings.Global.getInt(ctx.contentResolver,Settings.Global.AIRPLANE_MODE_ON)!=0}.getOrNull(),
        runCatching{when(audio.ringerMode){AudioManager.RINGER_MODE_NORMAL->"Ring";AudioManager.RINGER_MODE_VIBRATE->"Vibrate";AudioManager.RINGER_MODE_SILENT->"Silent";else->null}}.getOrNull()
    )
}

@Composable
fun DeviceRoom(n:Int,modifier:Modifier,solved:Boolean,embedded:Boolean=false,onSolve:()->Unit){
    val ctx=LocalContext.current
    val view=LocalView.current
    val snap=remember(n){snapshot(ctx)}
    val audio=remember{ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager}
    val manager=remember{ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager}
    val sensorType=when(n){48,49->Sensor.TYPE_LIGHT;50->Sensor.TYPE_PROXIMITY;51->Sensor.TYPE_ACCELEROMETER;else->null}
    val sensor=remember(n){sensorType?.let{manager.getDefaultSensor(it)}}
    val complete by rememberUpdatedState(onSolve)
    val finished by rememberUpdatedState(solved)
    var submitted by remember(n){mutableStateOf(false)}
    fun win(){if(!finished&&!submitted){submitted=true;complete()}}
    var input by remember(n){mutableStateOf("")}
    var wrong by remember(n){mutableStateOf(false)}
    val initialVolume=remember(n){audio.getStreamVolume(AudioManager.STREAM_MUSIC)}
    var volume by remember(n){mutableIntStateOf(initialVolume)}
    val fixed=remember(n){audio.isVolumeFixed||audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)==0}
    var sample by remember(n){mutableFloatStateOf(Float.NaN)}
    var baseline by remember(n){mutableFloatStateOf(Float.NaN)}
    var phase by remember(n){mutableIntStateOf(0)}
    var simulated by remember(n){mutableStateOf(sensorType!=null&&sensor==null||n in 45..46&&fixed)}
    var virtual by remember(n){mutableFloatStateOf(50f)}
    var away by remember(n){mutableStateOf(false)}
    var returned by remember(n){mutableStateOf(false)}
    var elapsed by remember(n){mutableLongStateOf(0L)}
    var second by remember(n){mutableIntStateOf(LocalDateTime.now().second)}
    var start by remember(n){mutableLongStateOf(SystemClock.elapsedRealtime())}
    var sensorLive by remember(n){mutableStateOf(false)}
    val activity=ctx as? Activity
    DisposableEffect(n,activity){
        val old=activity?.volumeControlStream
        if(n in 45..46)activity?.volumeControlStream=AudioManager.STREAM_MUSIC
        onDispose{if(n in 45..46&&old!=null)activity?.volumeControlStream=old}
    }
    DisposableEffect(n,sensor,simulated,solved){
        val listener=object:SensorEventListener{
            override fun onAccuracyChanged(s:Sensor?,accuracy:Int){}
            override fun onSensorChanged(e:SensorEvent){
                if(finished||submitted||!view.hasWindowFocus())return
                val value=e.values[0]
                if(!value.isFinite())return
                sensorLive=true;sample=value
                if(!baseline.isFinite())baseline=value
                when(n){
                    48->if(DeviceRules.darkEnough(value,(baseline*.35f).coerceAtLeast(3f)))win()
                    49->if(DeviceRules.brightEnough(value,(baseline+maxOf(15f,baseline*.3f)).coerceAtMost(sensor?.maximumRange?:Float.MAX_VALUE)))win()
                    50->{val near=value<(sensor?.maximumRange?:5f);if(near)phase=1 else if(phase==1)win()}
                    51->{if(value>6.5f)phase=1 else if(value< -6.5f&&phase==1)win()}
                }
            }
        }
        if(sensor!=null&&!simulated&&!solved)manager.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_UI)
        onDispose{manager.unregisterListener(listener)}
    }
    DisposableEffect(n,ctx){
        val life=(ctx as? LifecycleOwner)?.lifecycle
        val observer=LifecycleEventObserver{_,event->
            if(n==52&&!finished&&!submitted){
                if(event==Lifecycle.Event.ON_STOP)away=true
                if(event==Lifecycle.Event.ON_RESUME&&away)returned=true
            }
        }
        if(n==52)life?.addObserver(observer)
        onDispose{if(n==52)life?.removeObserver(observer)}
    }
    LaunchedEffect(n,solved,simulated){
        while(!solved&&!submitted){
            if(view.hasWindowFocus()){
                if(n in 45..46&&!simulated)volume=audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                if(n==46&&!simulated&&DeviceRules.changedVolume(volume,initialVolume))win()
                if(n==53)elapsed=(SystemClock.elapsedRealtime()-start).coerceAtLeast(0)
                if(n==54)second=LocalDateTime.now().second
            }else if(n==53){start=SystemClock.elapsedRealtime();elapsed=0}
            delay(if(n in 53..54)80L else 200L)
        }
    }
    val darkTarget=if(baseline.isFinite())(baseline*.35f).coerceAtLeast(3f) else 3f
    val brightTarget=if(baseline.isFinite())(baseline+maxOf(15f,baseline*.3f)).coerceAtMost(sensor?.maximumRange?:Float.MAX_VALUE) else 100f
    val numeric=false
    fun choose(value:String){if(snap.challengeAnswer(n)?.equals(value,ignoreCase=true)==true)win()else wrong=true}
    val options=when(n){
        41->listOf("0–24%","25–49%","50–74%","75–100%","Unknown")
        43->listOf("00–05","06–11","12–17","18–23")
        44->listOf("00–14","15–29","30–44","45–59")
        55->listOf("1–10","11–20","21–30","31")
        42->listOf("Plugged in","Unplugged","Unknown")
        47->listOf("Ring","Vibrate","Silent","Unknown")
        56->listOf("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday")
        57->listOf("Tall","Wide","Square")
        58->listOf("Light","Dark")
        59->listOf("On","Off","Unknown")
        else->emptyList()
    }
    val teal=Color(0xFF247E70);val muted=Color(0xFF637180)
    Column((if(embedded)modifier else modifier.verticalScroll(rememberScrollState())).padding(vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
        Surface(shape=RoundedCornerShape(20.dp),color=Color(0xFFFFF2D8),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally){
                if(!embedded) DoorScene(solved=solved,hasKey=false,modifier=Modifier.fillMaxWidth().height(150.dp))
                Text(when(n){
                    41->"BATTERY  •  Select its charge band"
                    42->"POWER SOURCE"
                    43->"CLOCK  •  Which six-hour shift?"
                    44->"CLOCK  •  Which quarter of the hour?"
                    45,46->if(simulated)"ACCESSIBLE VOLUME" else "MEDIA VOLUME  •  $volume"
                    47->"RINGER MODE"
                    48,49->if(simulated)"ACCESSIBLE LIGHT SENSOR" else if(sensorLive)"${sample.toInt()} lx  /  target ${(if(n==48)darkTarget else brightTarget).toInt()} lx" else "Waiting for light sensor…"
                    50->if(phase==1)"NEAR ✓   •   NOW FAR" else "NEAR → FAR"
                    51->if(phase==1)"LEFT ✓   •   NOW RIGHT" else "LEFT → RIGHT"
                    52->if(returned)"WELCOME BACK" else "LEAVE AND RETURN"
                    53->"${elapsed/1000}.${(elapsed%1000)/100} s"
                    54->"SECONDS  •  ${DeviceSnapshot.two(second)}"
                    55->"CALENDAR  •  Which ten-day drawer?"
                    56->"CALENDAR"
                    57->"DISPLAY"
                    58->"SYSTEM THEME"
                    59->"AIRPLANE MODE"
                    60->"BATTERY ${snap.battery?.let{"$it%"}?:"0% (unavailable)"}  •  ${DeviceSnapshot.two(snap.hour)}:${DeviceSnapshot.two(snap.minute)}"
                    else->"DEVICE"
                },textAlign=TextAlign.Center,fontWeight=FontWeight.Bold,color=teal,fontSize=17.sp)
            }
        }
        Spacer(Modifier.height(9.dp))
        if(numeric){
            OutlinedTextField(value=input,onValueChange={v->input=v.filter{it.isDigit()}.take(if(n==41)3 else 2);wrong=false},label={Text("Enter code")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
            Button(onClick={choose(input)},enabled=input.isNotBlank()&&!solved,modifier=Modifier.fillMaxWidth()){Text("Unlock")}
            Text("The answer is fixed when you enter the room. Reset to refresh.",fontSize=11.sp,color=muted)
        }else if(options.isNotEmpty()){
            options.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{o->OutlinedButton(onClick={choose(o)},enabled=!solved,modifier=Modifier.weight(1f)){Text(o)}}}}
            if(n in setOf(41,42,43,44,47,55,56,57,58,59))Text("Use your phone's status or settings, then return. The answer is captured when the room opens.",fontSize=11.sp,color=muted)
        }else when(n){
            45,46->{
                if(simulated){
                    Slider(value=virtual,onValueChange={virtual=it},valueRange=0f..100f)
                    Button(onClick={if(n==45&&virtual<=1f||n==46&&abs(virtual-50f)>=10f)win()else wrong=true},modifier=Modifier.fillMaxWidth()){Text("Check volume")}
                }else{
                    Text("Use the phone's media volume buttons. You can restore the volume after solving.",fontSize=13.sp,textAlign=TextAlign.Center)
                    if(n==45)Button(onClick={if(DeviceRules.quiet(volume))win()else wrong=true},modifier=Modifier.fillMaxWidth()){Text("Tap door")}
                }
            }
            48,49->if(simulated){
                Slider(value=virtual,onValueChange={virtual=it},valueRange=0f..100f)
                Button(onClick={if(n==48&&virtual<=10f||n==49&&virtual>=90f)win()else wrong=true},modifier=Modifier.fillMaxWidth()){Text("Check light")}
            }else Text("Try covering the light sensor or moving toward a brighter indoor spot.",fontSize=13.sp,textAlign=TextAlign.Center)
            50,51->if(simulated){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    OutlinedButton(onClick={phase=1},modifier=Modifier.weight(1f)){Text(if(n==50)"Near" else "Left")}
                    Button(onClick={if(phase==1)win()else wrong=true},modifier=Modifier.weight(1f)){Text(if(n==50)"Far" else "Right")}
                }
            }else Text(if(n==50)"Move your hand near the top of the phone, then away." else "Tilt left and then right.",fontSize=13.sp)
            52->Button(onClick={if(returned)win()else wrong=true},modifier=Modifier.fillMaxWidth()){Text("Tap door")}
            53->{Button(onClick={if(DeviceRules.elapsedWindow(SystemClock.elapsedRealtime()-start))win()else{wrong=true;start=SystemClock.elapsedRealtime();elapsed=0}},modifier=Modifier.fillMaxWidth()){Text("Tap door")};TextButton(onClick={start=SystemClock.elapsedRealtime();elapsed=0;wrong=false}){Text("Restart stopwatch")}}
            54->Button(onClick={if(DeviceRules.roundSecond(LocalDateTime.now().second))win()else wrong=true},modifier=Modifier.fillMaxWidth()){Text("Tap door")}
        }
        if(n in 45..46||sensorType!=null){
            if(!simulated&&!solved)TextButton(onClick={simulated=true;phase=0;virtual=50f;wrong=false}){Text("Accessibility alternative")}
            if(simulated)Text("Alternative controls active",fontSize=11.sp,color=muted)
        }
        if(wrong&&!solved)Text("Not quite. Try again!",color=Color(0xFFB63D45),fontSize=13.sp)
    }
}
