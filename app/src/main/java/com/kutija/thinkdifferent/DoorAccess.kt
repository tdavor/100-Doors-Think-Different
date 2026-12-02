package com.kutija.thinkdifferent

object DoorAccess {
    fun allowed(n:Int,total:Int,done:Set<Int>,developer:Boolean):Boolean =
        n in 1..total && (developer || n==1 || n in done || (n-1) in done)
}
