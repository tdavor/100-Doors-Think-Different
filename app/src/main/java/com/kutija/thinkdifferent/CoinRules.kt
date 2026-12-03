package com.kutija.thinkdifferent

object CoinRules {
    const val START = 10
    const val REWARD = 1
    const val SOLVE = 15
    fun solveCost(owned:Int,developer:Boolean=false,completed:Boolean=false):Int =
        if(developer||completed)0 else SOLVE-(1..owned.coerceIn(0,3)).sumOf{hintCost(it)}
    fun canSolve(balance:Int,owned:Int,developer:Boolean=false,completed:Boolean=false):Boolean =
        balance>=solveCost(owned,developer,completed)
    fun reward(balance:Int, first:Boolean) = balance + if(first) REWARD else 0
    fun hintCost(tier:Int):Int = when(tier) { 1 -> 2; 2 -> 3; 3 -> 5; else -> 0 }
    fun price(owned:Int, requested:Int, developer:Boolean=false):Int =
        if(!developer && requested in 1..3 && requested == owned+1) hintCost(requested) else 0
    fun canReveal(balance:Int,owned:Int,requested:Int,developer:Boolean):Boolean =
        requested in 1..3 && requested==owned+1 && balance>=price(owned,requested,developer)
}
