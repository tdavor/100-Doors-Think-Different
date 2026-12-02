package com.kutija.thinkdifferent

object MindRules {
    private val answers=mapOf(61 to "BLUE", 62 to "circle", 63 to "32", 64 to "12", 65 to "OPEN", 66 to "right", 67 to "-4", 68 to "circle", 69 to "drag", 70 to "6", 71 to "K", 72 to "SAME", 73 to "O", 74 to "hidden", 75 to "erase", 76 to "3+3=9", 77 to "729", 78 to "5", 79 to "word", 80 to "OPEN")
    fun accepts(level:Int,input:String):Boolean {
        val expected=answers[level]?:return false
        return if(level in setOf(63,64,70,78))input.trim().toIntOrNull()==expected.toInt() else input.trim().equals(expected,ignoreCase=true)
    }
}
