package com.kutija.thinkdifferent

data class MasterStep(val prompt:String,val display:String,val kind:String,val answer:String,val options:List<String> = emptyList())

object MasterRules {
    private val rooms=mapOf(
        26 to listOf(MasterStep("A pile of paper covers something.", "PAPER", "blow", "blow", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        30 to listOf(MasterStep("Exactly one label is true.", "A: The key is in B.\nB: The key is not in A.\nC: The key is not in B.", "choice", "A", listOf("A", "B", "C")), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        34 to listOf(MasterStep("A sealed jar with a loose key.", "JAR", "shake", "shake", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        38 to listOf(MasterStep("A dusty plaque.", "DUST", "blow", "blow", listOf()), MasterStep("The plaque is readable.", "2, 6, 12, ?\nAdd successive even numbers.", "text", "20", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        40 to listOf(MasterStep("A loose ball in a tube.", "TUBE", "tilt", "tilt", listOf()), MasterStep("Two equal weights balance the safe.", "7 + 7 = ?", "text", "14", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        48 to listOf(MasterStep("The plaque is washed out.", "LIGHT", "dark", "dark", listOf()), MasterStep("The hidden plaque appears.", "4 × 3 + 2 = ?", "text", "14", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        50 to listOf(MasterStep("An eye watches the room.", "EYE", "near", "near", listOf()), MasterStep("A marking appears.", "Three rows of five marks. How many?", "text", "15", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        60 to listOf(MasterStep("A small fan guards the plaque.", "FAN", "blow", "blow", listOf()), MasterStep("The wind exposes the gear ratio.", "6 × 7 = ?", "text", "42", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        69 to listOf(MasterStep("One book blocks the inscription.", "BOOK", "drag", "drag", listOf()), MasterStep("A=1, B=2…", "AB → 12\nCD → 34\nFH → ?", "text", "68", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        75 to listOf(MasterStep("A candle burns in front of a plaque.", "CANDLE", "blow", "blow", listOf()), MasterStep("A number is carved in wax.", "A square has side 6. What is its area?", "text", "36", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        80 to listOf(MasterStep("The needle is stuck.", "COMPASS", "tilt", "tilt", listOf()), MasterStep("A=1, B=2…", "N E → ?\nJoin the positions without spaces.", "text", "145", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        81 to listOf(MasterStep("A three-digit combination.", "First = twice last.\nMiddle = last + 1.\nDigits sum to 9.", "text", "432", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        82 to listOf(MasterStep("Exactly one statement is true.", "A: The key is in C.\nB: The key is not in C.\nC: The key is not in C.", "choice", "C", listOf("A", "B", "C")), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        83 to listOf(MasterStep("A motionless windmill.", "FAN", "blow", "blow", listOf()), MasterStep("A plaque turns into view.", "4, 9, 16, 25, 36, ?", "text", "49", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        84 to listOf(MasterStep("The four lamps have weights 8, 4, 2, 1.", "●  ○  ●  ●\n8   4   2   1", "text", "11", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        85 to listOf(MasterStep("The luminous ink is invisible.", "LIGHT", "dark", "dark", listOf()), MasterStep("The ink appears.", "A=1, B=2…\n11 — 5 — 25", "text", "KEY", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        86 to listOf(MasterStep("Each balance shows which side is heavier.", "A > B\nC > A\nB > D", "choice", "C", listOf("A", "B", "C", "D")), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        87 to listOf(MasterStep("A note is taped to the clock.", "3:00 + three quarter-turns of the minute hand.\nEnter HMM.", "text", "345", listOf()), MasterStep("The seal has a tiny hourglass.", "SEAL", "hold", "hold", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        88 to listOf(MasterStep("A loose metal plate.", "PLATE", "drag", "drag", listOf()), MasterStep("The mirror inscription.", "Read from right to left: 6293", "text", "3926", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        89 to listOf(MasterStep("All rows and columns have the same sum.", "2  7  6\n9  5  1\n?  3  4", "text", "8", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        90 to listOf(MasterStep("A mechanical eye guards the key.", "EYE", "near", "near", listOf()), MasterStep("A note from the factory.", "5 machines make 5 keys in 5 minutes.\nHow many minutes for 10 machines to make 10 keys?", "text", "5", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        91 to listOf(MasterStep("A sequence is carved in stone.", "2, 5, 10, 13, ?", "text", "26", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        92 to listOf(MasterStep("Dust covers the formula.", "DUST", "blow", "blow", listOf()), MasterStep("A formula emerges.", "3 + 4 × 5 − 6", "text", "17", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        93 to listOf(MasterStep("Choose the two active switches.", "Exactly two ON.\nA is OFF.\nA and B cannot both be ON.", "choice", "BC", listOf("AB", "AC", "BC")), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        94 to listOf(MasterStep("A metal ball in a curved channel.", "TUBE", "tilt", "tilt", listOf()), MasterStep("A small equation is exposed.", "3 × ? + 7 = 34", "text", "9", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        95 to listOf(MasterStep("The example reveals the cipher.", "DBU → CAT\nEPPS → ?", "text", "DOOR", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        96 to listOf(MasterStep("A four-symbol flash. ▲=3 ●=1 ■=4 ◆=2.", "▲ ● ■ ◆", "memoryText", "3142", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        97 to listOf(MasterStep("A boat takes you and one item.", "Wolf, goat, cabbage.\nNever leave wolf with goat or goat with cabbage.\nMinimum crossings to move all three?", "text", "7", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        98 to listOf(MasterStep("A small fan guards the airlock.", "FAN", "blow", "blow", listOf()), MasterStep("A light-sensitive seal.", "LIGHT", "dark", "dark", listOf()), MasterStep("The final code is engraved.", "2³ + 3² = ?", "text", "17", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        99 to listOf(MasterStep("Use digits 1, 2, 3, 4 once each.", "First = 3.\nSecond = twice last.\nThird = 4.", "text", "3241", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf())),
        100 to listOf(MasterStep("A dormant fan.", "FAN", "blow", "blow", listOf()), MasterStep("A light-sensitive panel.", "LIGHT", "dark", "dark", listOf()), MasterStep("The final lock's inscription.", "First = twice last.\nMiddle = last + 3.\nDigits sum to 15.", "text", "663", listOf()), MasterStep("The lock is still closed.", "", "key", "key", listOf()))
    )
    fun steps(level:Int):List<MasterStep> = rooms[level].orEmpty()
    fun accepts(level:Int,index:Int,value:String):Boolean = steps(level).getOrNull(index)?.answer?.equals(value.trim(),ignoreCase=true)==true
    fun green(elapsedMs:Long):Boolean = elapsedMs>=0 && elapsedMs%3500L in 2200L..3199L
    fun usesMicrophone(level:Int)=steps(level).any{it.kind=="blow"}
}
