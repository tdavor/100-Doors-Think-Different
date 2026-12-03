package com.kutija.thinkdifferent

import kotlin.random.Random

/** Deterministic, offline mechanisms. The same rules drive rendering, hints and tests. */
object WorkshopRules {
    const val N=1;const val E=2;const val S=4;const val W=8
    private val bits=listOf(N,E,S,W)
    fun rotate(mask:Int):Int=((mask shl 1) and 15) or (mask shr 3)
    fun neighbour(i:Int,dir:Int,size:Int):Int?=when(dir){
        N->(i-size).takeIf{i/size>0};E->(i+1).takeIf{i%size<size-1}
        S->(i+size).takeIf{i/size<size-1};W->(i-1).takeIf{i%size>0};else->null
    }
    fun opposite(dir:Int)=rotate(rotate(dir))
    data class Pipes(val size:Int,val start:List<Int>,val solution:List<Int>,val inlet:Int,val outlet:Int)
    fun pipes(level:Int):Pipes {
        val size=if(level<81)4 else 5
        val rng=Random(level*9317+19)
        // A continuous serpentine route with randomized orientation; every tile belongs to the circuit.
        val path=(0 until size).flatMap{r->(if(r%2==0)(0 until size).toList() else (size-1 downTo 0).toList()).map{c->r*size+c}}
        fun transform(i:Int):Int{var r=i/size;var c=i%size;if(level%2==0)c=size-1-c;if(level%3==0){val t=r;r=c;c=t};return r*size+c}
        val route=path.map(::transform)
        fun direction(a:Int,b:Int)=bits.first{neighbour(a,it,size)==b}
        val first=route.first();val last=route.last()
        val inletDir=bits.first{neighbour(first,it,size)==null}
        val outletDir=bits.last{neighbour(last,it,size)==null}
        val solution=MutableList(size*size){0}
        route.forEachIndexed{i,cell->
            solution[cell]=(if(i==0)inletDir else direction(cell,route[i-1])) or (if(i==route.lastIndex)outletDir else direction(cell,route[i+1]))
        }
        val start=solution.map{m->(0 until rng.nextInt(1,4)).fold(m){v,_->rotate(v)}}
        return Pipes(size,start,solution,first*16+inletDir,last*16+outletDir)
    }
    fun wet(p:Pipes,board:List<Int>):Set<Int>{
        if(board.size!=p.size*p.size)return emptySet()
        val start=p.inlet/16;if(board[start] and (p.inlet%16)==0)return emptySet()
        val found=mutableSetOf(start);val queue=ArrayDeque<Int>();queue.add(start)
        while(queue.isNotEmpty()){
            val i=queue.removeFirst()
            for(dir in bits)if(board[i] and dir!=0){
                val next=neighbour(i,dir,p.size)?:continue
                if(board[next] and opposite(dir)!=0&&found.add(next))queue.add(next)
            }
        }
        return found
    }
    fun pipesSolved(p:Pipes,board:List<Int>):Boolean{
        if(board.size!=p.size*p.size||wet(p,board).size!=board.size)return false
        for(i in board.indices)for(dir in bits)if(board[i] and dir!=0){
            val next=neighbour(i,dir,p.size)
            if(next==null){if(i*16+dir!=p.inlet&&i*16+dir!=p.outlet)return false}
            else if(board[next] and opposite(dir)==0)return false
        }
        return board[p.outlet/16] and (p.outlet%16)!=0
    }

