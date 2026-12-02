package com.kutija.thinkdifferent

data class MasterStep(val prompt:String,val display:String,val kind:String,val answer:String,val options:List<String> = emptyList())

object MasterRules {
    private val rooms=mapOf(
        81 to listOf(MasterStep("Finish the pattern", "3   6   12   ?", "text", "24", listOf()), MasterStep("Read backwards", "NEPO", "text", "OPEN", listOf())),
        82 to listOf(MasterStep("Move the cover", "KEEP OUT", "drag", "drag", listOf()), MasterStep("Enter the revealed code", "431", "text", "431", listOf())),
        83 to listOf(MasterStep("Choose the ink color", "RED", "green", "GREEN", listOf("RED", "GREEN", "BLUE")), MasterStep("Choose the ink color", "BLUE", "red", "RED", listOf("RED", "GREEN", "BLUE"))),
        84 to listOf(MasterStep("Memorize the order", "● ■ ▲", "memory", "●", listOf("●", "■", "▲")), MasterStep("Second symbol", "?", "choice", "■", listOf("▲", "●", "■")), MasterStep("Third symbol", "?", "choice", "▲", listOf("▲", "■", "●"))),
        85 to listOf(MasterStep("Make both sides equal", "6 + ? = 10", "text", "4", listOf()), MasterStep("Touch the symbol of balance", "6 + 4 = 10", "choice", "=", listOf("+", "=", "10"))),
        86 to listOf(MasterStep("Smallest", "5   -3   0", "choice", "-3", listOf("5", "-3", "0")), MasterStep("Next smallest", "5   0", "choice", "0", listOf("5", "0")), MasterStep("Last", "5", "choice", "5", listOf("5"))),
        87 to listOf(MasterStep("Hold the seal", "HOLD", "hold", "hold", listOf()), MasterStep("Tap only when green", "WAIT FOR GREEN", "timing", "timing", listOf())),
        88 to listOf(MasterStep("Do the opposite", "→", "left", "left", listOf()), MasterStep("Reverse the digits", "123", "text", "321", listOf())),
        89 to listOf(MasterStep("Count the holes", "8 8 0 6", "text", "6", listOf()), MasterStep("Double the result", "6 × 2", "text", "12", listOf())),
        90 to listOf(MasterStep("Find the real key", "EXIT", "hidden", "hidden", listOf()), MasterStep("Use the key", "KEY ✓", "choice", "OPEN", listOf("LOCK", "OPEN", "EXIT"))),
        91 to listOf(MasterStep("First switch", "3   1   2", "choice", "1", listOf("3", "1", "2")), MasterStep("Second switch", "3   2", "choice", "2", listOf("3", "2")), MasterStep("Final switch", "3", "choice", "3", listOf("3"))),
        92 to listOf(MasterStep("Remove the dust", "DUST", "wipe", "wipe", listOf()), MasterStep("Reverse the message", "TIXE", "text", "EXIT", listOf())),
        93 to listOf(MasterStep("Find the corner mark", "LOOK CLOSER", "corner", "corner", listOf()), MasterStep("Use the hidden number", "9", "text", "9", listOf())),
        94 to listOf(MasterStep("Hold the lock", "LOCK", "hold", "hold", listOf()), MasterStep("Complete the sequence", "1  1  2  3  5  8  13  ?", "text", "21", listOf())),
        95 to listOf(MasterStep("Read the shapes", "■ ▲ ●   (●=1 ■=4 ▲=3)", "text", "431", listOf()), MasterStep("Read in reverse", "● ▲ ■", "text", "134", listOf())),
        96 to listOf(MasterStep("Remember the code", "583", "memoryText", "583", listOf()), MasterStep("Wait for the right moment", "WAIT FOR GREEN", "timing", "timing", listOf())),
        97 to listOf(MasterStep("Unscramble", "YEK", "text", "KEY", listOf()), MasterStep("Unscramble", "OROD", "text", "DOOR", listOf())),
        98 to listOf(MasterStep("Connect start and finish", "START → FINISH", "connect", "connect", listOf()), MasterStep("Enter the path code", "2   4   6", "text", "246", listOf())),
        99 to listOf(MasterStep("Read the ink", "GREEN", "blue", "BLUE", listOf("GREEN", "RED", "BLUE")), MasterStep("Find the corner", "LOOK CLOSER", "corner", "corner", listOf()), MasterStep("Enter the door number", "DOOR ?", "text", "99", listOf())),
        100 to listOf(MasterStep("Move the final sign", "NOTHING HERE", "drag", "drag", listOf()), MasterStep("Reverse the final number", "100", "text", "001", listOf()), MasterStep("Open the last lock", "WAIT FOR GREEN", "timing", "timing", listOf()))
    )
    fun steps(level:Int):List<MasterStep> = rooms[level].orEmpty()
    fun accepts(level:Int,index:Int,value:String):Boolean = steps(level).getOrNull(index)?.answer?.equals(value.trim(),ignoreCase=true)==true
    fun green(elapsedMs:Long):Boolean = elapsedMs>=0 && elapsedMs%3500L in 2200L..3199L
}
