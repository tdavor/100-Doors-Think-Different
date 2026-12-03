package com.kutija.thinkdifferent

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

internal object MicrophonePreferences {
    private const val PREFS="doors_device_permissions_v1"
    fun prefs(context:Context)=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
    fun useTouch(context:Context)=prefs(context).getBoolean("touch_alternative",false)
    fun setTouch(context:Context,value:Boolean){prefs(context).edit().putBoolean("touch_alternative",value).apply()}
    fun hasMicrophone(context:Context)=context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    fun granted(context:Context)=context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED
}

internal class MicrophoneSetupState(context:Context){
    private val pref=MicrophonePreferences.prefs(context)
    val available=MicrophonePreferences.hasMicrophone(context)
    var granted by mutableStateOf(MicrophonePreferences.granted(context));internal set
    var useTouch by mutableStateOf(MicrophonePreferences.useTouch(context));internal set
    var prompt by mutableStateOf(available&&!granted&&!pref.getBoolean("introduced",false));internal set
    var requesting by mutableStateOf(false);internal set
    var request:()->Unit={}
    fun acknowledge(){pref.edit().putBoolean("introduced",true).apply();prompt=false}
    fun refresh(context:Context){
        granted=MicrophonePreferences.granted(context)
        if(granted&&prompt)acknowledge()
    }
    fun setTouchMode(context:Context,value:Boolean){MicrophonePreferences.setTouch(context,value);useTouch=value}
}

@Composable internal fun rememberMicrophoneSetup():MicrophoneSetupState{
    val ctx=LocalContext.current
    val state=remember(ctx){MicrophoneSetupState(ctx)}
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->
        state.granted=granted;state.requesting=false;state.acknowledge()
    }
    SideEffect{
        state.request={
            state.acknowledge()
            if(state.available&&!MicrophonePreferences.granted(ctx)){
                state.requesting=true
                try{launcher.launch(Manifest.permission.RECORD_AUDIO)}
                catch(_:Exception){state.requesting=false;state.refresh(ctx)}
            }else state.refresh(ctx)
        }
    }
    DisposableEffect(ctx,state){
        val lifecycle=(ctx as? LifecycleOwner)?.lifecycle
        val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_RESUME)state.refresh(ctx)}
        lifecycle?.addObserver(observer)
        onDispose{lifecycle?.removeObserver(observer)}
    }
    return state
}

@Composable internal fun MicrophoneIntroduction(state:MicrophoneSetupState){
    if(!state.prompt)return
    AlertDialog(
        onDismissRequest={state.acknowledge()},
        title={LText("Optional device access")},
        text={LText("Some puzzles use device features, including the microphone. Audio is processed only on your phone during those puzzles; nothing is saved or sent. If you prefer not to grant access, enable Accessibility alternatives in Settings to use touch controls.")},
        confirmButton={TextButton(onClick=state.request){LText("Allow access")}},
        dismissButton={TextButton(onClick={state.acknowledge()}){LText("Not now")}}
    )
}

@Composable internal fun MicrophoneSettings(state:MicrophoneSetupState){
    val ctx=LocalContext.current
    Spacer(Modifier.height(12.dp))
    LText("Device access",fontSize=19.sp)
    LText(if(!state.available)"No microphone detected" else if(state.granted)"Microphone permission granted" else "Microphone permission not granted",fontSize=13.sp)
    LText("Audio is processed locally for selected puzzles. No audio is saved or sent.",fontSize=12.sp)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Column(Modifier.weight(1f)){
            LText("Accessibility alternatives")
            LText("Show touch alternatives instead of physical device actions in sensor puzzles. Off by default.",fontSize=12.sp)
        }
        Switch(checked=state.useTouch,onCheckedChange={state.setTouchMode(ctx,it)})
    }
    if(state.available)OutlinedButton(onClick={
        runCatching{ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:${ctx.packageName}")))}
    },modifier=Modifier.fillMaxWidth()){LText("Manage microphone permission")}
}
