import com.kutija.thinkdifferent.*
fun main(){
val steps=mapOf(1 to listOf(Action.KEY,Action.DOOR),2 to listOf(Action.MOVE_SIGN,Action.KEY,Action.DOOR),4 to listOf(Action.PULL),5 to listOf(Action.BOTH),6 to listOf(Action.RED),7 to listOf(Action.BRIGHT),9 to listOf(Action.CORNER),10 to listOf(Action.WAIT),11 to listOf(Action.MOVE_SIGN,Action.KEY,Action.DOOR),12 to listOf(Action.SHAKE),13 to listOf(Action.ROTATE),14 to listOf(Action.QUESTION),15 to listOf(Action.TINY),18 to listOf(Action.OPEN_DOOR),19 to listOf(Action.LEFT),20 to listOf(Action.SKIP))
val codes=mapOf(3 to "2580",8 to "4",16 to "16",17 to "0017")
for(n in 1..20){val p=Puzzle(n);check(Levels[n].hints.size==3);check(!p.act(Action.CODE,"wrong"));if(n in codes){check(p.act(Action.CODE,codes.getValue(n)))}else{val s=steps.getValue(n);s.dropLast(1).forEach{check(!p.act(it))};check(p.act(s.last()))};check(p.solved);check(!p.act(Action.DOOR));println("PASS level $n")}
for(n in listOf(2,11)){val p=Puzzle(n);p.act(Action.KEY);check(!p.hasKey);check(!p.act(Action.DOOR));p.act(Action.MOVE_SIGN);p.act(Action.KEY);check(p.act(Action.DOOR))}
check(!Puzzle(17).act(Action.CODE,"17"));println("PASS hidden keys and leading zeros")
}
