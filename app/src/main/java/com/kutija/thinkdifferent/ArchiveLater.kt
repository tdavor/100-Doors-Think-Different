package com.kutija.thinkdifferent

import com.kutija.thinkdifferent.ArchiveRules.Spec
import com.kutija.thinkdifferent.ArchiveRules.bi
import com.kutija.thinkdifferent.ArchiveRules.list
import com.kutija.thinkdifferent.ArchiveRules.set
import com.kutija.thinkdifferent.ArchiveRules.swap
import com.kutija.thinkdifferent.ArchiveRules.dirs
import com.kutija.thinkdifferent.ArchiveRules.adj
import com.kutija.thinkdifferent.ArchiveRules.choice
import kotlin.math.abs

internal object ArchiveLater {
    fun spec(n:Int):Spec=when(n){
        59->{
            val sizes=list(3,2,2,1,1);val capacity=list(4,3,2)
            fun load(s:List<Int>,bin:Int)=s.indices.filter{s[it]==bin}.sumOf{sizes[it]}
            Spec(bi("The museum crates","Museilådorna"),bi("Pack all five artifacts in the three crates. Capacities are 4, 3 and 2 spaces. Pack in the displayed order. Artifact 2 must go in B and artifact 3 in C.","Packa alla fem föremål i tre lådor. Kapaciteterna är 4, 3 och 2 platser. Packa i den visade ordningen. Föremål 2 måste i B och föremål 3 i C."),bi("Reserve space for the constrained artifacts.","Reservera plats för föremålen med villkor."),bi("The largest artifact needs crate A.","Det största föremålet behöver låda A."),bi("Pack A, B, C, A, B.","Packa A, B, C, A, B."),emptyList(),3,list(0,1,2,0,1),
                {s->(0..2).map{b->"${'A'+b}  ${load(s,b)}/${capacity[b]}"}},{s,sv->if(s.size==5)""else (if(sv)"Nästa föremål: "else "Next artifact: ")+"▰".repeat(sizes[s.size])},
                {s,a->if(s.size>=5||load(s,a)+sizes[s.size]>capacity[a]||s.size==1&&a!=1||s.size==2&&a!=2)s else s+a},{it.size==5})
        }
        60->{
            val walls=setOf(5,6,9);val goal=15
            fun run(program:List<Int>):Boolean{
                var pos=0;var dir=1;var key=false
                for(cmd in program)when(cmd){0->{val next=CuriosityRules.adjacent(pos,dir,4)?:return false;if(next in walls)return false;pos=next;if(pos==12)key=true};1->dir=(dir+3)%4;2->dir=(dir+1)%4;else->return false}
                return pos==goal&&key
            }
            Spec(bi("The clockwork messenger","Den mekaniska budbäraren"),bi("Build a program for the messenger, facing right at the start. Collect the key at bottom-left and reach the exit at bottom-right. ↑ means forward in the current direction; ↶ and ↷ turn in place. Press ▶ to run.","Bygg ett program för budbäraren som börjar vänd åt höger. Hämta nyckeln nere till vänster och nå utgången nere till höger. ↑ betyder framåt i aktuell riktning; ↶ och ↷ vrider på plats. Tryck ▶ för att köra."),bi("The machine follows instructions literally.","Maskinen följer instruktionerna bokstavligt."),bi("Turn right first, walk down to the key, then turn left.","Sväng höger först, gå ned till nyckeln och sväng sedan vänster."),bi("↷ ↑ ↑ ↑ ↶ ↑ ↑ ↑ ▶.","↷ ↑ ↑ ↑ ↶ ↑ ↑ ↑ ▶."),emptyList(),4,list(2,0,0,0,1,0,0,0,3),
                {listOf("↑","↶","↷","▶")},{s,_->"▶ · · ·\n· ■ ■ ·\n· ■ · ·\n🗝 · · ◎\n"+s.filter{it in 0..2}.joinToString(" "){listOf("↑","↶","↷")[it]}},
                {s,a->if(a==3){if(run(s))list(-1)else s}else if(s.size<32)s+a else s},{it==list(-1)})
        }
        61->{
            val start=list(2,2,4,4,0,4,2,2,4)
            fun slide(s:List<Int>,d:Int):List<Int>{
                val out=s.toMutableList()
                for(line in 0..2){
                    val ids=(0..2).map{k->when(d){0->k*3+line;1->line*3+2-k;2->(2-k)*3+line;else->line*3+k}}
                    val items=ids.map{s[it]}.filter{it!=0};val merged=mutableListOf<Int>();var i=0
                    while(i<items.size){if(i+1<items.size&&items[i]==items[i+1]){merged.add(items[i]*2);i+=2}else{merged.add(items[i]);i++}}
                    ids.forEachIndexed{k,id->out[id]=merged.getOrElse(k){0}}
                }
                return out
            }
            Spec(bi("The merging crystals","De sammansmältande kristallerna"),bi("Slide the whole tray. Equal crystals merge once per slide. Create a crystal of value 16; no new crystals appear.","Skjut hela brickan. Lika kristaller smälter samman en gång per drag. Skapa en kristall med värde 16; inga nya uppstår."),bi("Concentrate large crystals along one edge.","Samla stora kristaller längs en kant."),bi("A crystal can only merge with an equal value.","En kristall kan bara smälta samman med samma värde."),bi("From Reset: ↑ → ↑.","Från Återställ: ↑ → ↑."),start,4,list(0,1,0),
                {(0..3).map(::dirs)},{s,_->s.chunked(3).joinToString("\n"){row->row.joinToString("    "){if(it==0)"·"else it.toString()}}},::slide,{it.any{v->v>=16}})
        }
        62->{
            val train=list(4,2,1,3,5)
            fun move(s:List<Int>,a:Int):List<Int>{
                val main=s[0];val out=s[1];val siding=s.drop(2)
                return when(a){0->if(main<train.size&&train[main]==out+1)list(main+1,out+1)+siding else s
                    1->if(main<train.size)list(main+1,out)+siding+train[main]else s
                    else->if(siding.lastOrNull()==out+1)list(main,out+1)+siding.dropLast(1)else s}
            }
            Spec(bi("The shunting yard","Växlingsbangården"),bi("Send wagons 1–5 in order. M = main track, S = siding, E = exit. Move the first wagon from M, or the last wagon from S.","Skicka vagnarna 1–5 i ordning. M = huvudspår, S = sidospår, E = utgång. Flytta första vagnen från M eller sista vagnen från S."),bi("Park wagons that must wait.","Parkera vagnar som måste vänta."),bi("Move 4 and 2 to the siding; send 1 out first.","Flytta 4 och 2 till sidospåret; skicka ut 1 först."),bi("From Reset: M→S, M→S, M→E, S→E, M→E, S→E, M→E.","Från Återställ: M→S, M→S, M→E, S→E, M→E, S→E, M→E."),list(0,0),3,list(1,1,0,2,0,2,0),
                {listOf("M → E","M → S","S → E")},{s,sv->(if(sv)"Huvud"else "Main")+" M: "+train.drop(s[0]).joinToString(" ")+"\n"+(if(sv)"Sido"else "Siding")+" S: "+s.drop(2).joinToString(" ")+"\n"+(if(sv)"Ut"else "Exit")+" E: "+(1..s[1]).joinToString(" ")},::move,{it[1]==5})
        }
        63->{
            val initial=list(1,2,3,6,5,4)
            val target=list(1,5,4,6,2,3)
            fun roll(s:List<Int>,d:Int)=when(d){
                0->list(s[4],s[0],s[2],s[1],s[3],s[5])
                1->list(s[5],s[1],s[0],s[2],s[4],s[3])
                2->list(s[1],s[3],s[2],s[4],s[0],s[5])
                else->list(s[2],s[1],s[3],s[5],s[4],s[0])
            }
            Spec(bi("The rolling die","Den rullande tärningen"),bi("Roll the die until the three visible faces match the seal: top 1, north 5, east 4. Every roll changes four faces.","Rulla tärningen tills de tre synliga sidorna matchar sigillet: ovansida 1, norr 5, öst 4. Varje rullning ändrar fyra sidor."),bi("Opposite faces always add to seven.","Motstående sidor har alltid summan sju."),bi("A sequence of rolls can rotate the die without changing its top face in the end.","En följd av rullningar kan vrida tärningen utan att ovansidan ändras i slutet."),bi("From Reset: ↑ → → ↓.","Från Återställ: ↑ → → ↓."),initial,4,list(0,1,1,2),
                {(0..3).map(::dirs)},{s,_->"    [${s[1]}]\n[${s[5]}] [${s[0]}] [${s[2]}]\n    [${s[4]}]\n    [${s[3]}]\n◎ 1 / 5 / 4"},::roll,{it==target})
        }
        64->{
            val nums=list(2,3,4,5)
            fun eval(tokens:List<Int>):List<Int>?{
                val stack=mutableListOf<Int>()
                for(t in tokens){if(t<4)stack.add(nums[t])else{
                    if(stack.size<2)return null
                    val b=stack.removeAt(stack.lastIndex);val a=stack.removeAt(stack.lastIndex)
                    val value=when(t){4->a+b;5->a-b;6->a*b;else->if(b!=0&&a%b==0)a/b else return null}
                    stack.add(value)
                }}
                return stack
            }
            Spec(bi("The expression forge","Uttryckssmedjan"),bi("Use all four numbers exactly once to forge 26. Numbers go on the stack; an operator combines its top two values.","Använd alla fyra tal exakt en gång för att smida 26. Tal läggs på stapeln; en operator kombinerar de två översta värdena."),bi("Two products can be added together.","Två produkter kan adderas."),bi("2×3 and 4×5 form the two needed values.","2×3 och 4×5 bildar de två värdena."),bi("Enter 2 3 × 4 5 × +.","Ange 2 3 × 4 5 × +."),emptyList(),4,list(0,1,6,2,3,6,4),
                {s->nums.mapIndexed{i,v->if(i in s)"✓ $v"else v.toString()}+listOf("+","−","×","÷")},{s,sv->(if(sv)"Stapeln: "else "Stack: ")+eval(s).orEmpty().joinToString(" | ")+"   → 26"},
                {s,a->if(a<4&&a in s||eval(s+a)==null)s else s+a},{s->(0..3).all{it in s}&&eval(s)==list(26)})
        }
        65->{
            val target=list(0,2,1,2)
            fun valid(s:List<Int>)=s[0]==0&&s[2]==s[0]+1&&s[1]==s[2]+1&&s[3]==s[1]
            Spec(bi("The crossing timetable","Korsningens tidtabell"),bi("Assign each of four couriers a departure slot 0–3. A starts at 0. C departs one slot after A; B one after C. D departs together with B on the parallel bridge.","Tilldela fyra kurirer en avgångstid 0–3. A börjar vid 0. C åker ett steg efter A, B ett efter C. D åker samtidigt som B på parallellbron."),bi("Two couriers can use different bridges at the same time.","Två kurirer kan använda olika broar samtidigt."),bi("A fixes C; C fixes B; D shares B's slot.","A bestämmer C, C bestämmer B, D delar B:s tid."),bi("A=0, B=2, C=1, D=2.","A=0, B=2, C=1, D=2."),list(0,0,0,0),2,list(1,1,2,3,3),
                {s->s.mapIndexed{i,v->"${'A'+i}  •  $v"}},{s,_->(0..3).joinToString("\n"){slot->"$slot : "+s.indices.filter{s[it]==slot}.joinToString(" "){('A'+it).toString()}}},
                {s,a->set(s,a,(s[a]+1)%4)},::valid)
        }
        66->{
            val target=setOf(0,1,2,5,7,10,11,12,13,14,17,19,22)
            fun runs(v:List<Int>):List<Int>{val result=mutableListOf<Int>();var count=0;for(x in v){if(x==1)count++else if(count>0){result.add(count);count=0}};if(count>0)result.add(count);return result.ifEmpty{listOf(0)}}
            val answer=List(25){if(it in target)1 else 0}
            val rows=(0..4).map{r->runs(answer.subList(r*5,r*5+5))}
            val cols=(0..4).map{c->runs((0..4).map{r->answer[r*5+c]})}
            fun check(s:List<Int>)=(0..4).all{r->runs(s.subList(r*5,r*5+5))==rows[r]}&&(0..4).all{c->runs((0..4).map{r->s[r*5+c]})==cols[c]}
            Spec(bi("The hidden pixel picture","Den dolda pixelbilden"),bi("Paint the grid according to run clues. Each number gives the length of a filled group, in order. Separate groups with at least one empty cell. 0 means no filled cells.","Måla rutnätet efter grupperna. Varje tal anger längden på en fylld grupp i ordning. Skilj grupper med minst en tom ruta. 0 betyder inga fyllda rutor."),bi("Start with the row marked 5.","Börja med raden märkt 5."),bi("Compare row and column clues whenever you fill a square.","Jämför rad- och kolumnledtrådar varje gång du fyller en ruta."),bi("Rows from top: ■■■·· / ■·■·· / ■■■■■ / ··■·■ / ··■··.","Rader uppifrån: ■■■·· / ■·■·· / ■■■■■ / ··■·■ / ··■··."),List(25){0},5,target.sorted(),
                {s->s.map{if(it==1)"■"else "·"}},{_,sv->(if(sv)"Rader: "else "Rows: ")+rows.joinToString(" / "){it.joinToString(" ")}+"\n"+(if(sv)"Kolumner: "else "Cols: ")+cols.joinToString(" / "){it.joinToString(" ")}},
                {s,a->set(s,a,1-s[a])},::check)
        }
        67->{
            val answer=list(3,1,5,7)
            val braille=listOf("⠁","⠃","⠉","⠙","⠑","⠋","⠛","⠓","⠊")
            Spec(bi("The raised inscription","Den upphöjda inskriptionen"),bi("Use the reference chart to decode four Braille digit patterns. Enter the digits in the displayed order.","Använd referenstabellen för att avkoda fyra siffermönster i punktskrift. Ange siffrorna i visad ordning."),bi("Compare the positions of the raised dots.","Jämför de upphöjda punkternas positioner."),bi("The first symbol has the same dots as digit 4.","Första symbolen har samma punkter som siffran 4."),bi("Enter 4 2 6 8.","Ange 4 2 6 8."),emptyList(),3,answer,
                {(1..9).map{it.toString()}},{s,_->"⠙  ⠃  ⠋  ⠓\n"+braille.mapIndexed{i,v->"$v=${i+1}"}.chunked(3).joinToString("\n"){it.joinToString("   ")}+"\n"+s.joinToString(" "){(it+1).toString()}},
                {s,a->if(s.size==4)list(a)else s+a},{it==answer})
        }
        68->{
            fun turn(s:List<Int>,a:Int):List<Int>{
                val take=a+1;val remaining=s[0];if(remaining<=0||take>remaining)return s
                val left=remaining-take;if(left==0)return list(0,1)
                val response=(left%4).let{if(it==0)1 else it}.coerceAtMost(left)
                return list(left-response,if(left==response)-1 else 0)
            }
            Spec(bi("The guardian's wager","Väktarens vadslagning"),bi("Take one, two or three stones; the guardian then takes one to three. Whoever takes the last stone wins. Ten stones remain.","Ta en, två eller tre stenar; väktaren tar sedan en till tre. Den som tar sista stenen vinner. Tio stenar återstår."),bi("Think backwards from the last stone.","Tänk bakåt från sista stenen."),bi("Leave multiples of four for the guardian.","Lämna multiplar av fyra till väktaren."),bi("Take 2 first, then 3 whenever the guardian takes 1.","Ta först 2, sedan 3 varje gång väktaren tar 1."),list(10,0),3,list(1,2,2),
                {listOf("−1","−2","−3")},{s,sv->if(s[1]<0)if(sv)"Väktaren vann. Återställ."else "The guardian won. Reset."else "● ".repeat(s[0])},::turn,{it[1]==1})
        }
        69->{
            val edges=listOf(0 to 1,1 to 2,2 to 3,3 to 4,4 to 5,5 to 0,0 to 2,1 to 3,2 to 4,3 to 5)
            fun valid(s:List<Int>)=edges.all{(a,b)->s[a]!=s[b]}
            val colors=listOf("🔴","🔵","🟢")
            Spec(bi("The kingdom's borders","Rikets gränser"),bi("Colour the six territories with three colours. Territories connected by a border must have different colours.","Färglägg sex områden med tre färger. Områden med gemensam gräns måste ha olika färger."),bi("A triangle forces three different colours.","En triangel kräver tre olika färger."),bi("Start with A, B and C; propagate their colours through the borders.","Börja med A, B och C; sprid färgerna enligt gränserna."),bi("A red, B blue, C green, D red, E blue, F green.","A röd, B blå, C grön, D röd, E blå, F grön."),List(6){0},3,list(1,2,2,4,5,5),
                {s->s.mapIndexed{i,v->"${'A'+i} ${colors[v]}"}},{_,_->edges.joinToString("  "){(a,b)->"${'A'+a}—${'A'+b}"}},
                {s,a->set(s,a,(s[a]+1)%3)},::valid)
        }
        70->{
            val target=setOf(5,6,7,18,23)
            fun valid(s:List<Int>):Boolean{
                val occupied=s.indices.filter{s[it]==1}.toSet()
                if(occupied.size!=5)return false
                if((0..4).map{r->occupied.count{it/5==r}}!=list(0,3,0,1,1)||(0..4).map{c->occupied.count{it%5==c}}!=list(1,1,1,2,0))return false
                val unseen=occupied.toMutableSet();val ships=mutableListOf<Set<Int>>()
                while(unseen.isNotEmpty()){val first=unseen.first();unseen.remove(first);val ship=mutableSetOf(first);val queue=ArrayDeque<Int>();queue.add(first);while(queue.isNotEmpty()){for(j in adj(queue.removeFirst(),5))if(unseen.remove(j)){ship.add(j);queue.add(j)}};ships.add(ship)}
                return ships.map{it.size}.sorted()==list(2,3)&&ships.all{ship->ship.map{it/5}.distinct().size==1||ship.map{it%5}.distinct().size==1}&&ships[0].none{a->ships[1].any{b->abs(a/5-b/5)<=1&&abs(a%5-b%5)<=1}}
            }
            Spec(bi("The sunken fleet","Den sjunkna flottan"),bi("Find one three-cell ship and one two-cell ship. Ships are straight and cannot touch, even diagonally. Match the sonar totals.","Hitta ett skepp med tre rutor och ett med två. Skeppen är raka och får inte vidröra varandra, inte ens diagonalt. Matcha sonarens summor."),bi("The second row contains three ship cells.","Andra raden innehåller tre skeppsrutor."),bi("The last column is empty; the fourth has two cells.","Sista kolumnen är tom; fjärde har två rutor."),bi("Fill row 2 columns 1–3, and rows 4–5 column 4.","Fyll rad 2 kolumn 1–3 och rad 4–5 kolumn 4."),List(25){0},5,target.sorted(),
                {s->s.map{if(it==1)"▰"else "≈"}},{_,sv->if(sv)"Rader 0 3 0 1 1\nKolumner 1 1 1 2 0"else "Rows 0 3 0 1 1\nCols 1 1 1 2 0"},
                {s,a->set(s,a,1-s[a])},::valid)
        }
        71->{
            val goal=list(2,2,2,0,1,1,1)
            fun move(s:List<Int>,i:Int):List<Int>{
                val e=s.indexOf(0);val d=e-i
                val ok=s[i]==1&&d in 1..2&&(d==1||s[i+1]==2)||s[i]==2&&d in -2..-1&&(d==-1||s[i-1]==1)
                return if(ok)swap(s,i,e)else s
            }
            Spec(bi("The frogs' exchange","Grodornas platsbyte"),bi("Exchange the three right-facing frogs and three left-facing frogs. They move only forward, one space or over one opposite frog.","Byt plats på tre höger- och tre vänstervända grodor. De går bara framåt, ett steg eller över en groda som vänder åt andra hållet."),bi("Do not trap two opposing frogs against each other.","Lås inte två motstående grodor mot varandra."),bi("Alternate groups and use jumps to keep the empty space useful.","Växla grupper och använd hopp så att tomrutan förblir användbar."),bi("From Reset tap positions: 3,5,6,4,2,1,3,5,7,6,4,2,3,5,4.","Från Återställ: tryck position 3,5,6,4,2,1,3,5,7,6,4,2,3,5,4."),list(1,1,1,0,2,2,2),7,list(2,4,5,3,1,0,2,4,6,5,3,1,2,4,3),
                {s->s.map{listOf("·","▶","◀")[it]}},{_,_->"◀ ◀ ◀ · ▶ ▶ ▶"},::move,{it==goal})
        }
        72->{
            val digitSegments=listOf(setOf(0,1,2,3,4,5),setOf(1,2),setOf(0,1,3,4,6),setOf(0,1,2,3,6),setOf(1,2,5,6),setOf(0,2,3,5,6),setOf(0,2,3,4,5,6),setOf(0,1,2),setOf(0,1,2,3,4,5,6),setOf(0,1,2,3,5,6))
            val initial=List(22){i->if(i==21||i%7 in digitSegments[listOf(6,4,4)[i/7]])1 else 0}+list(-1,0)
            fun digits(s:List<Int>)=(0..2).map{d->digitSegments.indexOf((0..6).filter{s[d*7+it]==1}.toSet())}
            fun won(s:List<Int>):Boolean{val d=digits(s);return s[23]==1&&d.all{it>=0}&&(if(s[21]==1)d[0]+d[1] else d[0]-d[1])==d[2]}
            fun move(s:List<Int>,a:Int):List<Int>{
                if(s[23]==1)return s
                return if(s[22]<0){if(s[a]==1)set(s,22,a)else s}
                else if(a==s[22])set(s,22,-1)else if(s[a]==0)set(set(set(set(s,s[22],0),a,1),22,-1),23,1)else s
            }
            Spec(bi("One matchstick","En tändstickas skillnad"),bi("Make 6 + 4 = 4 true by moving exactly one match. Choose a lit segment, then an empty one. Segments A–G follow the display labels.","Gör 6 + 4 = 4 sant genom att flytta exakt en sticka. Välj ett tänt segment och sedan ett tomt. Segment A–G följer displayens etiketter."),bi("The operator can change too.","Räknetecknet kan också ändras."),bi("Turning plus into minus releases one stick.","Att göra plus till minus frigör en sticka."),bi("Move + vertical to digit 1 segment B; 8−4=4.","Flytta + lodrätt till siffra 1 segment B; 8−4=4."),initial,7,list(21,1),
                {s->(0..21).map{i->(if(i==21)"+"else "${i/7+1}${'A'+i%7}")+" "+if(i==s[22])"★"else if(s[i]==1)"●"else "○"}},{s,_->val d=digits(s);"${d[0].takeIf{it>=0}?: "?"} ${if(s[21]==1)"+"else "−"} ${d[1].takeIf{it>=0}?: "?"} = ${d[2].takeIf{it>=0}?: "?"}\n  A\nF   B\n  G\nE   C\n  D"},::move,::won)
        }
        73->{
            val goals=list(11,22,13,4)
            fun move(s:List<Int>,a:Int):List<Int>{
                val p=s[0];if(setOf(abs(p/5-a/5),abs(p%5-a%5))!=setOf(1,2))return s
                return list(a)+((s.drop(1)+listOf(a).filter{it in goals}).distinct())
            }
            Spec(bi("The knight's pilgrimage","Springarens pilgrimsfärd"),bi("Collect every rune with the knight. Each move must be an L-shaped chess move. Runes can be collected in any order.","Samla varje runa med springaren. Varje drag måste vara ett L-format schackdrag. Runorna kan samlas i valfri ordning."),bi("A knight changes the colour of its square on every move.","En springare byter färg på rutan varje drag."),bi("Look for a rune that can be reached from the current rune.","Leta efter en runa som kan nås från den nuvarande."),bi("From Reset: row/col 3/2, 5/3, 3/4, 1/5.","Från Återställ: rad/kolumn 3/2, 5/3, 3/4, 1/5."),list(0),5,goals,
                {s->(0..24).map{when{it==s[0]->"♞";it in s.drop(1)->"✓";it in goals->"✦";else->"·"}}},{s,_->"${s.drop(1).size}/4"},::move,{it.drop(1).containsAll(goals)})
        }
        74->{
            val mines=setOf(0,7,9,14);val clues=setOf(1,2,4,5,8,10,11,12,13,15)
            fun near(i:Int)=(0..15).filter{it!=i&&abs(it/4-i/4)<=1&&abs(it%4-i%4)<=1}
            fun count(i:Int)=near(i).count{it in mines}
            fun check(s:List<Int>)=s.sum()==4&&clues.all{i->s[i]==0&&near(i).count{s[it]==1}==count(i)}
            Spec(bi("The buried traps","De begravda fällorna"),bi("Mark four traps in the unnumbered squares. Each number counts traps in the eight surrounding squares.","Markera fyra fällor i de omärkta rutorna. Varje tal räknar fällor i de åtta omgivande rutorna."),bi("The numbered squares are safe.","De numrerade rutorna är säkra."),bi("Compare numbered squares that share neighbours. Each count includes diagonal neighbours.","Jämför numrerade rutor som delar grannar. Varje tal räknar även diagonala grannar."),bi("Mark row/col 1/1, 2/4, 3/2, 4/3.","Markera rad/kolumn 1/1, 2/4, 3/2, 4/3."),List(16){0},4,mines.sorted(),
                {s->(0..15).map{if(it in clues)count(it).toString()else if(s[it]==1)"⚑"else "?"}},{s,_->"${s.sum()}/4"},
                {s,a->if(a in clues)s else set(s,a,1-s[a])},::check)
        }
        75->{
            val wave=list(1,2,1,0,-1,-2)
            val other=list(2,0,-1,0,1,-1)
            fun signal(s:List<Int>)=wave.indices.map{i->wave[i]+other[(i+s[0])%6]*(if(s[1]==0)1 else -1)}
            val target=signal(list(3,1))
            Spec(bi("The resonance chamber","Resonanskammaren"),bi("Two waves overlap. Shift the second wave and reverse its phase until the combined signal matches the engraving.","Två vågor överlappar. Förskjut andra vågen och vänd fasen tills den kombinerade signalen matchar inskriptionen."),bi("Both position and sign affect the sum.","Både position och tecken påverkar summan."),bi("Compare peaks and troughs, not just the first number.","Jämför toppar och dalar, inte bara första talet."),bi("Shift three times and invert the phase.","Förskjut tre gånger och vänd fasen."),list(0,0),2,list(0,0,0,1),
                {listOf("↻ Δ","±")},{s,sv->(if(sv)"Mål"else "Target")+": "+target.joinToString(" ")+"\n"+(if(sv)"Signal"else "Signal")+": "+signal(s).joinToString(" ")+"\nΔ=${s[0]}  ${if(s[1]==0)"+"else "−"}"}, {s,a->if(a==0)set(s,0,(s[0]+1)%6)else set(s,1,1-s[1])},{signal(it)==target})
        }
        76->{
            val walls=setOf(4,5,7,8,9,11,12,13)
            fun move(s:List<Int>,a:Int):List<Int>{
                if(a>=4)return set(s,1,a-4)
                val next=CuriosityRules.adjacent(s[0],a,4)?:return s
                if(next in walls||next==6&&s[1]!=0)return s
                return list(next,s[1],if(next==14)1 else s[2])
            }
            Spec(bi("Rewrite the rule","Skriv om regeln"),bi("The stone obeys the written rule. Choose what STONE becomes (floor ·, wall ■ or solid crystal ◆). Move with arrows, collect the key and reach the exit. Only floor is passable.","Stenen följer den skrivna regeln. Välj vad STEN blir (golv ·, vägg ■ eller fast kristall ◆). Flytta med pilarna, hämta nyckeln och nå utgången. Bara golv går att beträda."),bi("The obstacle is a rule, not a physical lock.","Hindret är en regel, inte ett fysiskt lås."),bi("A floor is walkable; a wall is not.","Ett golv går att beträda; en vägg gör det inte."),bi("Choose STONE IS FLOOR, then → → ↓ ↓ ↓ →.","Välj STEN ÄR GOLV, sedan → → ↓ ↓ ↓ →."),list(0,1,0),4,list(4,1,1,2,2,2,1),
                {listOf("↑","→","↓","←","STONE = ·","STONE = ■","STONE = ◆")},{s,_->(0..3).joinToString("\n"){r->(0..3).joinToString("   "){c->val i=r*4+c;when{ i==s[0]->"●";i in walls->"■";i==6->listOf("·","■","◆")[s[1]];i==14&&s[2]==0->"🗝";i==15->"◎";else->"·"}}}},::move,{it[0]==15&&it[2]==1})
        }
        77->{
            val transitions=listOf(list(1,2),list(3,0),list(0,3),list(2,4),list(4,4))
            Spec(bi("The state machine","Tillståndsmaskinen"),bi("The seal is a machine with five states. At each state, red and blue take different exits. Reach E from A using the transition table.","Sigillet är en maskin med fem tillstånd. I varje tillstånd leder rött och blått till olika utgångar. Nå E från A med övergångstabellen."),bi("Work backwards from E.","Arbeta bakåt från E."),bi("Only D has a direct transition into E.","Bara D har en direkt övergång till E."),bi("Red, red, blue.","Röd, röd, blå."),list(0),2,list(0,0,1),
                {listOf("🔴","🔵")},{s,_->(if(s[0]==4)"◎"else ('A'+s[0]).toString())+"\n"+(0..3).joinToString("\n"){i->"${'A'+i}: 🔴→${'A'+transitions[i][0]}  🔵→${'A'+transitions[i][1]}"}},
                {s,a->list(transitions[s[0]][a])},{it[0]==4})
        }
        79->{
            val initial=list(1,0,2,0,0,2,1,0,0,1,2,0,0,2,0,1)
            fun move(s:List<Int>,a:Int):List<Int>{
                if(s[a]!=0)return s
                val captured=mutableSetOf<Int>();val x=a%4;val y=a/4
                for(dx in -1..1)for(dy in -1..1){if(dx==0&&dy==0)continue;var i=x+dx;var j=y+dy;val line=mutableListOf<Int>()
                    while(i in 0..3&&j in 0..3&&s[j*4+i]==2){line.add(j*4+i);i+=dx;j+=dy}
                    if(line.isNotEmpty()&&i in 0..3&&j in 0..3&&s[j*4+i]==1)captured.addAll(line)
                }
                if(captured.isEmpty())return s
                return s.mapIndexed{i,v->if(i==a||i in captured)1 else v}
            }
            Spec(bi("The reversing stones","De vändbara stenarna"),bi("Place a white stone in an empty square to trap black stones between two white stones. Capture every black stone; lines may be diagonal.","Placera en vit sten i en tom ruta för att fånga svarta stenar mellan två vita. Fånga alla svarta stenar; linjer får vara diagonala."),bi("A black stone changes only when bracketed.","En svart sten vänds bara när den är innesluten."),bi("One placement can capture several directions at once.","En placering kan fånga flera riktningar samtidigt."),bi("From Reset: row/col 1/2, 1/4, 4/3, 4/1.","Från Återställ: rad/kolumn 1/2, 1/4, 4/3, 4/1."),initial,4,list(1,3,14,12),
                {s->s.map{listOf("·","⚪","⚫")[it]}},{s,_->"⚫ ${s.count{it==2}}"},::move,{2 !in it})
        }
        80->{
            val initial=list(0,0,0,0,-1)
            fun move(s:List<Int>,a:Int):List<Int>{
                val picked=s[4]
                if(picked<0)return if((0..3).any{s[it]==a})set(s,4,a)else s
                if(a==picked)return set(s,4,-1)
                val disk=(0..3).firstOrNull{s[it]==picked}?:return set(s,4,-1)
                val top=(0..3).firstOrNull{s[it]==a}
                if(top!=null&&top<disk)return set(s,4,-1)
                return set(set(s,disk,a),4,-1)
            }
            fun hanoi(k:Int,a:Int,b:Int,c:Int):List<Int> = if(k==0)emptyList()else hanoi(k-1,a,c,b)+list(a,b)+hanoi(k-1,c,b,a)
            val sol=hanoi(4,0,2,1)
            Spec(bi("The four-disc tower","Tornet med fyra skivor"),bi("Move the four discs from A to C. Select a source tower and a destination. A larger disc may never rest on a smaller one.","Flytta fyra skivor från A till C. Välj ett källtorn och ett mål. En större skiva får aldrig ligga på en mindre."),bi("Move the smallest disc frequently.","Flytta den minsta skivan ofta."),bi("Move the top three discs to B before moving the largest to C.","Flytta de översta tre skivorna till B innan den största flyttas till C."),bi("From Reset: ","Från Återställ: ").let{bi(it.en+sol.chunked(2).joinToString(" "){(a,b)->"${'A'+a}→${'A'+b}"},it.sv+sol.chunked(2).joinToString(" "){(a,b)->"${'A'+a}→${'A'+b}"})},initial,3,sol,
                {s->(0..2).map{i->(if(s[4]==i)"★ "else "")+('A'+i)+"\n"+(0..3).filter{s[it]==i}.joinToString("\n"){"━".repeat(it+1)}.ifEmpty{"│"}}},{_,_->"A → C"},::move,{it.take(4).all{v->v==2}})
        }
        84->{
            val edges=listOf(0 to 1,1 to 2,0 to 3,2 to 4,3 to 4)
            val goal=list(2,3,3,2,2)
            fun totals(s:List<Int>)=List(5){i->edges.indices.filter{edges[it].first==i||edges[it].second==i}.sumOf{s[it]}}
            fun check(s:List<Int>):Boolean{
                if(totals(s)!=goal)return false
                val connected=mutableSetOf(0)
                repeat(5){edges.forEachIndexed{i,(a,b)->if(s[i]>0&&(a in connected||b in connected)){connected.add(a);connected.add(b)}}}
                return connected.size==5
            }
            Spec(bi("The island bridges","Öarnas broar"),bi("Build zero, one or two bridges on each indicated connection. Every island must have its required degree and all islands must be connected.","Bygg noll, en eller två broar på varje anslutning. Varje ö måste ha rätt antal broar och alla öar måste hänga samman."),bi("The island numbers count bridges, not neighbours.","Öarnas tal räknar broar, inte grannar."),bi("Start with islands of degree two; check that the network remains connected.","Börja med öar med två broar; kontrollera att nätet hänger samman."),bi("AB=1, BC=2, AD=1, CE=1, DE=1.","AB=1, BC=2, AD=1, CE=1, DE=1."),List(5){0},3,list(0,1,1,2,3,4),
                {s->edges.mapIndexed{i,(a,b)->"${'A'+a}—${'A'+b}: ${s[i]}"}},{s,_->"A(2)—B(3)—C(3)\n│             │\nD(2)————E(2)\n"+totals(s).mapIndexed{i,v->"${'A'+i}:$v/${goal[i]}"}.joinToString("  ")},
                {s,a->set(s,a,(s[a]+1)%3)},::check)
        }
        92->{
            val pieces=listOf(setOf(0,1,4),setOf(2,3,7),setOf(5,6),setOf(8,9,10,11),setOf(0,4,8),setOf(1,2,5,6),setOf(3,7,11),setOf(9,10))
            fun counts(s:List<Int>)=List(12){cell->pieces.indices.count{s[it]==1&&cell in pieces[it]}}
            Spec(bi("The exact-cover seal","Det exakta täckningssigillet"),bi("Choose a subset of the eight engraved plates. Together they must cover all twelve sockets exactly once. Overlap is forbidden.","Välj några av de åtta ingraverade plattorna. Tillsammans ska de täcka alla tolv uttag exakt en gång. Överlappning är förbjuden."),bi("Start with a socket covered by few plates.","Börja med ett uttag som täcks av få plattor."),bi("When choosing a plate, eliminate any plate that overlaps it.","När du väljer en platta, uteslut alla som överlappar den."),bi("Choose plates A, B, C and D.","Välj plattorna A, B, C och D."),List(8){0},2,list(0,1,2,3),
                {s->pieces.mapIndexed{i,p->(if(s[i]==1)"✓ "else "")+('A'+i)+": "+p.sorted().joinToString(","){(it+1).toString()}}},{s,_->counts(s).chunked(4).joinToString("\n"){row->row.joinToString("  "){when(it){0->"○";1->"●";else->"×"}}}},
                {s,a->set(s,a,1-s[a])},{s->counts(s).all{it==1}})
        }
        97->{
            val pegs=setOf(1,4,6,9,16,18,20,21)
            val initial=List(25){if(it in pegs)1 else 0}+list(-1)
            val solution=list(1,11,4,14,20,22,11,21,21,23,23,13,14,12)
            fun move(s:List<Int>,a:Int):List<Int>{
                val from=s[25]
                if(s[a]==1)return set(s,25,a)
                if(from<0)return s
                val dx=abs(a%5-from%5);val dy=abs(a/5-from/5)
                if(dx+dy!=2||dx!=0&&dy!=0)return s
                val mid=(a+from)/2
                if(s[mid]!=1)return s
                return set(set(set(set(s,from,0),mid,0),a,1),25,-1)
            }
            Spec(bi("The last crystal","Den sista kristallen"),bi("Jump a crystal over one adjacent crystal into an empty socket, removing the jumped crystal. Finish with exactly one crystal at the centre.","Hoppa en kristall över en intilliggande kristall till ett tomt uttag och ta bort den överhoppade. Avsluta med exakt en kristall i mitten."),bi("Work backwards from the centre socket.","Arbeta bakåt från uttaget i mitten."),bi("Every jump removes one crystal. Do not isolate a crystal at the edge.","Varje hopp tar bort en kristall. Isolera inte en kristall vid kanten."),bi("From Reset, jump cell numbers 2→12, 5→15, 21→23, 12→22, 22→24, 24→14, 15→13.","Från Återställ: hoppa ruta 2→12, 5→15, 21→23, 12→22, 22→24, 24→14, 15→13."),initial,5,solution,
                {s->(0..24).map{when{it==s[25]->"★";s[it]==1->"◆";it==12->"◎";else->"·"}}},{s,_->"◆ ${s.take(25).sum()}"},::move,{it.take(25).sum()==1&&it[12]==1})
        }
        else->error("Unknown archive door $n")
    }
}
