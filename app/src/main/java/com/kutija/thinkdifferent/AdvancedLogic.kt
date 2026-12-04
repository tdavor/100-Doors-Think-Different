package com.kutija.thinkdifferent

import kotlin.random.Random

object AdvancedLogic {
    data class GearPuzzle(val target:List<Int>,val start:List<Int>,val shortest:Int)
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
            val u=queue[head++]
            for(i in 0 until n)for(dir in -1..1 step 2){
                var v=u
                for(j in maxOf(0,i-1)..minOf(n-1,i+1)){
                    val shift=3*j;val old=(u shr shift) and 7
                    val next=(old+if(j==i)dir else -dir+8) and 7
                    v=(v and (7 shl shift).inv()) or (next shl shift)
                }
                if(dist[v]<0){dist[v]=dist[u]+1;queue[tail++]=v}
            }
        }
        return dist
    }
    fun gears(level:Int):GearPuzzle{
        val rng=Random(level*12371+37)
        val count=if(level<81)3 else 4
        val target=List(count){rng.nextInt(8)}
        val dist=distances(target)
        val requested=when{level<=20->4;level<=40->5;level<=60->6;level<=80->8;else->10}
        val depth=minOf(requested,dist.maxOrNull()!!)
        val candidates=dist.indices.filter{dist[it]==depth}
        return GearPuzzle(target,decode(candidates[rng.nextInt(candidates.size)],count),depth)
    }
    fun gearDistance(start:List<Int>,target:List<Int>):Int=distances(target)[encode(start)]
    fun gearSolution(p:GearPuzzle):List<Pair<Int,Int>>{
        val dist=distances(p.target);var state=p.start
        val moves=mutableListOf<Pair<Int,Int>>()
        while(state!=p.target){
            val current=dist[encode(state)]
            val next=state.indices.flatMap{i->listOf(-1,1).map{dir->i to dir}}.first{(i,dir)->dist[encode(rotate(state,i,dir))]==current-1}
            moves.add(next);state=rotate(state,next.first,next.second)
        }
        return moves
    }

    data class CodeClue(val digits:List<Int>,val exact:Int,val misplaced:Int)
    data class CodePuzzle(val digits:Int,val secret:List<Int>,val clues:List<CodeClue>)
    fun score(secret:List<Int>,guess:List<Int>):Pair<Int,Int>{
        var exact=0
        var left=0;var right=0
        for(i in secret.indices){if(secret[i]==guess[i])exact++;left=left or (1 shl secret[i]);right=right or (1 shl guess[i])}
        val common=Integer.bitCount(left and right)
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
        val n=if(level<81)3 else 4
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

    data class LampPuzzle(val size:Int,val start:Int,val minimum:Int)
    fun flipLamp(mask:Int,i:Int,size:Int):Int{
        require(size in 3..4&&i in 0 until size*size)
        var v=mask xor (1 shl i)
        for(j in 0 until size*size)if(kotlin.math.abs(i/size-j/size)+kotlin.math.abs(i%size-j%size)==1)v=v xor (1 shl j)
        return v
    }
    private fun lampDistances(size:Int):IntArray{
        val d=IntArray(1 shl (size*size)){-1};val queue=IntArray(d.size);var head=0;var tail=1
        d[0]=0
        val flips=IntArray(size*size){flipLamp(0,it,size)}
        while(head<tail){
            val u=queue[head++]
            for(i in flips.indices){val v=u xor flips[i];if(d[v]<0){d[v]=d[u]+1;queue[tail++]=v}}
        }
        return d
    }
    fun lamps(level:Int):LampPuzzle{
        val size=if(level<81)3 else 4
        val distances=lampDistances(size)
        val depth=minOf(if(level<61)5 else if(level<81)6 else 7,distances.maxOrNull()!!)
        val options=distances.indices.filter{distances[it]==depth}
        return LampPuzzle(size,options[Random(level*9031).nextInt(options.size)],depth)
    }
    fun lampDistance(p:LampPuzzle)=lampDistances(p.size)[p.start]
    fun lampSolution(p:LampPuzzle):List<Int>{
        val d=lampDistances(p.size);var mask=p.start;val moves=mutableListOf<Int>()
        while(mask!=0){
            val i=(0 until p.size*p.size).first{d[flipLamp(mask,it,p.size)]==d[mask]-1}
            moves.add(i);mask=flipLamp(mask,i,p.size)
        }
        return moves
    }

    // Boards selected by exhaustive breadth-first search of the 8-puzzle state space.
    // The groups have optimal solution lengths 14, 18, 22 and 24, respectively.
    private val slidingGroups=listOf(
        listOf(listOf(3,5,2,1,0,6,7,4,8),listOf(2,3,6,1,7,8,0,5,4),listOf(3,1,6,2,7,5,4,8,0),listOf(6,1,3,4,2,8,7,5,0),listOf(2,4,0,5,3,1,7,8,6),listOf(7,1,0,5,6,3,4,2,8)),
        listOf(listOf(0,6,4,3,2,8,7,1,5),listOf(7,4,2,6,8,5,0,1,3),listOf(1,3,0,7,4,8,5,2,6),listOf(1,2,0,8,3,4,5,7,6),listOf(1,5,3,4,8,7,2,6,0),listOf(7,1,6,5,0,8,2,3,4)),
        listOf(listOf(3,4,6,2,1,7,8,5,0),listOf(4,8,2,3,5,6,7,1,0),listOf(0,8,5,1,3,2,7,4,6),listOf(3,6,8,2,1,4,0,5,7),listOf(8,5,2,7,3,6,4,1,0),listOf(8,7,5,1,2,6,4,3,0)),
        listOf(listOf(0,4,7,5,1,6,8,3,2),listOf(0,2,1,4,6,8,5,3,7),listOf(4,2,5,8,1,7,3,6,0),listOf(0,5,7,1,8,4,2,6,3),listOf(5,7,6,2,8,3,1,4,0),listOf(6,8,3,4,7,5,1,2,0))
    )
    fun sliding(level:Int):List<Int>{
        val group=when{level<61->0;level<81->1;level<96->2;else->3}
        val boards=slidingGroups[group]
        return boards[Random(level*719).nextInt(boards.size)]
    }
    fun slideDistance(board:List<Int>):Int=slideSolution(board)?.size?:-1
    fun slideSolution(board:List<Int>):List<Int>?{
        data class Node(val state:List<Int>,val path:List<Int>,val cost:Int){val moves get()=path.size}
        fun h(b:List<Int>)=b.indices.sumOf{i->val v=b[i];if(v==0)0 else kotlin.math.abs(i/3-(v-1)/3)+kotlin.math.abs(i%3-(v-1)%3)}
        val q=java.util.PriorityQueue<Node>(compareBy{it.cost})
        val seen=mutableMapOf(board to 0);q.add(Node(board,emptyList(),h(board)))
        while(q.isNotEmpty()){
            val cur=q.remove()
            if(cur.state==EscapeLogic.solvedTiles)return cur.path
            if(cur.moves!=seen[cur.state])continue
            for(i in 0..8){
                val next=EscapeLogic.slide(cur.state,i);if(next==cur.state)continue
                val count=cur.moves+1
                if(count<(seen[next]?:Int.MAX_VALUE)){seen[next]=count;q.add(Node(next,cur.path+cur.state[i],count+h(next)))}
            }
        }
        return null
    }
    data class RoutePuzzle(val size:Int,val open:Set<Int>,val checkpoints:List<Int>,val steps:Int,val solution:List<Int>)
    fun adjacent(a:Int,b:Int,size:Int)=a in 0 until size*size&&b in 0 until size*size&&kotlin.math.abs(a/size-b/size)+kotlin.math.abs(a%size-b%size)==1
    fun route(level:Int):RoutePuzzle{
        val size=if(level<81)5 else 6
        val steps=when{level<61->12;level<81->16;else->20}
        val rng=Random(level*6121+42);val end=size*size-1
        var explored=0
        fun dfs(path:List<Int>):List<Int>?{
            if(++explored>35000)return null
            val last=path.last();val remaining=steps-(path.size-1)
            val h=2*(size-1)-last/size-last%size
            if(h>remaining||remaining==0&&last!=end)return null
            if(last==end)return path.takeIf{remaining==0}
            if(remaining==0)return null
            for(next in (0..end).filter{it !in path&&adjacent(last,it,size)}.shuffled(rng)){
                dfs(path+next)?.let{return it}
            }
            return null
        }
        val fallback=if(size==5&&steps==12)listOf(0,1,2,3,4,9,8,7,12,17,22,23,24)
            else (0 until size).toList()+((2*size-1) downTo size).toList()+((2*size) until 3*size).toList()+(3 until size).map{it*size+size-1}
        val solution=dfs(listOf(0))?:fallback
        check(solution.size==steps+1&&solution.first()==0&&solution.last()==end)
        val marks=if(level<81)2 else 3
        val checkpoints=(1..marks).map{solution[it*steps/(marks+1)]}
        val decoys=(0..end).filter{it !in solution}.shuffled(rng).take(if(level<61)4 else if(level<81)6 else 8)
        return RoutePuzzle(size,solution.toSet()+decoys,checkpoints,steps,solution)
    }
    fun validRoute(p:RoutePuzzle,path:List<Int>):Boolean=
        path.size==p.steps+1&&path.firstOrNull()==0&&path.lastOrNull()==p.size*p.size-1&&
        path.distinct().size==path.size&&path.all{it in p.open}&&path.zipWithNext().all{(a,b)->adjacent(a,b,p.size)}&&
        path.filter{it in p.checkpoints}==p.checkpoints
}