    data class Laser(val size:Int,val sourceRow:Int,val targetRow:Int,val cells:List<Int>,val start:List<Boolean>,val solution:List<Boolean>)
    data class Ray(val cells:List<Int>,val exitsRow:Int?,val won:Boolean)
    fun laser(level:Int):Laser{
        val size=if(level<81)5 else 6
        val flip=level%2==0
        fun r(x:Int)=if(flip)size-1-x else x
        val source=r(0);val target=r(1)
        val cells=listOf(r(0)*size+1,r(size-2)*size+1,r(size-2)*size+3,r(1)*size+3)
        val solution=listOf(false,false,true,true).map{if(flip)!it else it} // true = slash, false = backslash
        val rng=Random(level*19213+7)
        val others=(0 until size*size).filter{it !in cells&&it/size!=source&&it/size!=target&&it%size !in listOf(1,3)&&it/size!=r(size-2)}.shuffled(rng).take(if(level>=81)3 else 1)
        val all=cells+others;val sol=solution+List(others.size){rng.nextBoolean()}
        val start=sol.mapIndexed{i,b->if(i<4)!b else b}
        return Laser(size,source,target,all,start,sol)
    }
    fun ray(p:Laser,board:List<Boolean>):Ray{
        if(board.size!=p.cells.size)return Ray(emptyList(),null,false)
        var row=p.sourceRow;var col=0;var dir=E
        val path=mutableListOf<Int>();val seen=mutableSetOf<Int>()
        while(row in 0 until p.size&&col in 0 until p.size){
            val cell=row*p.size+col
            if(!seen.add(cell*16+dir))return Ray(path,null,false)
            path.add(cell)
            val index=p.cells.indexOf(cell)
            if(index>=0)dir=if(board[index])when(dir){N->E;E->N;S->W;else->S}
                else when(dir){N->W;W->N;S->E;else->S}
            when(dir){N->row--;E->col++;S->row++;W->col--}
        }
        return Ray(path,row.takeIf{col==p.size},col==p.size&&row==p.targetRow)
    }

    data class RingPuzzle(val target:List<Int>,val start:List<Int>,val equations:List<Triple<Int,Int,Int>>)
    fun rings(level:Int):RingPuzzle{
        val count=if(level<81)3 else 4;val rng=Random(level*4291)
        val target=List(count){rng.nextInt(1,7)}
        val pairs=if(count==3)listOf(0 to 1,1 to 2,0 to 2) else listOf(0 to 1,1 to 2,0 to 2,2 to 3)
        return RingPuzzle(target,target.map{(it+rng.nextInt(1,6)-1)%6+1},pairs.map{(a,b)->Triple(a,b,target[a]+target[b])})
    }
    fun ringsSolved(p:RingPuzzle,values:List<Int>)=values.size==p.target.size&&values.all{it in 1..6}&&p.equations.all{(a,b,sum)->values[a]+values[b]==sum}

    data class Balance(val weights:List<Int>,val target:Int,val count:Int,val solution:Set<Int>)
    fun balance(level:Int):Balance{
        val weights=if(level<81)listOf(2,3,5,7,9,12) else listOf(2,4,5,7,9,11,14,17)
        val count=if(level<81)2 else 3
        val groups=(1 until (1 shl weights.size)).filter{Integer.bitCount(it)==count}.groupBy{mask->weights.indices.filter{mask and (1 shl it)!=0}.sumOf{weights[it]}}
        val unique=groups.filterValues{it.size==1}.entries.sortedBy{it.key}
        val pick=unique[Random(level*1597).nextInt(unique.size)]
        return Balance(weights,pick.key,count,weights.indices.filter{pick.value.single() and (1 shl it)!=0}.toSet())
    }
    fun balanceSolved(p:Balance,chosen:Set<Int>)=chosen.size==p.count&&chosen.all{it in p.weights.indices}&&chosen.sumOf{p.weights[it]}==p.target

    data class Recipe(val items:List<String>,val parts:Set<String>,val result:String,val clue:String)
    fun recipe(level:Int):Recipe=when(level%4){
        0->Recipe(listOf("Stick","Magnet","Brush","Stone"),setOf("Stick","Magnet"),"Magnetic tool","A steel key is too far to reach.")
        1->Recipe(listOf("Battery","Flashlight","Rope","Stone"),setOf("Battery","Flashlight"),"Working flashlight","The inscription is hidden in darkness.")
        2->Recipe(listOf("Key bow","Key blade","Brush","Rope"),setOf("Key bow","Key blade"),"Repaired key","The key is broken in two.")
        else->Recipe(listOf("Rope","Hook","Stone","Battery"),setOf("Rope","Hook"),"Retrieval tool","A key lies deep inside a well.")
    }
    fun combine(p:Recipe,selected:Set<String>):String?=p.result.takeIf{selected==p.parts}
}
