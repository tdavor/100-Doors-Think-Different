package com.kutija.thinkdifferent

import kotlin.math.hypot

/** Pure geometry used by the legacy canvas and Compose rooms. Coordinates are local. */
object KeyDragRules {
    fun near(x:Float,y:Float,cx:Float,cy:Float,radius:Float):Boolean =
        hypot(x-cx,y-cy)<=radius
    fun drop(startX:Float,startY:Float,endX:Float,endY:Float,lockX:Float,lockY:Float,radius:Float,minTravel:Float):Boolean =
        hypot(endX-startX,endY-startY)>=minTravel && near(endX,endY,lockX,lockY,radius)
}
