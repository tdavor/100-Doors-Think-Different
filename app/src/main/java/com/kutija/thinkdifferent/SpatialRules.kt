package com.kutija.thinkdifferent

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

object SpatialRules {
    data class Block(val vertical:Boolean,val length:Int)
    data class BlockPuzzle(val blocks:List<Block>,val start:List<Int>)
    data class Move(val block:Int,val amount:Int)
    private val boards=listOf(
        BlockPuzzle(listOf(Block(false,2),Block(false,3),Block(true,2),Block(false,2),Block(true,2),Block(true,2),Block(true,3),Block(true,2),Block(false,2),Block(true,2)),listOf(12,33,26,19,4,17,3,1,27,8)),
        BlockPuzzle(listOf(Block(false,2),Block(false,3),Block(true,2),Block(true,2),Block(true,2),Block(false,2),Block(false,2),Block(true,2),Block(true,2),Block(false,2)),listOf(12,19,8,22,27,4,34,0,10,25)),
        BlockPuzzle(listOf(Block(false,2),Block(true,2),Block(true,2),Block(false,2),Block(true,2),Block(true,3),Block(true,2),Block(false,2),Block(true,3),Block(false,2)),listOf(12,19,20,31,0,3,2,4,11,28))
    )
    fun blocks(level:Int):BlockPuzzle=boards[when{level<61->0;level<81->1;else->2}]
    fun cells(block:Block,position:Int)=List(block.length){position+it*(if(block.vertical)6 else 1)}
    fun valid(p:BlockPuzzle,state:List<Int>):Boolean{
        if(state.size!=p.blocks.size)return false
        val occupied=mutableSetOf<Int>()
        for(i in state.indices){
            val pos=state[i];val b=p.blocks[i]
            if(pos !in 0..35||if(b.vertical)pos/6+b.length>6 else pos%6+b.length>6)return false
            if(cells(b,pos).any{!occupied.add(it)})return false
        }
        return true
    }
    fun move(p:BlockPuzzle,state:List<Int>,i:Int,delta:Int):List<Int>{
        if(i !in state.indices||delta==0||delta !in -5..5)return state
        val b=p.blocks[i];val start=state[i]
        val step=if(b.vertical)6 else 1
        val sign=if(delta<0)-1 else 1
        var current=state
        repeat(abs(delta)){
            val pos=current[i]+step*sign
            if(!b.vertical&&pos/6!=start/6)return current
            val next=current.toMutableList().apply{this[i]=pos}
            if(!valid(p,next))return current
            current=next
        }
        return current
    }
    fun won(state:List<Int>)=state.firstOrNull()==16
    fun solution(p:BlockPuzzle):List<Move>{
        data class Node(val state:List<Int>,val moves:List<Move>)
        val queue=ArrayDeque<Node>();val seen=mutableSetOf(p.start);queue.add(Node(p.start,emptyList()))
        while(queue.isNotEmpty()){
            val node=queue.removeFirst()
            if(won(node.state))return node.moves
            for(i in p.blocks.indices)for(dir in listOf(-1,1))for(distance in 1..5){
                val next=move(p,node.state,i,dir*distance)
                if(next==node.state)break
                if(seen.add(next))queue.add(Node(next,node.moves+Move(i,dir*distance)))
                if(abs(next[i]-node.state[i])<(if(p.blocks[i].vertical)6 else 1)*distance)break
            }
        }
        error("Unsolvable block board")
    }

    data class Point(val x:Float,val y:Float){
        operator fun plus(other:Point)=Point(x+other.x,y+other.y)
        operator fun minus(other:Point)=Point(x-other.x,y-other.y)
    }
    data class Piece(val vertices:List<Point>){
        val center=Point(vertices.map{it.x}.average().toFloat(),vertices.map{it.y}.average().toFloat())
        val relative=vertices.map{it-center}
    }
    private fun piece(vararg coords:Int)=Piece(coords.toList().chunked(2).map{Point(it[0].toFloat(),it[1].toFloat())})
    // The seven classical tangram pieces tile a four-unit square exactly.
    private val square=listOf(
        piece(0,0,4,0,2,2),piece(0,0,2,2,0,4),
        piece(4,0,4,2,3,1),piece(3,1,4,2,3,3,2,2),
        piece(4,2,4,4,2,4),piece(1,3,2,2,3,3),
        piece(0,4,1,3,3,3,2,4)
    )
    fun rotate(p:Point,quarter:Int):Point=when(Math.floorMod(quarter,4)){0->p;1->Point(-p.y,p.x);2->Point(-p.x,-p.y);else->Point(p.y,-p.x)}
    fun target(level:Int):List<Piece>{
        val pivot=Point(2f,2f)
        return square.map{p->Piece(p.vertices.map{rotate(it-pivot,level%4)+pivot})}
    }
    fun orientations(level:Int)=Random(level*7937).let{r->List(7){r.nextInt(4)}}
    fun matches(piece:Piece,quarter:Int,slot:Piece):Boolean{
        if(piece.relative.size!=slot.relative.size)return false
        return piece.relative.map{rotate(it,quarter)}.all{p->slot.relative.any{q->hypot(p.x-q.x,p.y-q.y)<.001f}}
    }
    fun placement(level:Int,pieceIndex:Int,quarter:Int,position:Point,occupied:Set<Int>):Int?{
        val pieces=target(level)
        if(pieceIndex !in pieces.indices)return null
        return pieces.indices.filter{it !in occupied&&matches(pieces[pieceIndex],quarter,pieces[it])}
            .minByOrNull{hypot(position.x-pieces[it].center.x,position.y-pieces[it].center.y)}
            ?.takeIf{hypot(position.x-pieces[it].center.x,position.y-pieces[it].center.y)<=.40f}
    }
    fun area(piece:Piece)=abs(piece.vertices.zipWithNext().sumOf{(a,b)->(a.x*b.y-a.y*b.x).toDouble()}+(piece.vertices.last().x*piece.vertices.first().y-piece.vertices.last().y*piece.vertices.first().x))/2
    fun dualReady(x1:Float,y1:Float,x2:Float,y2:Float)=
        (x1 in .12f.. .43f&&x2 in .57f.. .88f||x2 in .12f.. .43f&&x1 in .57f.. .88f)&&y1 in .25f.. .75f&&y2 in .25f.. .75f
    fun expanded(initial:Float,current:Float)=initial>0f&&current>=initial*1.65f
}
