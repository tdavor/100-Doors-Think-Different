package com.kutija.thinkdifferent

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.*
import kotlin.math.*

/** Shared microphone session for all breath challenges. The session belongs to the whole room, not to an individual lock. */
class PaperStormState {
    var progress by mutableFloatStateOf(0f)
    var airflow by mutableFloatStateOf(0f)
    var turns by mutableFloatStateOf(0f)
    var granted by mutableStateOf(false)
    var listening by mutableStateOf(false)
    var alternate by mutableStateOf(false)
    var failed by mutableStateOf(false)
    var retry by mutableIntStateOf(0)
    var foreground by mutableStateOf(false)
    var requestPermission:()->Unit={}
}
@Composable fun rememberPaperStorm(enabled:Boolean,clearing:Boolean,onClear:()->Unit):PaperStormState {
    val context=LocalContext.current
    val state=remember{PaperStormState().apply{
        granted=context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED
    }}
    val currentClearing by rememberUpdatedState(clearing)
    val currentClear by rememberUpdatedState(onClear)
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->
        state.granted=granted;state.alternate=!granted;state.failed=false
    }
    SideEffect{state.requestPermission={
        state.failed=false;state.alternate=false
        if(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){state.granted=true;state.retry++}
        else launcher.launch(Manifest.permission.RECORD_AUDIO)
    }}
    DisposableEffect(context){
        val lifecycle=(context as? LifecycleOwner)?.lifecycle
        val observer=LifecycleEventObserver{_,event->
            when(event){
                Lifecycle.Event.ON_RESUME->{state.granted=context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED;state.foreground=true}
                Lifecycle.Event.ON_PAUSE,Lifecycle.Event.ON_STOP->state.foreground=false
                else->Unit
            }
        }
        lifecycle?.addObserver(observer)
        state.foreground=lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED)==true
        onDispose{lifecycle?.removeObserver(observer);state.foreground=false}
    }
    // A single continuous microphone session, no timeout. Cancel on completion, navigation,
    // permission change, accessibility alternative, or leaving the foreground.
    LaunchedEffect(enabled,state.granted,state.foreground,state.alternate,state.retry){
        if(!enabled||!state.granted||!state.foreground||state.alternate)return@LaunchedEffect
        state.failed=false
        try{
            withContext(Dispatchers.IO){
                val rate=16000
                val min=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
                require(min>0)
                val recorder=AudioRecord(MediaRecorder.AudioSource.MIC,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,max(min,6400))
                try{
                    check(recorder.state==AudioRecord.STATE_INITIALIZED)
                    recorder.startRecording()
                    check(recorder.recordingState==AudioRecord.RECORDSTATE_RECORDING)
                    withContext(Dispatchers.Main){state.listening=true}
                    val buffer=ShortArray(1600)
                    var baseline=180.0
                    var cleared=false
                    var errors=0
                    while(isActive){
                        val n=recorder.read(buffer,0,buffer.size,AudioRecord.READ_NON_BLOCKING)
                        if(n<0){if(++errors>=10)error("Microphone read failed");delay(30);continue}
                        if(n==0){delay(20);continue}
                        errors=0
                        // Once the key appears, keep the requested session alive but discard samples.
                        val active=withContext(Dispatchers.Main){currentClearing}
                        if(!active||cleared){buffer.fill(0);delay(25);continue}
                        var sum=0.0;var crossings=0
                        for(i in 0 until n){val v=buffer[i].toDouble();sum+=v*v;if(i>0&&(buffer[i]>=0)!=(buffer[i-1]>=0))crossings++}
                        val rms=sqrt(sum/n)
                        val blowing=BreathRules.qualifies(rms,crossings.toDouble()/n,baseline)
                        if(!blowing&&rms<max(500.0,baseline*2.0))baseline=(baseline*.96+rms*.04).coerceIn(80.0,800.0)
                        // Progress accumulates according to captured audio duration, not loop frequency.
                        val delta=n.toFloat()/rate
                        withContext(Dispatchers.Main){
                            if(currentClearing&&!cleared){
                                state.airflow=(state.airflow*.55f+if(blowing).45f else 0f).coerceIn(0f,1f)
                                state.turns+=delta*(.2f+state.airflow*4f)
                                state.progress=(state.progress+if(blowing)delta*.82f else -delta*.025f).coerceIn(0f,1f)
                                if(state.progress>=1f){cleared=true;currentClear()}
                            }
                        }
                        buffer.fill(0)
                        delay(20)
                    }
                }finally{runCatching{recorder.stop()};recorder.release()}
            }
        }catch(e:CancellationException){throw e}
        catch(e:Exception){state.failed=true}
        finally{state.listening=false;state.airflow=0f}
    }
    return state
}
@Composable fun PaperStormControls(state:PaperStormState,clearing:Boolean,prop:String="PAPER",onClear:()->Unit){
    Column(Modifier.fillMaxWidth(),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){
        if(clearing){
            LText(when(prop){"DUST"->"Clear the dust without touching it.";"CANDLE"->"The flame flickers in the breeze.";"FAN"->"The fan needs a gust of air.";else->"Move the papers without touching them."},fontSize=14.sp)
            if(!state.alternate)LinearProgressIndicator(progress={state.progress},modifier=Modifier.fillMaxWidth().padding(vertical=6.dp))
        }
        if(state.listening&&clearing&&state.airflow>.15f)LText("Airflow detected",fontSize=12.sp,color=androidx.compose.ui.graphics.Color(0xFF247E70))
        if(state.listening)LText(if(clearing)"Microphone active" else "Microphone active until the door opens.",fontSize=12.sp,color=androidx.compose.ui.graphics.Color(0xFF247E70))
        if(clearing&&!state.listening&&!state.alternate){
            if(state.failed)LText("Microphone unavailable. Try again or use the alternative.",fontSize=12.sp)
            OutlinedButton(onClick=state.requestPermission){LText(if(state.failed)"Retry microphone" else "Allow microphone access")}
        }
        if(clearing){
            if(!state.alternate)TextButton(onClick={state.alternate=true}){LText("Accessibility alternative")}
            else {
                LText("Simulate airflow (alternative)",fontSize=13.sp)
                Slider(value=state.progress,onValueChange={state.progress=it;state.airflow=it;state.turns=it*5f})
                Button(onClick={state.progress=1f;onClear()},enabled=state.progress>=.95f){LText("Apply")}
            }
        }
        LText("No audio is saved or sent.",fontSize=11.sp)
    }
}
