package com.kutija.thinkdifferent

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.DataOutputStream
import java.io.BufferedOutputStream
import kotlin.math.*

/** Original, deterministic ambient music. No bundled third-party recording or network access. */
private object AmbientScore {
    private const val RATE=22050
    private const val BEAT=.75
    private const val SECONDS=24
    private fun hz(note:Int)=440.0*2.0.pow((note-69)/12.0)
    private fun DataOutputStream.le16(v:Int){writeByte(v and 255);writeByte((v ushr 8) and 255)}
    private fun DataOutputStream.le32(v:Int){le16(v and 65535);le16(v ushr 16)}
    suspend fun prepare(ctx:Context,world:Int):File {
        val job=currentCoroutineContext()
        val dir=File(ctx.cacheDir,"sound").apply{mkdirs()}
        val file=File(dir,"ambient-world-${world}-v2.wav")
        val count=RATE*SECONDS
        if(file.length()==44L+count*2)return file
        val samples=DoubleArray(count)
        fun add(note:Int,beat:Double,duration:Double,amp:Double,pad:Boolean){
            val start=(beat*BEAT*RATE).toInt()
            val length=(duration*BEAT*RATE).toInt()
            val f=hz(note+listOf(0,-2,5,3,7)[world.coerceIn(0,4)])
            for(i in 0 until length){
                if(i%4096==0)job.ensureActive()
                val t=i.toDouble()/RATE
                val end=(length-i).toDouble()/RATE
                val envelope=if(pad)min(1.0,t/.55)*min(1.0,end/.85) else min(1.0,t/.025)*exp(-t*2.5)*min(1.0,end/.20)
                val wave=sin(2*PI*f*t)+(.12+world*.035)*sin(2*PI*f*2*t)+.06*sin(2*PI*f*3*t)
                samples[(start+i)%count]+=amp*envelope*wave
            }
        }
        // Eight gentle four-beat chords at 80 BPM; a sparse original bell melody.
        val chords=arrayOf(intArrayOf(48,55,59,64),intArrayOf(45,52,55,60),intArrayOf(41,48,53,57),intArrayOf(43,50,55,59),intArrayOf(48,55,60,64),intArrayOf(45,52,57,60),intArrayOf(41,48,55,57),intArrayOf(43,50,55,62))
        val melody=arrayOf(intArrayOf(72,76,74),intArrayOf(69,72,76),intArrayOf(65,69,72),intArrayOf(67,74,71),intArrayOf(76,79,74),intArrayOf(72,69,76),intArrayOf(69,65,72),intArrayOf(71,74,67))
        chords.forEachIndexed{bar,chord->
            chord.forEachIndexed{i,note->add(note,bar*4.0,4.0,if(i==0).065 else .038,true)}
            melody[bar].forEachIndexed{i,note->add(note,bar*4.0+listOf(.5,1.75,3.0)[i],1.6,.085,false)}
        }
        val tmp=File.createTempFile("ambient-world-${world}-",".tmp",dir)
        try{DataOutputStream(BufferedOutputStream(tmp.outputStream())).use{out->
            out.writeBytes("RIFF");out.le32(36+count*2);out.writeBytes("WAVEfmt ");out.le32(16)
            out.le16(1);out.le16(1);out.le32(RATE);out.le32(RATE*2);out.le16(2);out.le16(16)
            out.writeBytes("data");out.le32(count*2)
            for(i in samples.indices){if(i%4096==0)job.ensureActive();out.le16((samples[i].coerceIn(-1.0,1.0)*32760).toInt())}
        }
        job.ensureActive();check(tmp.renameTo(file));return file
        }finally{tmp.delete()}
    }
}
private class MusicPlayer(private val ctx:Context){
    private val audio=ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val attrs=AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private var player:MediaPlayer?=null
    private var enabled=false
    private var foreground=false
    private var focused=false
    private var closed=false
    private val focus=AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs).setOnAudioFocusChangeListener{change->
        if(!closed)when(change){
            AudioManager.AUDIOFOCUS_GAIN->{focused=true;player?.setVolume(.28f,.28f);if(enabled&&foreground)play()}
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK->player?.setVolume(.07f,.07f)
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT->{focused=false;pause()}
            AudioManager.AUDIOFOCUS_LOSS->{focused=false;pause()}
        }
    }.build()
    fun source(file:File){
        if(closed||player!=null)return
        val p=MediaPlayer()
        try{p.setAudioAttributes(attrs);p.setDataSource(file.absolutePath);p.isLooping=true;p.setVolume(.28f,.28f);p.prepare();player=p;sync()}catch(e:Exception){p.release()}
    }
    fun setEnabled(value:Boolean){enabled=value;sync()}
    fun setForeground(value:Boolean){foreground=value;sync()}
    private fun play(){runCatching{player?.let{if(!it.isPlaying)it.start()}}}
    private fun pause(){runCatching{player?.let{if(it.isPlaying)it.pause()}}}
    private fun sync(){
        if(closed)return
        if(enabled&&foreground&&player!=null){
            if(!focused)focused=audio.requestAudioFocus(focus)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if(focused)play()
        }else{pause();audio.abandonAudioFocusRequest(focus);focused=false}
    }
    fun release(){closed=true;pause();audio.abandonAudioFocusRequest(focus);player?.release();player=null}
}
@Composable fun BackgroundMusic(enabled:Boolean,world:Int=0){
    val ctx=LocalContext.current
    val foreground=rememberGameForeground()
    if(!enabled||!foreground)return
    val controller=remember(ctx,world){MusicPlayer(ctx.applicationContext)}
    DisposableEffect(controller,ctx){
        val lifecycle=(ctx as? LifecycleOwner)?.lifecycle
        val observer=LifecycleEventObserver{_,event->
            when(event){
                Lifecycle.Event.ON_RESUME->controller.setForeground(true)
                Lifecycle.Event.ON_PAUSE,Lifecycle.Event.ON_STOP->controller.setForeground(false)
                else->Unit
            }
        }
        lifecycle?.addObserver(observer)
        controller.setForeground(lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED)==true)
        onDispose{lifecycle?.removeObserver(observer);controller.release()}
    }
    LaunchedEffect(controller,enabled){
        controller.setEnabled(enabled)
        if(enabled){
            try{val file=withContext(Dispatchers.IO){AmbientScore.prepare(ctx.applicationContext,world)};controller.source(file)}
            catch(e:CancellationException){throw e}
            catch(e:Exception){/* Music must never block puzzle gameplay. */}
        }
    }
}
