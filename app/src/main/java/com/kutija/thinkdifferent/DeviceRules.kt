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
    fun challengeAnswer(level:Int):String? = when(level){
        41 -> battery?.let{when(it){in 0..24->"0–24%";in 25..49->"25–49%";in 50..74->"50–74%";else->"75–100%"}} ?: "Unknown"
        43 -> when(hour){in 0..5->"00–05";in 6..11->"06–11";in 12..17->"12–17";else->"18–23"}
        44 -> when(minute){in 0..14->"00–14";in 15..29->"15–29";in 30..44->"30–44";else->"45–59"}
        55 -> when(day){in 1..10->"1–10";in 11..20->"11–20";in 21..30->"21–30";else->"31"}
        else -> answer(level)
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
