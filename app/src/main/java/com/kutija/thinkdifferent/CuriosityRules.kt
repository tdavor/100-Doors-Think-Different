package com.kutija.thinkdifferent

import kotlin.random.Random
import kotlin.math.abs

/** Original authored and generated single-lock mechanisms. */
object CuriosityRules {
    val kinds=setOf("lens","panels","overlay","alchemy","domino","logicgate","statues","crates","gravity")
    val glyphs=listOf("☀","☾","✦","◆","✿","▲")
    fun shuffle(n:Int,seed:Int):List<Int>{
        val v=(0 until n).shuffled(Random(seed))
        return if(v.indices.all{v[it]==it})v.drop(1)+v.first() else v
    }

    data class Panel(val n:Int,val e:Int,val s:Int,val w:Int)
    data class Panels(val rows:Int,val cols:Int,val tiles:List<Panel>,val start:List<Int>)
    fun panels(level:Int):Panels{
        val rows=if(level>=81)3 else 2;val cols=if(level<61)2 else 3
        val ids=(1..(rows*(cols-1)+(rows-1)*cols)).shuffled(Random(level*71+5))
        var k=0
        val horizontal=List(rows){List(cols-1){ids[k++]}}
        val vertical=List(rows-1){List(cols){ids[k++]}}
        val tiles=List(rows*cols){i->val r=i/cols;val c=i%cols
            Panel(if(r==0)0 else vertical[r-1][c],if(c==cols-1)0 else horizontal[r][c],if(r==rows-1)0 else vertical[r][c],if(c==0)0 else horizontal[r][c-1])
        }
        return Panels(rows,cols,tiles,shuffle(tiles.size,level*731+11))
    }
    fun panelSolved(p:Panels,order:List<Int>):Boolean{
        if(order.sorted()!=p.tiles.indices.toList())return false
        for(i in order.indices){
            val a=p.tiles[order[i]];val r=i/p.cols;val c=i%p.cols
            if((r==0)!=(a.n==0)||(r==p.rows-1)!=(a.s==0)||(c==0)!=(a.w==0)||(c==p.cols-1)!=(a.e==0))return false
            if(c<p.cols-1&&a.e!=p.tiles[order[i+1]].w)return false
            if(r<p.rows-1&&a.s!=p.tiles[order[i+p.cols]].n)return false
        }
        return true
    }

    data class Transform(val rotation:Int,val x:Int,val y:Int)
    data class Overlay(val size:Int,val a:Set<Int>,val b:Set<Int>,val target:Set<Int>,val answer:Transform)
    fun transformed(size:Int,b:Set<Int>,t:Transform):Set<Int> = b.mapNotNull{i->
        var x=i%size;var y=i/size
        repeat(Math.floorMod(t.rotation,4)){val old=x;x=size-1-y;y=old}
        x+=t.x;y+=t.y
        if(x in 0 until size&&y in 0 until size)y*size+x else null
    }.toSet()
    fun overlap(p:Overlay,t:Transform)=p.a intersect transformed(p.size,p.b,t)
    fun overlay(level:Int):Overlay{
        val n=if(level>=81)6 else 5
        val rng=Random(level*419+23)
        val transforms=(0..3).flatMap{r->(-2..2).flatMap{x->(-2..2).map{y->Transform(r,x,y)}}}
        repeat(40){
            val a=(0 until n*n).filter{rng.nextInt(100)<65}.toSet()
            val b=(0 until n*n).filter{rng.nextInt(100)<58}.toSet()
            val groups=transforms.groupBy{a intersect transformed(n,b,it)}
            val choices=groups.entries.filter{it.key.size>=4&&it.value.size==1&&it.value.single()!=Transform(0,0,0)}
            if(choices.isNotEmpty()){val q=choices[rng.nextInt(choices.size)];return Overlay(n,a,b,q.key,q.value.single())}
        }
        error("Unable to generate optical lock")
    }

