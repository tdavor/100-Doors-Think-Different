package com.kutija.thinkdifferent

import java.util.Locale

/** Snapshots keep a code stable even if the battery or clock changes mid-puzzle. */
data class DeviceSnapshot(
    val battery:Int?, val plugged:Boolean?, val hour:Int, val minute:Int, val day:Int,
    val weekday:String, val shape:String, val dark:Boolean, val airplane:Boolean?, val ringer:String?
) {
    fun answer(level:Int):String? = when(level){
        41 -> battery?.toString() ?: "Unknown"
        42 -> plugged?.let{if(it)"Plugged in" else "Unplugged"} ?: "Unknown"
        43 -> two(hour)
        44 -> two(minute)
        47 -> ringer ?: "Unknown"
        55 -> day.toString()
        56 -> weekday
        57 -> shape
        58 -> if(dark)"Dark" else "Light"
        59 -> airplane?.let{if(it)"On" else "Off"} ?: "Unknown"
        60 -> "${(battery ?: 0)%10}${minute%10}"
        else -> null
    }
    fun accepts(level:Int,input:String):Boolean {
        val expected=answer(level)?:return false
        return if(level in setOf(41,55)&&expected!="Unknown") input.toIntOrNull()==expected.toInt() else input.trim().equals(expected,ignoreCase=true)
    }
    companion object { fun two(n:Int)=String.format(Locale.ROOT,"%02d",n) }
}
object DeviceRules {
    fun elapsedWindow(ms:Long)=ms in 5000L..6999L
    fun roundSecond(second:Int)=second in 0..59&&second%10==0
    fun darkEnough(lux:Float,target:Float)=lux.isFinite()&&lux<=target
    fun brightEnough(lux:Float,target:Float)=lux.isFinite()&&lux>=target
    fun quiet(volume:Int)=volume==0
    fun changedVolume(volume:Int,initial:Int)=volume!=initial
}
