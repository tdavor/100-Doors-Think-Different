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
        Level("Troll", "Tap 100 times.", listOf("There must be an easier way.", "Look below the counter.", "Tap the small SKIP text."), "Outsmarted the troll!"),
        Level("Double knock", "Knock twice.", listOf("Two knocks, not two separate visits.", "Tap the door twice quickly.", "Double tap the door."), "Knock knock!"),
        Level("Hold on", "Good things take time.", listOf("Don't release immediately.", "Keep one finger on the door.", "Hold the door for two seconds."), "Worth the wait!"),
        Level("Lift", "The door has no hinges.", listOf("Think vertically.", "Move it towards the ceiling.", "Swipe up on the door."), "Going up!"),
        Level("Basement", "The exit is below.", listOf("Up isn't the only way.", "Pull the door towards the floor.", "Swipe down on the door."), "Going down!"),
        Level("Three friends", "Three is a crowd.", listOf("There are three buttons.", "Use three fingers simultaneously.", "Press all three buttons at once."), "Three cheers!"),
        Level("Lean left", "The ball wants to roll left.", listOf("Gravity helps.", "Tilt the phone left.", "Hold the phone with its left edge down."), "Nice balance!"),
        Level("Lean right", "The ball wants to roll right.", listOf("Gravity is your friend.", "Tilt the phone right.", "Hold the phone with its right edge down."), "Right on!"),
        Level("Rest", "Give the phone a rest.", listOf("Think of a table.", "Lay the phone flat, screen up.", "Place the phone face up for one second."), "Relax!"),
        Level("Hide the screen", "The door is shy.", listOf("It doesn't like being watched.", "Turn the screen towards the table.", "Place the phone face down for one second."), "No peeking!"),
        Level("Key delivery", "The key is lazy.", listOf("Don't just tap it.", "Move the key to the lock.", "Drag the key onto the gold door knob."), "Special delivery!"),
        Level("Order matters", "Small to large.", listOf("Look at the circles.", "Tap them from smallest to largest.", "Tap left, right, then middle."), "Size matters!"),
        Level("Pinch", "The door is too big.", listOf("Use two fingers.", "Bring your fingers together.", "Pinch inward on the door."), "Small door, big brain!"),
        Level("Expand", "Make some space.", listOf("Use two fingers.", "Move your fingers apart.", "Spread two fingers on the door."), "Room to grow!"),
        Level("Shake the key", "Something rattles inside.", listOf("Use the phone itself.", "Gently shake to reveal a key.", "Shake, tap the key, then tap the door."), "A lucky shake!"),
        Level("Turn the lock", "A change of perspective helps.", listOf("The phone can turn.", "Turn it upside down, then tap.", "Rotate upside down and tap the door."), "Twist of fate!"),
        Level("Two hands", "Keep the red button down.", listOf("One finger holds, one opens.", "Hold red while tapping the door.", "Keep a finger on red and touch the door with another."), "Teamwork!"),
        Level("Draw a line", "Connect the two dots.", listOf("Don't lift your finger.", "Start at the blue dot.", "Drag from the left dot to the right dot."), "Connected!"),
        Level("Wipe", "Dust covers the lock.", listOf("Use your finger like a cloth.", "Wipe across the lock several times.", "Rub left and right across the gold lock until clean."), "Spotless!"),
        Level("Rhythm", "Three knocks unlock it.", listOf("The door likes a little rhythm.", "Tap the door three times quickly.", "Triple tap the door."), "Music to my ears!"),
        Level("Final balance", "Keep the phone still.", listOf("Set it on a flat surface.", "Don't move it for three seconds.", "Lay it screen-up and still for three seconds."), "Zen master!")
    )
    operator fun get(n: Int) = all[n - 1]
}

enum class Action { KEY, DOOR, MOVE_SIGN, CODE, PULL, BOTH, RED, BRIGHT, CORNER, WAIT, SHAKE, ROTATE, QUESTION, TINY, OPEN_DOOR, LEFT, SKIP, DOUBLE, HOLD, UP, DOWN, THREE, TILT_LEFT, TILT_RIGHT, FACE_UP, FACE_DOWN, KEY_DRAG, ORDER, PINCH, SPREAD, SHAKE_KEY, ROTATE_DOOR, HOLD_TAP, CONNECT, WIPE, TRIPLE, STILL }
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
            21 -> solved = action == Action.DOUBLE
            22 -> solved = action == Action.HOLD
            23 -> solved = action == Action.UP
            24 -> solved = action == Action.DOWN
            25 -> solved = action == Action.THREE
            26 -> solved = action == Action.TILT_LEFT
            27 -> solved = action == Action.TILT_RIGHT
            28 -> solved = action == Action.FACE_UP
            29 -> solved = action == Action.FACE_DOWN
            30 -> solved = action == Action.KEY_DRAG
            31 -> solved = action == Action.ORDER
            32 -> solved = action == Action.PINCH
            33 -> solved = action == Action.SPREAD
            34 -> { if(action == Action.SHAKE_KEY) revealed=true; if(action == Action.KEY && revealed) hasKey=true; if(action == Action.DOOR && hasKey) solved=true }
            35 -> { if(action == Action.ROTATE_DOOR) revealed=true; if(action == Action.DOOR && revealed) solved=true }
            36 -> solved = action == Action.HOLD_TAP
            37 -> solved = action == Action.CONNECT
            38 -> solved = action == Action.WIPE
            39 -> solved = action == Action.TRIPLE
            40 -> solved = action == Action.STILL
        }
        return solved
    }
}
