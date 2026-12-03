package com.kutija.thinkdifferent

/** Pure rules for the boards, independent of Android UI. */
object EscapeLogic {
    const val ALL=511
    fun flip(mask:Int,i:Int):Int{
        require(i in 0..8)
        var v=mask xor (1 shl i)
        for(j in 0..8)if(kotlin.math.abs(i/3-j/3)+kotlin.math.abs(i%3-j%3)==1)v=v xor (1 shl j)
        return v
    }
    fun lampStart(level:Int):Int {
        val a=level%9;val b=(a+4)%9;val c=(a+7)%9
        return flip(flip(flip(0,a),b),c)
    }
    val solvedTiles=listOf(1,2,3,4,5,6,7,8,0)
    fun slide(board:List<Int>,i:Int):List<Int>{
        if(i !in 0..8||board.size!=9)return board
        val z=board.indexOf(0);if(z<0||kotlin.math.abs(z/3-i/3)+kotlin.math.abs(z%3-i%3)!=1)return board
        return board.toMutableList().apply{this[z]=this[i];this[i]=0}
    }
    fun slidingStart(level:Int):List<Int>{
        val moves=if(level>=80)listOf(7,4,1,0,3,4,5,2,1,4,7,6)else listOf(7,4,3,0,1,4)
        return moves.fold(solvedTiles){b,i->slide(b,i)}
    }
    // bit 0 farmer, 1 wolf, 2 goat, 3 cabbage; bit 1 = far bank
    fun safeRiver(mask:Int):Boolean{
        fun side(i:Int)=(mask shr i) and 1
        return !(side(1)==side(2)&&side(0)!=side(2))&&!(side(2)==side(3)&&side(0)!=side(2))
    }
    fun ferry(mask:Int,item:Int):Int?{
        if(item !in 0..3)return null
        if(item!=0&&((mask shr item) and 1)!=(mask and 1))return null
        val next=mask xor 1 xor (if(item==0)0 else (1 shl item))
        return next.takeIf{safeRiver(it)}
    }
    // State is (five-litre jug, three-litre jug). Pour stops at empty source or full destination.
    fun jug(a:Int,b:Int,action:Int):Pair<Int,Int>{
        require(a in 0..5&&b in 0..3)
        return when(action){
            0->5 to b;1->a to 3;2->0 to b;3->a to 0
            4->{val move=minOf(a,3-b);(a-move) to (b+move)}
            5->{val move=minOf(b,5-a);(a+move) to (b-move)}
            else->a to b
        }
    }
    val paths=listOf(
        listOf(0,1,2,6,10,9,13,14,15),
        listOf(0,4,8,9,10,6,7,11,15),
        listOf(0,1,5,9,8,12,13,14,15)
    )
    fun route(level:Int)=paths[level%paths.size]
    fun adjacent(a:Int,b:Int)=a in 0..15&&b in 0..15&&kotlin.math.abs(a/4-b/4)+kotlin.math.abs(a%4-b%4)==1
}
