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
        Level("Final balance", "Keep the phone still.", listOf("Set it on a flat surface.", "Don't move it for three seconds.", "Lay it screen-up and still for three seconds."), "Zen master!"),
        Level("Battery detective", "How much energy is left?", listOf("Your phone has the answer.", "Check the battery percentage.", "Enter the battery percentage captured when this room opened."), "Charged with curiosity!"),
        Level("Power source", "Is your phone plugged in?", listOf("Think about your charging cable or pad.", "Look at the power status.", "Select plugged in or unplugged based on the room's battery snapshot."), "Powerful thinking!"),
        Level("The hour", "What hour is it?", listOf("The clock has your answer.", "Use the 24-hour clock.", "Enter the hour shown on the room clock, including a leading zero if needed."), "Right on time!"),
        Level("Minute hand", "Every minute counts.", listOf("Look at the clock.", "Ignore the hour.", "Enter the two minute digits captured when the room opened."), "Minute made!"),
        Level("Quiet please", "This door needs silence.", listOf("Think beyond the screen.", "Use the media volume buttons.", "Lower media volume to zero, then tap the door."), "Silent victory!"),
        Level("Sound check", "Change the tune.", listOf("The physical volume keys can help.", "Change media volume by at least one step.", "Press volume up or down to change the media volume."), "Sound decision!"),
        Level("Ring or vibrate?", "What mood is your phone in?", listOf("Think about the ringer, not media sound.", "Check the phone's sound mode.", "Choose the current ringer mode shown by your phone."), "Good vibrations!"),
        Level("Lights out", "The door is afraid of light.", listOf("Your phone can sense light.", "Cover the ambient light sensor near the top edge.", "Make the light reading drop below the target or use the accessible control."), "Into the dark!"),
        Level("Let there be light", "Find a brighter place.", listOf("The light sensor can help.", "Move toward a lamp or brighter room.", "Increase the light reading above the target or use the accessible control."), "Bright idea!"),
        Level("Peekaboo", "Now you see me...", listOf("Try the proximity sensor near the top of the phone.", "Cover it, then uncover it.", "Move a hand close to the sensor and then away."), "Peekaboo!"),
        Level("Digital compass", "Left, then right.", listOf("Use gravity instead of tapping.", "Tilt the phone left, then right.", "Tilt left until the first marker turns green, then tilt right."), "Perfect direction!"),
        Level("Away for a moment", "Sometimes leaving helps.", listOf("The phone has a Home button or gesture.", "Go to your home screen, then return to the game.", "Send the game into the background and reopen it."), "Welcome back!"),
        Level("Five seconds", "Timing is everything.", listOf("Watch the stopwatch.", "Wait for five seconds.", "Tap the door between five and seven seconds on the timer."), "Perfect timing!"),
        Level("Zero second", "Wait for a round number.", listOf("Watch the live seconds.", "Every ten seconds the final digit is zero.", "Tap the door when the seconds end in 0."), "Just in time!"),
        Level("Date detective", "What day of the month is it?", listOf("Your calendar knows.", "Ignore the month and year.", "Enter the day number from the captured date."), "Save the date!"),
        Level("Weekday", "Which day of the week is today?", listOf("Think about your calendar.", "There are seven possibilities.", "Select today's weekday from the room date."), "Every day counts!"),
        Level("Screen shape", "What shape is your screen?", listOf("Compare width and height.", "Think about your current display.", "Choose the shape matching the room's screen measurements."), "Screen smart!"),
        Level("Night owl", "Does your phone prefer the dark?", listOf("The game's colors are not the answer.", "Check the system appearance.", "Choose light or dark based on Android's system theme."), "Night vision!"),
        Level("Flight mode", "Ready for takeoff?", listOf("No need to change any settings.", "Check the airplane mode indicator.", "Choose whether airplane mode was on when the room opened."), "Cleared for takeoff!"),
        Level("Device master", "Two numbers. One final lock.", listOf("Combine the battery and the clock.", "Take the last digit of the battery percentage and the last digit of the minutes.", "Enter those two digits in that order."), "Device master!"),
        Level("Read the color", "Tap the color of the ink, not the word.", listOf("Ignore the meaning of the word.", "The letters are blue.", "Choose BLUE."), "Color me clever!"),
        Level("Odd one out", "Which one is different?", listOf("Look at the shapes, not their colors.", "One shape has no corners.", "Tap the circle."), "Round of applause!"),
        Level("The missing number", "2, 4, 8, 16, ?", listOf("Each number follows a simple rule.", "Double the previous number.", "Enter 32."), "Double trouble!"),
        Level("All months", "How many months have 28 days?", listOf("February isn't alone.", "Every month reaches day 28.", "Enter 12."), "Calendar genius!"),
        Level("Mirror message", "The mirror tells the truth.", listOf("Read from right to left.", "The letters are reversed.", "Enter OPEN."), "Reflection perfection!"),
        Level("Wrong question", "Which answer is right?", listOf("The word right has two meanings.", "Look at the position of the buttons.", "Tap the button on the right, labelled WRONG."), "Wrong is right!"),
        Level("Smallest number", "Choose the smallest number.", listOf("Ignore how large the numbers look.", "Negative numbers are smaller than zero.", "Choose -4."), "Less is more!"),
        Level("Missing piece", "Complete the alternating pattern.", listOf("Look at the shapes in order.", "Circle, square, circle, square.", "Choose circle."), "Pattern found!"),
        Level("Move the word", "Make the impossible possible.", listOf("One part of the word is in the way.", "Move the prefix IM away.", "Drag IM away from POSSIBLE."), "Anything is possible!"),
        Level("Count the holes", "How many holes do these letters have?", listOf("Count enclosed spaces only.", "B has two, O has one.", "B O O B has six holes. Enter 6."), "Whole lot of holes!"),
        Level("The silent letter", "Which letter is silent in KNIFE?", listOf("Say the word aloud if you like.", "The first letter isn't pronounced.", "Tap K."), "Sharp thinking!"),
        Level("Same length", "Which line is longer?", listOf("Don't trust the arrowheads.", "Compare the horizontal lines themselves.", "Choose SAME."), "Seeing is deceiving!"),
        Level("Not a number", "Which is not a number?", listOf("Look for a letter disguised as a digit.", "One symbol is the capital letter O.", "Tap the letter O."), "Oh, you found it!"),
        Level("The invisible button", "There is no button here. Or is there?", listOf("The label may be misleading.", "Look for the faint outline.", "Tap the faint rectangle below the door."), "Found the unfound!"),
        Level("Erase the obstacle", "The door is blocked by a wall of words.", listOf("The words are not permanent.", "Rub over BLOCKED.", "Swipe back and forth across BLOCKED to erase it."), "Clean escape!"),
        Level("The wrong answer", "2 + 2 = 4. Select the incorrect equation.", listOf("Read the instruction carefully.", "You are looking for a false statement.", "Choose 3 + 3 = 9."), "Correctly incorrect!"),
        Level("Memory flash", "Remember the sequence.", listOf("Watch closely before it disappears.", "Remember the three digits in order.", "Enter 729 after the card disappears."), "Unforgettable!"),
        Level("Count the dots", "Count every dot, including the punctuation.", listOf("A colon contains two dots.", "There are three round dots and a colon.", "Enter 5."), "Spot on!"),
        Level("The reversed key", "Don't touch the obvious key.", listOf("There is another key hiding under the word.", "Tap the word KEY, not the key drawing.", "Tap KEY."), "The key to the key!"),
        Level("Mind master", "Put the letters in order to open the door.", listOf("The scrambled letters spell a familiar word.", "Select O, P, E, N in that order.", "Tap O, P, E, N."), "Mind master!"),
        Level("The double lock", "Two locks, two rules.", listOf("Look for the pattern first.", "Double the last number, then read the word backwards.", "Enter 24, then OPEN."), "Two locks down!"),
        Level("Hidden message", "Move what blocks the truth.", listOf("The sign is movable.", "Drag it aside to reveal a three-digit code.", "Move the sign, then enter 431."), "Nothing stays hidden!"),
        Level("Color sequence", "Colors speak louder than words.", listOf("Read the ink, not the label.", "The first word is green, the next is red.", "Choose GREEN, then RED."), "Color genius!"),
        Level("Memory vault", "A vault remembers everything.", listOf("Remember the three symbols in order.", "The sequence contains a circle, square and triangle.", "Choose circle, square, triangle after the flash."), "Vault unlocked!"),
        Level("The balance", "Even the numbers need balance.", listOf("Compare the two sides.", "Six plus four equals ten.", "Enter 4, then tap the equal sign."), "Perfectly balanced!"),
        Level("Odd order", "The order is everything.", listOf("Sort by numeric value, not appearance.", "The negative number comes first.", "Choose -3, then 0, then 5."), "Order restored!"),
        Level("A little patience", "Don't rush the lock.", listOf("Hold the seal until it fills.", "Wait for the green light after that.", "Hold for 2 seconds, then tap during the green window."), "Patience rewarded!"),
        Level("Opposite world", "Everything is backwards.", listOf("Do the opposite of the arrow.", "Then reverse the number.", "Swipe left, then enter 321."), "You turned it around!"),
        Level("Number detective", "Find the hidden rule.", listOf("Count the enclosed holes in the digits.", "Each 8 has two, 0 and 6 have one each.", "Enter 6, then 12."), "Case closed!"),
        Level("The false exit", "Don't trust the big sign.", listOf("The obvious exit is a decoy.", "The tiny key is the real answer.", "Tap the small KEY, then OPEN."), "Real exit found!"),
        Level("Three switches", "Power the door in the right order.", listOf("Read the switch labels.", "Start at the smallest number.", "Choose 1, 2, 3."), "Power restored!"),
        Level("Erase and decode", "Clean the door before you read.", listOf("Rub away the dust.", "Read the revealed letters backwards.", "Wipe the dust, then type EXIT."), "Crystal clear!"),
        Level("The missing corner", "The clue hides at the edge.", listOf("Check every corner.", "The bottom right corner hides a number.", "Tap the bottom right corner, then enter 9."), "Corner conquered!"),
        Level("Precision", "Steady hands, sharp mind.", listOf("Hold the lock still for two seconds.", "Then solve the little sequence.", "Hold, then enter 21."), "Precision unlocked!"),
        Level("Three clues", "Combine the clues in the order shown.", listOf("The shapes stand for numbers.", "Circle=1, square=4, triangle=3.", "Enter 431, then 134."), "All clues connected!"),
        Level("Don't blink", "A moving target tests your focus.", listOf("Watch the flashing code.", "Enter it before solving the second lock.", "Remember 583, then tap when green."), "Focus achieved!"),
        Level("Word machine", "Letters are pieces of a key.", listOf("Unscramble each word.", "The first is a key, the second is a door.", "Enter KEY, then DOOR."), "Word machine unlocked!"),
        Level("The maze", "Follow a small map, then the code.", listOf("The path begins on the left.", "Drag from the start to the finish.", "Trace the path, then enter 246."), "Maze escaped!"),
        Level("Almost there", "Remember what you have learned.", listOf("Use the ink color, then the hidden corner.", "The word is printed blue.", "Choose BLUE, tap the marked corner, then enter 99."), "One more door!"),
        Level("Think Different", "The final door has three secrets.", listOf("Move the sign and remember the code.", "Reverse the digits, then wait for the green light.", "Drag the sign, enter 001, then tap on green."), "100 doors. One brilliant mind!")
    )
    operator fun get(n: Int) = all[n - 1]
}

enum class Action { KEY, DOOR, MOVE_SIGN, CODE, PULL, BOTH, RED, BRIGHT, CORNER, WAIT, SHAKE, ROTATE, QUESTION, TINY, OPEN_DOOR, LEFT, SKIP, DOUBLE, HOLD, UP, DOWN, THREE, TILT_LEFT, TILT_RIGHT, FACE_UP, FACE_DOWN, KEY_DRAG, ORDER, PINCH, SPREAD, SHAKE_KEY, ROTATE_DOOR, HOLD_TAP, CONNECT, WIPE, TRIPLE, STILL, DEVICE, MIND, MASTER }
class Puzzle(val level: Int) {
    init { require(level in 1..Levels.all.size) }
    var solved = false; private set
    var revealed = false; private set
    var hasKey = false; private set
    var masterStage = 0; private set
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
            in 41..60 -> solved = action == Action.DEVICE
            in 61..80 -> solved = action == Action.MIND && MindRules.accepts(level,value)
            in 81..100 -> if(action == Action.MASTER && MasterRules.accepts(level,masterStage,value)){masterStage++;solved=masterStage==MasterRules.steps(level).size}
        }
        return solved
    }
}