    data class Alchemy(val start:List<Int>,val target:Int,val solution:List<Int>)
    // A non-commutative rune grammar; adjacent stones can merge only if their symbols differ.
    fun fuse(a:Int,b:Int):Int?=if(a==b)null else (a+2*b+1)%4
    fun merge(row:List<Int>,i:Int):List<Int>?{
        if(i !in 0 until row.lastIndex)return null
        val v=fuse(row[i],row[i+1])?:return null
        return row.take(i)+v+row.drop(i+2)
    }
    fun reductions(row:List<Int>,target:Int):List<List<Int>>{
        if(row.size==1)return if(row.single()==target)listOf(emptyList())else emptyList()
        return (0 until row.lastIndex).flatMap{i->merge(row,i)?.let{next->reductions(next,target).map{listOf(i)+it}}?:emptyList()}
    }
    fun alchemy(level:Int):Alchemy{
        val n=when{level<61->5;level<81->6;else->7}
        val rng=Random(level*981+17)
        repeat(1000){
            val start=List(n){rng.nextInt(4)}
            val possibilities=(0..3).map{it to reductions(start,it)}.filter{it.second.size==1}
            if(possibilities.isNotEmpty()){val (target,sol)=possibilities[rng.nextInt(possibilities.size)];return Alchemy(start,target,sol.single())}
        }
        error("Unable to generate rune grammar")
    }

    data class Domino(val a:Int,val b:Int)
    data class DominoPuzzle(val tiles:List<Domino>,val order:List<Int>,val flips:List<Boolean>,val first:Int,val last:Int)
    fun domino(level:Int):DominoPuzzle{
        val n=if(level>=81)7 else 5
        val rng=Random(level*133+19)
        // No repeated undirected edge: the pieces are individually identifiable.
        val chain=mutableListOf(rng.nextInt(6));val edges=mutableSetOf<Set<Int>>()
        while(chain.size<n+1){
            val prev=chain.last();val options=(0..5).filter{it!=prev&&setOf(prev,it) !in edges}
            if(options.isEmpty()){chain.clear();chain.add(rng.nextInt(6));edges.clear();continue}
            val next=options[rng.nextInt(options.size)];edges.add(setOf(prev,next));chain.add(next)
        }
        val order=shuffle(n,level*43+1);val flip=List(n){rng.nextBoolean()}
        val tiles=List(n){i->val j=order.indexOf(i);if(flip[j])Domino(chain[j+1],chain[j])else Domino(chain[j],chain[j+1])}
        return DominoPuzzle(tiles,order,flip,chain.first(),chain.last())
    }
    fun flipTablet(flips:List<Boolean>,index:Int)=flips.mapIndexed{i,value->if(i==index)!value else value}
    fun oriented(p:DominoPuzzle,i:Int,flip:Boolean)=p.tiles[i].let{if(flip)Domino(it.b,it.a)else it}
    fun dominoSolved(p:DominoPuzzle,order:List<Int>,flips:List<Boolean>):Boolean{
        if(order.sorted()!=p.tiles.indices.toList()||order.size!=flips.size)return false
        val v=order.mapIndexed{i,id->oriented(p,id,flips[i])}
        return v.first().a==p.first&&v.last().b==p.last&&v.zipWithNext().all{(a,b)->a.b==b.a}
    }

    data class Gate(val a:Int,val b:Int,val op:Int,val target:Boolean)
    data class Gates(val count:Int,val secret:Int,val gates:List<Gate>)
    fun gateValue(mask:Int,g:Gate):Boolean{
        val a=mask and (1 shl g.a)!=0;val b=mask and (1 shl g.b)!=0
        return when(g.op){0->a&&b;1->a||b;else->a xor b}
    }
    fun gateSolved(p:Gates,mask:Int)=p.gates.all{gateValue(mask,it)==it.target}
    fun gates(level:Int):Gates{
        val n=if(level>=81)6 else 4;val rng=Random(level*523+9)
        val secret=rng.nextInt(1,(1 shl n)-1)
        val pool=(0 until n).flatMap{a->(a+1 until n).flatMap{b->(0..2).map{op->Gate(a,b,op,false)}}}
            .map{it.copy(target=gateValue(secret,it))}.shuffled(rng)
        var remaining=(0 until (1 shl n)).toList();val chosen=mutableListOf<Gate>()
        for(g in pool){
            val next=remaining.filter{gateValue(it,g)==g.target}
            if(next.size<remaining.size){remaining=next;chosen.add(g)}
            if(remaining.size==1)break
        }
        check(remaining.single()==secret)
        return Gates(n,secret,chosen)
    }

