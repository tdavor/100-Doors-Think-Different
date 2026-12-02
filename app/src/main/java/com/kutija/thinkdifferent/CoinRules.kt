package com.kutija.thinkdifferent

object CoinRules {
    const val START = 10
    const val REWARD = 1
    const val HINT = 5
    fun reward(balance:Int, first:Boolean) = balance + if(first) REWARD else 0
    fun price(owned:Int, requested:Int):Int = if(requested in 1..3 && requested == owned+1) HINT else 0
}
