package com.kutija.thinkdifferent
import org.junit.Assert.*
import org.junit.Test
class PuzzleTest {
    @Test fun allLevels() {
        val solutions=mapOf(1 to listOf(Action.KEY,Action.DOOR),2 to listOf(Action.MOVE_SIGN,Action.KEY,Action.DOOR),4 to listOf(Action.PULL),5 to listOf(Action.BOTH),6 to listOf(Action.RED),7 to listOf(Action.BRIGHT),9 to listOf(Action.CORNER),10 to listOf(Action.WAIT),11 to listOf(Action.MOVE_SIGN,Action.KEY,Action.DOOR),12 to listOf(Action.SHAKE),13 to listOf(Action.ROTATE),14 to listOf(Action.QUESTION),15 to listOf(Action.TINY),18 to listOf(Action.OPEN_DOOR),19 to listOf(Action.LEFT),20 to listOf(Action.SKIP),21 to listOf(Action.DOUBLE),22 to listOf(Action.HOLD),23 to listOf(Action.UP),24 to listOf(Action.DOWN),25 to listOf(Action.THREE),26 to listOf(Action.TILT_LEFT),27 to listOf(Action.TILT_RIGHT),28 to listOf(Action.FACE_UP),29 to listOf(Action.FACE_DOWN),30 to listOf(Action.KEY_DRAG),31 to listOf(Action.ORDER),32 to listOf(Action.PINCH),33 to listOf(Action.SPREAD),34 to listOf(Action.SHAKE_KEY,Action.KEY,Action.DOOR),35 to listOf(Action.ROTATE_DOOR,Action.DOOR),36 to listOf(Action.HOLD_TAP),37 to listOf(Action.CONNECT),38 to listOf(Action.WIPE),39 to listOf(Action.TRIPLE),40 to listOf(Action.STILL))
        val codes=mapOf(3 to "2580",8 to "4",16 to "16",17 to "0017")
        for(n in 1..40){val p=Puzzle(n);assertEquals(3,Levels[n].hints.size);assertFalse(p.act(Action.CODE,"wrong"));if(n in codes){assertTrue(p.act(Action.CODE,codes.getValue(n)))}else{val steps=solutions.getValue(n);steps.dropLast(1).forEach{assertFalse(p.act(it))};assertTrue(p.act(steps.last()))};assertTrue(p.solved);assertFalse(p.act(Action.DOOR))}
    }
    @Test fun hiddenKeyRequiresReveal(){for(n in listOf(2,11)){val p=Puzzle(n);p.act(Action.KEY);assertFalse(p.hasKey);assertFalse(p.act(Action.DOOR));p.act(Action.MOVE_SIGN);p.act(Action.KEY);assertTrue(p.act(Action.DOOR))}}
    @Test fun coins(){assertEquals(11,CoinRules.reward(10,true));assertEquals(10,CoinRules.reward(10,false));assertEquals(5,CoinRules.price(0,1));assertEquals(0,CoinRules.price(1,1));assertEquals(0,CoinRules.price(0,3))}
    @Test fun leadingZerosMatter(){val p=Puzzle(17);assertFalse(p.act(Action.CODE,"17"));assertTrue(p.act(Action.CODE,"0017"))}
}