    data class Clue(val a:Int,val b:Int,val kind:Int)
    data class Statues(val order:List<Int>,val start:List<Int>,val clues:List<Clue>)
    fun permutations(n:Int):List<List<Int>>{
        fun rec(v:List<Int>):List<List<Int>> = if(v.size==n)listOf(v)else (0 until n).filter{it !in v}.flatMap{rec(v+it)}
        return rec(emptyList())
    }
    // kind 0: immediately before; 1: somewhere before; 2: not adjacent; 3: adjacent.
    fun clue(order:List<Int>,c:Clue):Boolean{
        val d=order.indexOf(c.b)-order.indexOf(c.a)
        return when(c.kind){0->d==1;1->d>0;2->abs(d)>1;else->abs(d)==1}
    }
    fun statues(level:Int):Statues{
        val n=if(level>=81)6 else 4;val rng=Random(level*991+8)
        val target=(0 until n).shuffled(rng)
        val pool=(0 until n).flatMap{a->(0 until n).filter{it!=a}.flatMap{b->(0..3).map{Clue(a,b,it)}}}.filter{clue(target,it)}.shuffled(rng)
        var candidates=permutations(n);val clues=mutableListOf<Clue>()
        for(c in pool){val next=candidates.filter{clue(it,c)}
            if(next.size<candidates.size){clues.add(c);candidates=next}
            if(candidates.size==1)break
        }
        check(candidates.single()==target)
        val start=shuffle(n,level*57+6).let{if(it==target)it.drop(1)+it.first()else it}
        return Statues(target,start,clues)
    }
    fun statuesSolved(p:Statues,order:List<Int>)=order.sorted()==p.order.sorted()&&p.clues.all{clue(order,it)}

    fun adjacent(i:Int,d:Int,size:Int):Int?{
        val x=i%size+listOf(0,1,0,-1)[d];val y=i/size+listOf(-1,0,1,0)[d]
        return if(x in 0 until size&&y in 0 until size)y*size+x else null
    }
    data class CrateState(val player:Int,val boxes:Set<Int>)
    data class Crates(val walls:Set<Int>,val start:CrateState,val goals:Set<Int>,val solution:List<Int>)
    private val boundary=(0 until 36).filter{it%6==0||it%6==5||it<6||it>=30}.toSet()
    fun crates(level:Int):Crates=when{
        level<61->Crates(boundary+7,CrateState(9,setOf(15,27)),setOf(25,20),listOf(2,1,2,3,1,2,3,3))
        level<81->Crates(boundary+19,CrateState(9,setOf(20,21)),setOf(27,14),listOf(1,2,2,2,3,3,0,2,1,1,0,0,3,2))
        else->Crates(boundary+15,CrateState(10,setOf(14,20)),setOf(8,26),listOf(3,3,3,2,2,1,0,2,2,1,1,0,3,2,3,3,0,0,1,2))
    }
    fun push(p:Crates,s:CrateState,d:Int):CrateState{
        val next=adjacent(s.player,d,6)?:return s
        if(next in p.walls)return s
        if(next !in s.boxes)return s.copy(player=next)
        val beyond=adjacent(next,d,6)?:return s
        if(beyond in p.walls||beyond in s.boxes)return s
        return CrateState(next,s.boxes-next+beyond)
    }
    fun cratesSolved(p:Crates,s:CrateState)=s.boxes==p.goals

    data class Gravity(val walls:Set<Int>,val start:List<Int>,val target:List<Int>,val solution:List<Int>)
    fun gravity(level:Int):Gravity=if(level<81)
        Gravity(setOf(20,21,14,4,10),listOf(16,2,13),listOf(2,19,3),listOf(0,3,2,3,0,1))
        else Gravity(setOf(24,22,16,10,20),listOf(1,2,8),listOf(3,2,1),listOf(0,1,2,1,0,1,2,3,0))
    fun tilt(p:Gravity,state:List<Int>,d:Int):List<Int>{
        val out=state.toMutableList()
        fun rank(x:Int)=when(d){0->x/5;1->-(x%5);2->-(x/5);else->x%5}
        for(i in state.indices.sortedBy{rank(state[it])}){
            var pos=out[i]
            while(true){val next=adjacent(pos,d,5)?:break;if(next in p.walls||next in out)break;pos=next}
            out[i]=pos
        }
        return out
    }
}
