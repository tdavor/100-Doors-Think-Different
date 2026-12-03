package com.kutija.thinkdifferent

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioManager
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
    var calibrating by mutableStateOf(false)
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
                val rate=CloseBreathRules.RATE
                val min=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
                require(min>0)
                val audio=context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager
                val raw=audio.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED)=="true"
                val source=if(raw)MediaRecorder.AudioSource.UNPROCESSED else MediaRecorder.AudioSource.MIC
                val recorder=AudioRecord(source,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,max(min,6400))
                try{
                    check(recorder.state==AudioRecord.STATE_INITIALIZED)
                    recorder.startRecording()
                    check(recorder.recordingState==AudioRecord.RECORDSTATE_RECORDING)
                    withContext(Dispatchers.Main){state.listening=true}
                    val buffer=ShortArray(CloseBreathRules.FRAME)
                    val gate=CloseBreathRules.Gate()
                    var filled=0;var cleared=false;var errors=0
                    withContext(Dispatchers.Main){state.calibrating=true;state.progress=0f}
                    while(isActive){
                        val n=recorder.read(buffer,filled,buffer.size-filled,AudioRecord.READ_NON_BLOCKING)
                        if(n<0){if(++errors>=10)error("Microphone read failed");delay(30);continue}
                        if(n==0){delay(15);continue}
                        errors=0;filled+=n
                        if(filled<buffer.size){delay(10);continue}
                        filled=0
                        val active=withContext(Dispatchers.Main){currentClearing}
                        if(!active||cleared){buffer.fill(0);continue}
                        val frame=CloseBreathRules.measure(buffer)
                        val blowing=gate.accept(frame)
                        withContext(Dispatchers.Main){
                            if(currentClearing&&!cleared){
                                state.calibrating=gate.calibrating
                                state.airflow=if(blowing)1f else 0f
                                if(blowing)state.turns+=.24f
                                state.progress=gate.progress
                                if(gate.complete){cleared=true;currentClear()}
                            }
                        }
                        buffer.fill(0)
                    }
                }finally{runCatching{recorder.stop()};recorder.release()}
            }
        }catch(e:CancellationException){throw e}
        catch(e:Exception){state.failed=true}
        finally{state.listening=false;state.airflow=0f;state.calibrating=false}
    }
    return state
}
@Composable fun PaperStormControls(state:PaperStormState,clearing:Boolean,prop:String="PAPER",onClear:()->Unit){
    Column(Modifier.fillMaxWidth(),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){
        if(clearing){
            LText(when(prop){"DUST"->"Clear the dust without touching it.";"CANDLE"->"The flame flickers in the breeze.";"FAN"->"The fan needs a gust of air.";else->"Move the papers without touching them."},fontSize=14.sp)
            if(!state.alternate)LinearProgressIndicator(progress={state.progress},modifier=Modifier.fillMaxWidth().padding(vertical=6.dp))
        }
        if(state.listening&&clearing&&state.calibrating)LText("Calibrating background noise…",fontSize=12.sp)
        if(state.listening&&clearing&&!state.calibrating&&state.airflow<=.15f)LText("Blow gently close to the microphone for 1.5 seconds.",fontSize=12.sp)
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
