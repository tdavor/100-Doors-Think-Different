package com.kutija.thinkdifferent

data class Level(val name: String, val clue: String, val hints: List<String>, val win: String)
object Levels {
    val all = listOf(
        Level("Key", "Every door has a secret.", listOf("There is a useful object nearby.", "Pick up the key first.", "Tap the key, then tap the door."), "You have the key to success!"),
        Level("Hidden key", "Nothing to see here.", listOf("Words can get in the way.", "Try moving the sign.", "Drag the sign away, tap the key, then the door."), "Reading between the lines!"),
        Level("Code", "Numbers never lie. Probably.", listOf("Look around the door.", "The code is written above it.", "Enter 2580."), "Access granted!"),
        Level("Pull", "No handle? No problem.", listOf("Tapping isn't everything.", "Try moving the door sideways.", "Drag the door to the right."), "Smooth move!"),
        Level("Two buttons", "Red or green?", listOf("Why choose just one?", "Use two fingers.", "Touch both buttons at the same time."), "Two is better than one!"),
        Level("Don't press", "Follow instructions. Or don't.", listOf("Who wrote the warning?", "Be a little rebellious.", "Tap the red DON'T PRESS button."), "A professional rule breaker!"),
        Level("Brightness", "It's a little dark in here.", listOf("Look for a way to make the scene brighter.", "The small sun is a control.", "Slide the brightness control all the way right."), "Let there be light!"),
        Level("Count", "How many doors do you see?", listOf("Count all the doors.", "Even the small ones count.", "Enter 4."), "Count on yourself!"),
        Level("Corner", "Well, this is awkward.", listOf("Don't ignore the edges.", "Look near the floor on the left.", "Tap the bottom-left corner of the room."), "Nobody puts you in a corner!"),
        Level("Wait", "Do nothing.", listOf("Sometimes less is more.", "Keep your fingers off the room.", "Wait ten seconds without touching the room."), "Patience unlocked!"),
        Level("Fake button", "Just press OPEN. Easy, right?", listOf("The button is suspicious.", "It might be hiding something.", "Drag OPEN away, tap the key, then the door."), "Nice try, button!"),
        Level("Shake", "This door is stuck!", listOf("Think outside the screen.", "Use the whole phone.", "Gently shake your phone."), "Shaken, not stirred!"),
        Level("Rotate", "Something looks upside down.", listOf("Change your point of view.", "The phone itself can move.", "Turn the phone upside down."), "A different perspective!"),
        Level("Math", "Solve this equation.", listOf("You don't need a calculator.", "Question the question.", "Tap the question mark in 2 + 2 = ?."), "Math is overrated!"),
        Level("Tiny text", "The key is closer than you think.", listOf("Look very closely.", "There is a tiny word above the floor.", "Tap the tiny word KEY."), "Small things matter!"),
        Level("Which level?", "Which level is this?", listOf("The answer is not in the room.", "Look at the level indicator.", "Enter 16."), "You know where you are!"),
        Level("Hidden code", "Find the four-digit code.", listOf("There is a number outside the room.", "Use the current level with leading zeros.", "Enter 0017."), "Zero problems!"),
        Level("Fast reaction", "Wait for an opening.", listOf("Watch the door.", "It opens briefly every few seconds.", "Tap the door while it is open."), "Quick fingers!"),
        Level("Wrong direction", "This way, please. →", listOf("Don't trust every sign.", "Try the opposite direction.", "Swipe left across the room."), "Wrong is right!"),
        Level("Troll", "Tap 100 times.", listOf("There must be an easier way.", "Look below the counter.", "Tap the small SKIP text."), "Outsmarted the troll!")
    )
    operator fun get(n: Int) = all[n - 1]
}

enum class Action { KEY, DOOR, MOVE_SIGN, CODE, PULL, BOTH, RED, BRIGHT, CORNER, WAIT, SHAKE, ROTATE, QUESTION, TINY, OPEN_DOOR, LEFT, SKIP }
class Puzzle(val level: Int) {
    init { require(level in 1..Levels.all.size) }
    var solved = false; private set
    var revealed = false; private set
    var hasKey = false; private set
    fun act(action: Action, value: String = ""): Boolean {
        if (solved) return false
        when (level) {
            1, 2, 11 -> {
                if (action == Action.MOVE_SIGN && level != 1) revealed = true
                if (action == Action.KEY && (level == 1 || revealed)) hasKey = true
                if (action == Action.DOOR && hasKey) solved = true
            }
            3 -> solved = action == Action.CODE && value == "2580"
            4 -> solved = action == Action.PULL
            5 -> solved = action == Action.BOTH
            6 -> solved = action == Action.RED
            7 -> solved = action == Action.BRIGHT
            8 -> solved = action == Action.CODE && value == "4"
            9 -> solved = action == Action.CORNER
            10 -> solved = action == Action.WAIT
            12 -> solved = action == Action.SHAKE
            13 -> solved = action == Action.ROTATE
            14 -> solved = action == Action.QUESTION
            15 -> solved = action == Action.TINY
            16 -> solved = action == Action.CODE && value == "16"
            17 -> solved = action == Action.CODE && value == "0017"
            18 -> solved = action == Action.OPEN_DOOR
            19 -> solved = action == Action.LEFT
            20 -> solved = action == Action.SKIP
        }
        return solved
    }
}
