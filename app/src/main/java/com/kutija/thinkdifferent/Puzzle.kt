package com.kutija.thinkdifferent

data class Level(val name: String, val clue: String, val hints: List<String>, val win: String)
object Levels {
    val all = listOf(
        Level("Key", "Every door has a secret.", listOf("There is a useful object nearby.", "Drag the key towards the lock.", "Drag the key to the golden lock."), "You have the key to success!"),
        Level("Hidden key", "Nothing to see here.", listOf("Words can get in the way.", "Try moving the sign.", "Drag the sign away, then drag the revealed key to the lock."), "Reading between the lines!"),
        Level("Symbol lock", "The lock has no numbers.", listOf("Look at the marks on the plaque.", "The order matters, not how many symbols there are.", "Tap circle, triangle, square; then drag the key."), "The door is yours!"),
        Level("Pull", "No handle? No problem.", listOf("Tapping isn't everything.", "Try moving the door sideways.", "Drag the door to the right."), "Smooth move!"),
        Level("Two buttons", "Red or green?", listOf("Why choose just one?", "Use two fingers.", "Touch both buttons at the same time."), "Two is better than one!"),
        Level("Don't press", "Follow instructions. Or don't.", listOf("Who wrote the warning?", "Be a little rebellious.", "Tap the red DON'T PRESS button."), "A professional rule breaker!"),
        Level("Brightness", "It's a little dark in here.", listOf("Look for a way to make the scene brighter.", "The small sun is a control.", "Slide the brightness control all the way right."), "Let there be light!"),
        Level("Four portraits", "Something is hidden behind the pictures.", listOf("Look at all four portraits.", "Each portrait hides a piece of the key.", "Tap all four portraits in any order, then drag the key."), "The door is yours!"),
        Level("Corner", "No handle. Now what?", listOf("Don't ignore the edges.", "Look near the floor on the left.", "Tap the bottom-left corner of the room."), "Nobody puts you in a corner!"),
        Level("Wait", "Do nothing.", listOf("Sometimes less is more.", "Keep your fingers off the room.", "Wait ten seconds without touching the room."), "Patience unlocked!"),
        Level("Fake button", "Just press OPEN. Easy, right?", listOf("The button is suspicious.", "It might be hiding something.", "Drag OPEN away, then drag the revealed key to the lock."), "Nice try, button!"),
        Level("Shake", "This door is stuck!", listOf("Think outside the screen.", "Use the whole phone.", "Gently shake your phone."), "Shaken, not stirred!"),
        Level("Rotate", "Something looks upside down.", listOf("Change your point of view.", "The phone itself can move.", "Turn the phone upside down to release the key, then drag it to the lock."), "A different perspective!"),
        Level("Math", "Solve this equation.", listOf("You don't need a calculator.", "Question the question.", "Tap the question mark in 2 + 2 = ?."), "Math is overrated!"),
        Level("Tiny text", "The key is closer than you think.", listOf("Look very closely.", "There is a tiny key beside the word above the floor.", "Drag the tiny key beside KEY to the door lock."), "Small things matter!"),
        Level("The clock puzzle", "The little clock has stopped.", listOf("Look at the hands.", "The hour hand moves after the minute hand completes a round.", "Turn the minute hand to 12 and hour hand to 4, then drag the key to the lock."), "The door is yours!"),
        Level("Key fragments", "The broken key needs a shape.", listOf("The pieces have different edges.", "Match the shapes from left to right.", "Tap circle, square, diamond, then drag the key to the lock."), "The door is yours!"),
        Level("Fast reaction", "Wait for an opening.", listOf("Watch the door.", "It opens briefly every few seconds.", "Tap the door while it is open."), "Quick fingers!"),
        Level("Wrong direction", "This way, please. →", listOf("Don't trust every sign.", "Try the opposite direction.", "Swipe left across the room."), "Wrong is right!"),
        Level("Forest guardian", "The guardian protects the exit.", listOf("Match the colored terminals.", "Rotate every gear until it points at its green mark.", "Connect all four matching wires, align the linked gears, then drag the key."), "Outsmarted the guardian!"),
        Level("Double knock", "Knock twice.", listOf("Two knocks, not two separate visits.", "Tap the door twice quickly.", "Double tap the door."), "Knock knock!"),
        Level("Hold on", "Good things take time.", listOf("Don't release immediately.", "Keep one finger on the door.", "Hold the door for two seconds."), "Worth the wait!"),
        Level("Lift", "The door has no hinges.", listOf("Think vertically.", "Move it towards the ceiling.", "Swipe up on the door."), "Going up!"),
        Level("Basement", "The exit is below.", listOf("Up isn't the only way.", "Pull the door towards the floor.", "Swipe down on the door."), "Going down!"),
        Level("Three friends", "Three is a crowd.", listOf("There are three buttons.", "Use three fingers simultaneously.", "Press all three buttons at once."), "Three cheers!"),
        Level("Paper storm", "Something rustles behind the paper.", listOf("Paper is light.", "A breath can move it without touching.", "Blow gently close to the microphone for about 1.5 seconds until the papers clear, then drag the key to the lock."), "The door is yours!"),
        Level("The rolling ball", "The channel ends in a trap.", listOf("Gravity is your tool.", "Move the ball to both ends of the tube.", "Tilt left and right, then match the two arrow tiles: right, left."), "The door is yours!"),
        Level("Sleeping safe", "The safe doesn't like being held.", listOf("A table might help.", "Put the screen upward on a flat surface.", "Lay the phone face up; select the cushion, then drag the key to the lock."), "The door is yours!"),
        Level("Shy mirror", "The mirror refuses to show its secret.", listOf("Maybe it wants privacy.", "Turn the phone face down.", "Turn it face down, then tap the reflected order: square, circle, triangle."), "The door is yours!"),
        Level("The three drawers", "One drawer hides the key.", listOf("Exactly one label tells the truth.", "If B or C contains the key, two labels are true.", "Choose drawer A and drag the key."), "The door is yours!"),
        Level("The scales", "The weights have lost their order.", listOf("Compare the relationships.", "C is heavier than A; B is lighter than A.", "Tap B, A, C from lightest to heaviest."), "The door is yours!"),
        Level("Tangled fabric", "A seam hides the release.", listOf("You need something sharp but controlled.", "Use the tool made for cutting thread.", "Select scissors, use them on the seam, then follow the path."), "The door is yours!"),
        Level("The folded map", "The room hides a route.", listOf("A folded map can be opened.", "Move the cover to inspect it.", "Slide the map cover aside, trace the safe path, and drag the key to the lock."), "The door is yours!"),
        Level("The glass jar", "Something rattles in the jar.", listOf("The jar is sealed.", "Move the entire phone.", "Gently shake the phone, then drag the released key to the lock."), "The door is yours!"),
        Level("Upside down", "The inscription makes no sense.", listOf("Change your point of view.", "Turn the phone upside down.", "Rotate the phone; reverse the order of the three symbols."), "The door is yours!"),
        Level("The electrical panel", "The door has three disconnected circuits.", listOf("Read the rules before touching switches.", "A must be on; B and C must differ; C is off.", "Turn on A and B only."), "The door is yours!"),
        Level("Broken bridge", "The shortest route is blocked.", listOf("The walls are solid.", "Move only between neighbouring tiles.", "Trace the connected route from S to E, then drag the key to the lock."), "The door is yours!"),
        Level("Dusty cabinet", "The cabinet hasn't been opened for years.", listOf("Air can remove the dust.", "The revealed marks alternate between two shapes.", "Blow gently close to the microphone for about 1.5 seconds, then select triangle, circle, triangle."), "The door is yours!"),
        Level("The rhythm box", "The box remembers a pattern.", listOf("Watch the symbols before they disappear.", "Keep the order, including repeated symbols.", "Repeat circle, square, circle, triangle."), "The door is yours!"),
        Level("Gravity safe", "A loose weight blocks the mechanism.", listOf("Gravity moves the weight.", "Both ends must be reached before the circuit opens.", "Tilt left and right; turn on A and C, align the linked gears with their green marks, then drag the key."), "The door is yours!"),
        Level("Battery detective", "The battery chooses the compartment.", listOf("Use the captured charge reading.", "Divide the charge into four equal bands.", "Select the correct battery band, then use the compass order."), "The door is yours!"),
        Level("Power source", "A little plug controls the circuit.", listOf("Check the captured power status.", "Choose plugged or unplugged.", "Choose the status; then switch on A and C."), "The door is yours!"),
        Level("The hour", "The clock chooses a shift.", listOf("Four six-hour shifts share the day.", "Use the captured hour to pick its six-hour range.", "Choose the correct shift; set the small clock to 7:30."), "The door is yours!"),
        Level("Minute hand", "The minute belongs in a quadrant.", listOf("A clock has four quarters.", "Match the captured minute to its 15-minute range.", "Choose the quarter; then repeat diamond, circle, square."), "The door is yours!"),
        Level("Quiet please", "A sleeping mechanism listens.", listOf("The phone's own volume matters.", "Silence the media stream.", "Lower media volume to zero; then use a brush to clear the latch."), "The door is yours!"),
        Level("Sound check", "The speaker senses a change.", listOf("Use the phone's media keys.", "One change of volume is enough.", "Change volume; then turn off all the linked lamps."), "The door is yours!"),
        Level("Ring or vibrate?", "The bell has three modes.", listOf("The ringer is not media volume.", "Use the captured sound mode.", "Choose the correct mode, then follow the safe path."), "The door is yours!"),
        Level("Night cabinet", "The ink appears in darkness.", listOf("The light sensor can help.", "Cover it to reveal a diagram.", "Darken the sensor, then tap the four marks clockwise from the top: triangle, diamond, circle, square."), "The door is yours!"),
        Level("Solar lock", "The solar cell is asleep.", listOf("It needs more light.", "Move towards a lamp or a brighter indoor spot.", "Brighten the light sensor, then solve the circuit."), "The door is yours!"),
        Level("The shy chest", "The chest opens when nobody is looking.", listOf("It senses something nearby.", "Cover the proximity sensor and uncover it.", "Move a hand near and away; select a magnet for the metal pin."), "The door is yours!"),
        Level("Digital compass", "A needle sticks in its channel.", listOf("Use gravity.", "Tilt left then right.", "Tilt both ways; then follow the opposite direction strip."), "The door is yours!"),
        Level("Away for a moment", "The room needs privacy.", listOf("Leave the game briefly.", "Use Home, then return to the game.", "Go to Home and return; then move the curtain and drag the key to the lock."), "The door is yours!"),
        Level("Five seconds", "The mechanism has a small timing window.", listOf("The stopwatch matters.", "Wait until five to seven seconds.", "Tap the relay in its window; then find the safe path."), "The door is yours!"),
        Level("Zero second", "The clock only opens at round seconds.", listOf("Watch the seconds.", "Their last digit must be zero.", "Tap at a round second; then set the clock to 9:15."), "The door is yours!"),
        Level("Calendar lock", "Four drawers share the month.", listOf("Use the captured calendar day.", "The first three drawers hold ten days each, the last holds day 31.", "Choose the appropriate drawer; sort the weights D, B, A, C."), "The door is yours!"),
        Level("Weekday", "The calendar has seven locks.", listOf("Check the captured weekday.", "Select the matching weekday.", "Select the day; then complete the lamp circuit."), "The door is yours!"),
        Level("Screen shape", "The frame matches the phone.", listOf("Compare the captured width and height.", "Choose tall, wide or square.", "Choose its shape; then complete the sliding mosaic."), "The door is yours!"),
        Level("Night owl", "The phone has an appearance setting.", listOf("The game's colors are not the answer.", "Use the captured Android light/dark theme.", "Choose the theme; then uncover the hidden corner."), "The door is yours!"),
        Level("Flight mode", "The radio panel has a switch.", listOf("Check the captured airplane status.", "No need to change your settings.", "Choose the status; then switch on A and D."), "The door is yours!"),
        Level("The wind vault", "The vault has no handle.", listOf("The little fan needs air.", "Air reveals a circuit with three rules.", "Blow gently close to the microphone for about 1.5 seconds; switch on B, D and E, connect matching wires, then drag the key."), "The door is yours!"),
        Level("Color deception", "The labels are misleading.", listOf("Ink and words disagree.", "Read the ink, not the written word.", "Choose blue for the blue word RED, then repeat the opposite arrow sequence."), "The door is yours!"),
        Level("The odd object", "Only one shape belongs in the round slot.", listOf("Count corners.", "The circle has no corners.", "Choose the circle, then use the magnet on the steel key."), "The door is yours!"),
        Level("The tiled wall", "The picture has been broken into tiles.", listOf("Only the tile beside the empty space can move.", "Move tiles until the picture reads in order.", "Solve the sliding mosaic, then drag the key to the lock."), "The door is yours!"),
        Level("All months", "A calendar is trying to trick you.", listOf("February isn't the only month.", "Every month contains a 28th day.", "Select all months; then open the covered latch."), "The door is yours!"),
        Level("Mirror message", "The mirror changes direction.", listOf("Read the symbols in reverse order.", "Start at the rightmost symbol.", "Tap diamond, square, triangle, circle; then trace the route."), "The door is yours!"),
        Level("Wrong question", "Which answer is right?", listOf("Right can mean direction.", "Pick the button on the right, not its label.", "Choose WRONG on the right, then activate B and C."), "The door is yours!"),
        Level("The smallest weight", "Appearances deceive.", listOf("A minus sign matters.", "Arrange the weights by value.", "Tap −4, 0, 3, 8; then clear the latch."), "The door is yours!"),
        Level("Missing pieces", "A pattern needs more than one tile.", listOf("The pattern repeats three symbols.", "After circle and square comes diamond.", "Tap diamond, circle, square, diamond."), "The door is yours!"),
        Level("Secret library", "A book is out of place.", listOf("Move the book to expose the shelf labels.", "The books must be alphabetically sorted.", "Move the book; select Atlas, Cipher, Moon, Wind."), "The door is yours!"),
        Level("The locked lamps", "The lights affect one another.", listOf("A switch flips itself and its neighbours.", "Work backwards from the desired dark board.", "Turn all lights off; then drag the key to the lock."), "The door is yours!"),
        Level("The silent letter", "A single letter changes everything.", listOf("Say KNIFE in your head.", "The first letter is not pronounced.", "Choose K; then cut the thread with scissors."), "The door is yours!"),
        Level("The balanced scales", "Four weights must balance.", listOf("Choose pieces with equal totals.", "2 + 5 equals 3 + 4.", "Select 2 and 5 for the left pan; then follow the path."), "The door is yours!"),
        Level("Not a number", "A letter disguises itself as a digit.", listOf("One symbol is not numeric.", "Look for capital O.", "Tap O; then sort the remaining values from smallest to largest."), "The door is yours!"),
        Level("The invisible latch", "The wall looks empty.", listOf("Inspect the edges.", "There is a small mark in the lower right.", "Tap the bottom-right mark; then solve the lamp board."), "The door is yours!"),
        Level("The candle", "The flame protects a secret.", listOf("You don't need to touch the flame.", "Air can extinguish it.", "Blow gently close to the microphone for about 1.5 seconds; then choose the only tool that can cut the thread."), "The door is yours!"),
        Level("The wrong answer", "Only false statements release the latch.", listOf("Read every equation.", "Two statements are false.", "Turn on B and D only."), "The door is yours!"),
        Level("Memory flash", "The vault remembers what you forget.", listOf("Watch the complete pattern.", "Repeated symbols count too.", "Repeat triangle, diamond, circle, triangle, square."), "The door is yours!"),
        Level("The missing museum piece", "Four display cases contain one real artifact.", listOf("Use the labels together.", "The real artifact is not A or D; B and C cannot both be genuine.", "C is a copy, so choose B; then route the wire."), "The door is yours!"),
        Level("The reversed key", "Don't touch the obvious exit.", listOf("The key hides behind a decoy.", "Look at the small label below the false exit.", "Find the hidden clue; use the correct tool on the metal catch, then drag the key."), "The door is yours!"),
        Level("The hidden compass", "The north is not where you expect it.", listOf("Move the phone to free the needle.", "The compass inscription is reversed.", "Tilt left and right; invert north, west, south, east, align the linked gears, then drag the key."), "The door is yours!"),
        Level("The locksmith", "A key cabinet has four linked switches.", listOf("Only one valid configuration satisfies all clues.", "A and C differ, B matches C, D is on; three switches are on.", "Turn on B, C and D, then solve the sliding tiles."), "The door is yours!"),
        Level("The false witness", "Three suspects guard the key.", listOf("Only one statement is true.", "Check all three possible locations; two labels are true if the key is in A or B.", "Choose C: only C's statement is true. Then route the wire."), "The door is yours!"),
        Level("The silent storm", "The windmill guards a mechanism.", listOf("The blades need air.", "The revealed pattern repeats in groups of three.", "Blow gently close to the microphone for about 1.5 seconds, repeat circle, diamond, square, circle, diamond; solve the lamps."), "The door is yours!"),
        Level("The binary vault", "The relay uses weighted switches.", listOf("The weights are 8, 4, 2, 1.", "Make eleven using exactly three switches.", "Turn on 8, 2, 1; then solve the path."), "The door is yours!"),
        Level("The dark library", "A book glows only at night.", listOf("The light sensor can expose the alphabet clue.", "The coded letters spell KEY.", "Darken the sensor; tap K, E, Y; choose the magnet for the steel catch."), "The door is yours!"),
        Level("The weighing room", "The key lies beneath the heaviest stack.", listOf("Compare the relationships.", "A>B, C>A, B>D, E>C.", "Sort D, B, A, C, E; then balance the circuit."), "The door is yours!"),
        Level("The clockmaker", "A broken clock has a secret.", listOf("A quarter turn is fifteen minutes.", "At three o'clock, add three quarter-turns.", "Set 3:45, then hold the seal for two seconds."), "The door is yours!"),
        Level("The mirror safe", "The mirror hides a second mechanism.", listOf("Slide the metal plate aside.", "Read the mirrored symbol order from right to left.", "Move the plate, tap diamond, circle, square, triangle, then solve the lamps."), "The door is yours!"),
        Level("The number grid", "A mosaic conceals a secret.", listOf("The empty square is the only space a tile can move into.", "Rebuild the order of the tiles.", "Complete the sliding puzzle; then arrange the weights C, A, D, B."), "The door is yours!"),
        Level("The sleeping guard", "The mechanical eye notices movement.", listOf("Cover the sensor and uncover it.", "The factory note describes identical machines.", "Cover/uncover; choose five minutes, then route the wire."), "The door is yours!"),
        Level("The water garden", "The gate needs exactly four litres of water.", listOf("Use the five-litre and three-litre jugs.", "Fill the large jug, pour into the small one, empty the small one, then transfer the remaining two litres.", "Fill the large jug again and pour into the small jug until full. Four litres remain in the large jug."), "The door is yours!"),
        Level("The wind tunnel", "A dusty engraving controls a circuit.", listOf("Air clears the dust.", "Only switches whose equations are true belong on.", "Blow gently close to the microphone for about 1.5 seconds; activate A, C and E."), "The door is yours!"),
        Level("The switchboard", "Five switches obey hidden dependencies.", listOf("A is off; B is the opposite of C.", "D equals C; E equals B; exactly two are on.", "B and E must be on; then solve the lamp board."), "The door is yours!"),
        Level("The gravity vault", "A metal ball is trapped in a mechanism.", listOf("Move the phone in both directions.", "The released grid must be rebuilt.", "Tilt left and right; complete the sliding mosaic and route."), "The door is yours!"),
        Level("The cipher", "Letters have shifted by one place.", listOf("Each coded letter moves one step backwards.", "EPPS becomes DOOR.", "Tap D, O, O, R; then use scissors on the thread."), "The door is yours!"),
        Level("The memory machine", "The machine flashes a secret pattern.", listOf("Memorize all six symbols.", "Repeated symbols still occupy a position.", "Repeat triangle, circle, square, diamond, circle, triangle; then solve the lamps."), "The door is yours!"),
        Level("The river crossing", "Three items cannot be left together.", listOf("The goat cannot stay with cabbage or wolf.", "Bring the goat first and return alone.", "Goat, alone, wolf, goat back, cabbage, alone, goat; then solve the route."), "The door is yours!"),
        Level("The hidden airlock", "The airlock has two mechanical safeguards.", listOf("One responds to air, the other to darkness.", "Only two switches belong on after the seals open.", "Blow gently close to the microphone for about 1.5 seconds, darken, activate C and D; then drag the key to the lock."), "The door is yours!"),
        Level("The final safe", "The safe is built from three different mechanisms.", listOf("Rebuild the sliding tiles first.", "The circuit has a unique configuration.", "Slide tiles; activate A, C, E; complete the route."), "The door is yours!"),
        Level("Think different", "The final door is silent, dark and locked.", listOf("A breath awakens it; darkness reveals the panel.", "The mechanism needs three correct switches, a repaired mosaic and matching wires.", "Blow gently close to the microphone for about 1.5 seconds, darken, activate B, D, E, solve the mosaic, connect matching wires, then drag the key."), "One hundred doors. One brilliant mind!")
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
    val keyAvailable:Boolean get()=when(level){1,15->!solved;2,11,13->revealed&&!solved;else->false}
    fun skip(){solved=true}
    fun act(action: Action, value: String = ""): Boolean {
        if (solved) return false
        if (MasterRules.steps(level).isNotEmpty()) {
            if(action==Action.MASTER && MasterRules.accepts(level,masterStage,value)){masterStage++;solved=masterStage==MasterRules.steps(level).size}
            return solved
        }
        when (level) {
            1, 2, 11, 13, 15 -> {
                if (action == Action.MOVE_SIGN && level in setOf(2,11)) revealed = true
                if (action == Action.ROTATE && level == 13) revealed = true
                if (action == Action.KEY_DRAG && keyAvailable) { hasKey=true;solved=true }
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
            14 -> solved = action == Action.QUESTION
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
        }
        return solved
    }
}
