package com.kutija.thinkdifferent

import java.time.LocalDate
import kotlin.random.Random

object AdventureRules {
    val worlds=listOf("Enchanted Forest","Ancient Temple","Secret Laboratory","Magic Castle","Beyond the Portal")
    val bosses=setOf(20,40,60,80,100)
    val hiddenDoors=setOf(7,14,24,33,46,57,68,76,88,96)
    fun world(n:Int)=((n-1)/20).coerceIn(0,4)
    fun reward(n:Int,first:Boolean)=if(!first)0 else if(n in bosses)5 else 1
    fun streak(days:Set<String>,date:LocalDate):Int{
        var d=date;var count=0
        while(d.toString() in days){count++;d=d.minusDays(1)}
        return count
    }
    fun dailyReward(days:Set<String>,date:LocalDate):Int{
        if(date.toString() in days)return 0
        val s=streak(days+date.toString(),date)
        return 2+if(s%7==0)5 else 0
    }
    fun dailyPattern(date:LocalDate)=Random(date.toEpochDay()).let{r->List(5){r.nextInt(4)}}
    fun wheel(date:LocalDate)=listOf(1,2,1,3,1,2,5,1)[Random(date.toEpochDay() xor 78231L).nextInt(8)]
    fun secretUnlocked(id:Int,done:Set<Int>)=id in 1..5&&id*20 in done
    fun secretCode(id:Int)=listOf(2,0,3,1).map{(it+id)%4}
}
