package com.kutija.thinkdifferent

import kotlin.random.Random

object AdvancedLogic {
    data class GearPuzzle(val target:List<Int>,val start:List<Int>,val shortest:Int){
        val budget=shortest+2
    }
    fun rotate(positions:List<Int>,i:Int,direction:Int):List<Int>{
        require(i in positions.indices&&direction in listOf(-1,1))
        return positions.mapIndexed{j,v->Math.floorMod(v+when(kotlin.math.abs(j-i)){0->direction;1->-direction;else->0},8)}
    }
    private fun encode(p:List<Int>)=p.foldIndexed(0){i,a,v->a or (v shl (3*i))}
    private fun decode(state:Int,n:Int)=List(n){(state shr (3*it)) and 7}
    private fun distances(target:List<Int>):IntArray{
        val n=target.size
        val dist=IntArray(1 shl (3*n)){-1}
        val queue=IntArray(dist.size);var head=0;var tail=0
        val start=encode(target);dist[start]=0;queue[tail++]=start
        while(head<tail){
            val u=queue[head++];val p=decode(u,n)
            for(i in 0 until n)for(dir in listOf(-1,1)){
                val v=encode(rotate(p,i,dir))
                if(dist[v]<0){dist[v]=dist[u]+1;queue[tail++]=v}
            }
        }
        return dist
    }
    fun gears(level:Int):GearPuzzle{
        val rng=Random(level*12371+37)
        val count=if(level<61)3 else 4
        val target=List(count){rng.nextInt(8)}
        val dist=distances(target)
        val requested=when{level<=20->4;level<=40->5;level<=60->6;level<=80->8;else->10}
        val depth=minOf(requested,dist.maxOrNull()!!)
        val candidates=dist.indices.filter{dist[it]==depth}
        return GearPuzzle(target,decode(candidates[rng.nextInt(candidates.size)],count),depth)
    }
    fun gearDistance(start:List<Int>,target:List<Int>):Int=distances(target)[encode(start)]

    data class CodeClue(val digits:List<Int>,val exact:Int,val misplaced:Int)
    data class CodePuzzle(val digits:Int,val secret:List<Int>,val clues:List<CodeClue>)
    fun score(secret:List<Int>,guess:List<Int>):Pair<Int,Int>{
        val exact=secret.zip(guess).count{(a,b)->a==b}
        val common=(0..5).sumOf{d->minOf(secret.count{it==d},guess.count{it==d})}
        return exact to common-exact
    }
    fun codes(length:Int):List<List<Int>>{
        fun recurse(prefix:List<Int>):List<List<Int>> =
            if(prefix.size==length)listOf(prefix) else (0..5).filter{it !in prefix}.flatMap{recurse(prefix+it)}
        return recurse(emptyList())
    }
    fun code(level:Int):CodePuzzle{
        val length=if(level<81)3 else 4
        val rng=Random(level*7829+11);val all=codes(length)
        val secret=all[rng.nextInt(all.size)]
        var remaining=all
        val clues=mutableListOf<CodeClue>()
        val guesses=all.filter{it!=secret}.shuffled(rng)
        // Choose informative rows, never print the secret as a clue.
        while(remaining.size>1){
            val ranked=guesses.filter{g->clues.none{it.digits==g}}.map{guess->
                val mark=score(secret,guess)
                val subset=remaining.filter{score(it,guess)==mark}
                Triple(guess,mark,subset)
            }.filter{it.third.size<remaining.size}
            val best=ranked.minByOrNull{it.third.size}?:error("No distinguishing clue")
            clues.add(CodeClue(best.first,best.second.first,best.second.second));remaining=best.third
        }
        return CodePuzzle(length,secret,clues)
    }
    fun codeSolutions(p:CodePuzzle)=codes(p.digits).filter{candidate->p.clues.all{score(candidate,it.digits)==(it.exact to it.misplaced)}}

    data class GridPuzzle(val size:Int,val solution:List<Int>,val given:List<Int>)
    private fun permutations(n:Int):List<List<Int>>{
        fun recurse(p:List<Int>):List<List<Int>> = if(p.size==n)listOf(p) else (1..n).filter{it !in p}.flatMap{recurse(p+it)}
        return recurse(emptyList())
    }
    private fun latinSquares(n:Int):List<List<Int>>{
        val rows=permutations(n);val result=mutableListOf<List<Int>>()
        fun add(board:List<Int>){
            if(board.size==n*n){result.add(board);return}
            for(row in rows)if(row.indices.all{col->(0 until board.size/n).none{r->board[r*n+col]==row[col]}})add(board+row)
        }
        add(emptyList());return result
    }
    fun grid(level:Int):GridPuzzle{
        val n=if(level<61)3 else 4
        val rng=Random(level*9967+29);val all=latinSquares(n)
        val solution=all[rng.nextInt(all.size)];val given=solution.toMutableList()
        for(i in given.indices.shuffled(rng)){
            val previous=given[i];given[i]=0
            if(all.count{candidate->given.indices.all{given[it]==0||given[it]==candidate[it]}}!=1)given[i]=previous
        }
        return GridPuzzle(n,solution,given)
    }
    fun gridSolutions(p:GridPuzzle)=latinSquares(p.size).filter{candidate->p.given.indices.all{p.given[it]==0||p.given[it]==candidate[it]}}
    fun validGrid(p:GridPuzzle,board:List<Int>):Boolean{
        if(board.size!=p.size*p.size||board.any{it !in 1..p.size})return false
        if(board.indices.any{p.given[it]!=0&&board[it]!=p.given[it]})return false
        val wanted=(1..p.size).toSet()
        return (0 until p.size).all{r->(0 until p.size).map{board[r*p.size+it]}.toSet()==wanted&&(0 until p.size).map{board[it*p.size+r]}.toSet()==wanted}
    }
}
