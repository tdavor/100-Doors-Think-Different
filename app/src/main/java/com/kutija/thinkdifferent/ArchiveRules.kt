package com.kutija.thinkdifferent

import kotlin.math.abs

/** Authored, one-off campaign mechanisms. Shared rendering does not imply shared rules.
 * Each board has its own transition and victory predicate, plus a replayable solution. */
object ArchiveRules {
    val levels=setOf(11,17,29,31,34,35,37,38,40,41,42,44,46,47,49,52,53,54,55,56,57,59,60,61,62,63,64,65,66,67,68,69,70,71,72,73,74,75,76,77,79,80,84,92,97)
    data class Bi(val en:String,val sv:String){fun get(swedish:Boolean)=if(swedish)sv else en}
    data class Spec(val title:Bi,val instruction:Bi,val hint:Bi,val detail:Bi,val reveal:Bi,
        val initial:List<Int>,val columns:Int,val solution:List<Int>,
        val tiles:(List<Int>)->List<String>,val status:(List<Int>,Boolean)->String,
        val move:(List<Int>,Int)->List<Int>,val won:(List<Int>)->Boolean){
        fun hints(sv:Boolean)=listOf(hint.get(sv),detail.get(sv),reveal.get(sv))
    }
    fun bi(en:String,sv:String)=Bi(en,sv)
    fun list(vararg x:Int)=x.toList()
    fun set(s:List<Int>,i:Int,v:Int)=s.toMutableList().apply{this[i]=v}.toList()
    fun swap(s:List<Int>,a:Int,b:Int)=s.toMutableList().apply{val v=this[a];this[a]=this[b];this[b]=v}.toList()
    fun dirs(i:Int)=listOf("↑","→","↓","←")[i]
    fun adj(i:Int,n:Int)=listOf(i-n,i+n,if(i%n>0)i-1 else -1,if(i%n<n-1)i+1 else -1).filter{it in 0 until n*n}
    fun choice(title:Bi,instruction:Bi,hint:Bi,detail:Bi,reveal:Bi,labels:List<String>,correct:Int,cols:Int=2)=Spec(title,instruction,hint,detail,reveal,list(-1),cols,list(correct),
        {labels},{s,_->if(s[0]<0)"" else "✦"}, {_,a->list(a)}, {it[0]==correct})
    val skylineRows=listOf(2,3)
    val skylineColumns=listOf(3,2)
    fun skylineSolved(s:List<Int>):Boolean{
        if(s.size!=4||s.any{it !in 0..3}||s[0]!=1||s[3]!=0||s[1]==0||s[2]==0)return false
        return listOf(maxOf(s[0],s[1]),maxOf(s[2],s[3]))==skylineRows &&
            listOf(maxOf(s[0],s[2]),maxOf(s[1],s[3]))==skylineColumns
    }
    fun spec(n:Int):Spec=when(n){
        11->choice(bi("The torn portrait","Det trasiga porträttet"),bi("Complete the upper-left corner of the rectangular frame: its lines must extend right and down.","Fyll i rektangelramens övre vänstra hörn: linjerna ska fortsätta åt höger och nedåt."),bi("Compare the corners.","Jämför hörnen."),bi("The corner connects a line to the right and a line downward.","Hörnet förbinder en linje åt höger med en linje nedåt."),bi("Choose ┌.","Välj ┌."),listOf("┘","┐","┌","└"),2)
        17->choice(bi("The odd footprint","Det udda fotavtrycket"),bi("Five prints show the same three marks. One is reflected, not rotated.","Fem avtryck visar samma tre märken. Ett är spegelvänt, inte vridet."),bi("Look at the clockwise order of the three marks.","Titta på de tre märkenas ordning medurs."),bi("Rotate the four-cell prints in your mind; one reverses the order of the marks.","Vrid avtrycken med fyra rutor i tanken; ett vänder märkenas ordning."),bi("Choose the third print (◆ ● / · ▲).","Välj det tredje avtrycket (◆ ● / · ▲)."),listOf("● ◆\n▲ ·","▲ ●\n· ◆","◆ ●\n· ▲","· ▲\n◆ ●","◆ ·\n● ▲"),2)
        29->choice(bi("The paper shadow","Pappersskuggan"),bi("A lamp casts the outline ■ ▲ ●. Which object would cast the same outline?","En lampa kastar konturen ■ ▲ ●. Vilket föremål skulle ge samma kontur?"),bi("Ignore colours and decoration.","Bortse från färg och dekoration."),bi("The order is square, triangle, circle.","Ordningen är kvadrat, triangel, cirkel."),bi("Choose ▣ △ ◉.","Välj ▣ △ ◉."),listOf("△ ◉ ▣","◉ △ ▣","▣ △ ◉","▣ ◉ △"),2)
        31->choice(bi("The missing reflection","Den saknade spegelbilden"),bi("The silver strip is mirrored around the line. Complete the missing half: ◀ ◆ ● │ ● ◆ ?","Silverremsan speglas runt linjen. Fyll i den saknade halvan: ◀ ◆ ● │ ● ◆ ?"),bi("The mirror reverses direction.","Spegeln vänder riktningen."),bi("The arrow must point away from the centre.","Pilen måste peka bort från mitten."),bi("Choose ▶.","Välj ▶."),listOf("◀","▲","▶","▼"),2,4)
        34->{
            Spec(bi("The soot-covered tablet","Den sotiga tavlan"),bi("The engraving is covered by soot. Clean the entire tablet.","Inskriptionen är täckt av sot. Rengör hela tavlan."),bi("A dirty surface can hide something useful.","En smutsig yta kan dölja något användbart."),bi("Touch or rub the dark patches to uncover the seal.","Tryck eller gnugga de mörka fläckarna för att avslöja sigillet."),bi("Clear every dark patch.","Rengör varje mörk fläck."),List(9){0},3,(0..8).toList(),
                {s->s.mapIndexed{i,v->if(v==0)"░"else listOf("☀","╲","☾","╱","✦","╲","☾","╱","☀")[i]}},{s,_->"${s.sum()} / 9"},{s,k->set(s,k,1)},{it.all{v->v==1}})
        }
        35->{
            Spec(bi("The architect's first letters","Arkitektens första bokstäver"),bi("The architect left four lines. Something about their beginnings seems deliberate.","Arkitekten lämnade fem rader. Något med deras början verkar avsiktligt."),bi("Read down, not across.","Läs nedåt, inte åt sidan."),bi("Take the first letter of each line.","Ta den första bokstaven i varje rad."),bi("The word is OPEN. Choose the open door.","Ordet är ÖPPNA. Välj den öppna dörren."),list(-1),2,list(2),
                {listOf("🔒","◉","🚪","☾")},{_,sv->if(sv)"Över bergen\nPå andra sidan\nPorten väntar\nNyckeln finns\nAlltid nära"else "Over the mountains\nPast the river\nEvery traveller\nNeeds a key"},
                {_,k->list(k)},{it[0]==2})
        }
        37->{
            val edges=setOf(setOf(0,1),setOf(1,2),setOf(0,2),setOf(0,3),setOf(2,3))
            Spec(bi("The five bridges","De fem broarna"),bi("Cross every bridge exactly once. Start at A; a bridge disappears after crossing.","Korsa varje bro exakt en gång. Börja vid A; en bro försvinner efter passagen."),bi("A bridge is an edge, not an island.","En bro är en kant, inte en ö."),bi("You may revisit an island but not a bridge.","Du får besöka en ö igen men inte en bro."),bi("A → B → C → A → D → C.","A → B → C → A → D → C."),list(0),4,list(1,2,0,3,2),
                {(0..3).map{('A'+it).toString()}},{s,_->val crossed=s.zipWithNext().map{(a,b)->setOf(a,b)}.toSet();s.joinToString(" → "){('A'+it).toString()}+"\n"+(edges-crossed).joinToString("   "){e->e.joinToString("—"){('A'+it).toString()}}},
                {s,a->val e=setOf(s.last(),a);if(e in edges&&e !in s.zipWithNext().map{(x,y)->setOf(x,y)})s+a else s},{it.size==6})
        }
        38->{
            val target=setOf(2,4,6)
            Spec(bi("The carved window","Det snidade fönstret"),bi("Open only the shutters that complete the diagonal ray of light. The engraving reads ↗.","Öppna bara luckorna som fullbordar den diagonala ljusstrålen. Inskriptionen visar ↗."),bi("Imagine a beam travelling from bottom left to top right.","Föreställ dig en stråle från nedre vänster till övre höger."),bi("A straight beam passes through the middle.","En rak stråle passerar genom mitten."),bi("Open top-right, centre, bottom-left.","Öppna övre höger, mitten och nedre vänster."),List(9){0},3,target.sorted(),
                {s->s.map{if(it==1)"☀"else "▰"}},{_,_->"↗"},{s,k->set(s,k,1-s[k])},{s->s.indices.filter{s[it]==1}.toSet()==target})
        }
        40->{
            val target=list(2,0,3,1)
            Spec(bi("The key cutter","Nyckelfräsen"),bi("Tap each key tooth to cycle through four heights. Match the profile: ▆ ▁ █ ▃.","Tryck på varje nyckeltand för att växla mellan fyra höjder. Matcha profilen: ▆ ▁ █ ▃."),bi("Each tooth has four possible heights.","Varje tand har fyra möjliga höjder."),bi("The lock shows the required heights from left to right.","Låset visar höjderna från vänster till höger."),bi("Set the four teeth to 3, 1, 4, 2.","Ställ tänderna på 3, 1, 4, 2."),list(0,0,0,0),4,list(0,0,2,2,2,3),
                {s->s.map{listOf("▁","▃","▆","█")[it]}},{_,_->"▆ ▁ █ ▃"},
                {s,a->set(s,a,(s[a]+1)%4)},{it==target})
        }
        41->{
            val initial=list(2,3,12,13)
            fun fold(s:List<Int>,a:Int)=s.map{i->var x=i%4;var y=i/4;when(a){0->if(x>1)x=3-x;1->if(x<2)x=3-x;2->if(y>1)y=3-y;3->if(y<2)y=3-y};y*4+x}.distinct().sorted()
            val target=list(0,1)
            Spec(bi("The folded parchment","Det vikta pergamentet"),bi("Fold the marked parchment to leave the two holes in the top-left corner. Overlapping holes count as one.","Vik det markerade pergamentet så att två hål blir kvar i övre vänstra hörnet. Överlappande hål räknas som ett."),bi("A fold mirrors only one half.","En vikning speglar bara ena halvan."),bi("Fold the right half to the left, then the lower half upward.","Vik högra halvan åt vänster, sedan nedre halvan uppåt."),bi("Press →← then ↓↑.","Tryck →← och sedan ↓↑."),initial,2,list(0,2),
                {listOf("→←","←→","↓↑","↑↓")},{s,_->(0..3).joinToString("\n"){r->(0..3).joinToString("   "){c->if(r*4+c in s)"●"else "·"}}},
                {s,a->fold(s,a)},{it==target})
        }
        42->{
            val trees=setOf(1,11,14);val goal=setOf(0,7,13)
            fun ok(s:List<Int>):Boolean{
                val tents=s.indices.filter{s[it]==1}.toSet()
                if(tents.size!=3||tents.any{it in trees}||tents.any{a->tents.any{b->a!=b&&abs(a/4-b/4)<=1&&abs(a%4-b%4)<=1}})return false
                val rows=(0..3).map{r->tents.count{it/4==r}};val cols=(0..3).map{c->tents.count{it%4==c}}
                return rows==list(1,1,0,1)&&cols==list(1,1,0,1)&&CuriosityRules.permutations(3).any{perm->trees.toList().indices.all{i->tents.toList()[perm[i]] in adj(trees.toList()[i],4)}}
            }
            Spec(bi("The forest camp","Skogslägret"),bi("Place one tent directly above, below, left or right of each tree. Tents cannot touch, even diagonally. Follow the row and column counts.","Placera ett tält direkt ovanför, nedanför, till vänster eller höger om varje träd. Tält får inte vidröra varandra, inte ens diagonalt. Följ rad- och kolumnantalen."),bi("Start with the empty third row and column.","Börja med tredje raden och kolumnen som är tomma."),bi("Each tent belongs to a different tree.","Varje tält hör till ett eget träd."),bi("Place tents at row 1 col 1, row 2 col 4, row 4 col 2.","Placera tält på rad 1 kolumn 1, rad 2 kolumn 4, rad 4 kolumn 2."),List(16){0},4,goal.sorted(),
                {s->s.indices.map{if(it in trees)"🌲"else if(s[it]==1)"⛺"else "·"}},{_,sv->if(sv)"Rader: 1 1 0 1   Kolumner: 1 1 0 1"else "Rows: 1 1 0 1   Columns: 1 1 0 1"},
                {s,a->if(a in trees)s else set(s,a,1-s[a])},::ok)
        }
        44->{
            val filters=list(3,6,5)
            Spec(bi("The stained-glass filter","Det färgade glasfiltret"),bi("White light passes through two coloured glass filters. Only the colours shared by both filters survive. Make green.","Vitt ljus passerar två färgfilter. Bara färgerna som finns i båda filtren passerar. Skapa grönt."),bi("White contains red, green and blue.","Vitt innehåller rött, grönt och blått."),bi("Green is shared by yellow and cyan.","Grönt finns i både gult och cyan."),bi("Use 🟨 then 🟦 (cyan).","Använd 🟨 och sedan 🟦 (cyan)."),emptyList(),3,list(0,1),
                {listOf("🟨 R+G","🟦 G+B","🟪 R+B")},{s,_->"⚪ → "+s.joinToString(" → "){listOf("🟨","🟦","🟪")[it]}+" → "+listOf("⚫","🔴","🟢","🟨","🔵","🟪","🔹","⚪")[s.fold(7){mask,a->mask and filters[a]}]},
                {s,a->if(a in s||s.size==2)list(a)else s+a},{s->s.size==2&&s.fold(7){mask,a->mask and filters[a]}==2})
        }
        46->{
            val initial=list(0,1,2,1,1,2,3,0,3,0,2,1,2,3,1,0)
            fun flood(s:List<Int>,color:Int):List<Int>{
                val cells=mutableSetOf(0);val queue=ArrayDeque<Int>();queue.add(0)
                while(queue.isNotEmpty()){val i=queue.removeFirst();for(j in adj(i,4))if(s[j]==s[0]&&cells.add(j))queue.add(j)}
                return s.mapIndexed{i,v->if(i in cells)color else v}
            }
            val colors=listOf("🟥","🟦","🟩","🟨")
            Spec(bi("The spreading ink","Det spridande bläcket"),bi("Recolour the connected area starting at the top-left tile until the whole tablet is one colour.","Färga om det sammanhängande området från översta vänstra rutan tills hela plattan har samma färg."),bi("Only the connected region changes.","Bara det sammanhängande området ändras."),bi("Pick a colour that touches the current region.","Välj en färg som gränsar till det aktuella området."),bi("From Reset: blue, green, red, yellow, green, blue, red.","Från Återställ: blå, grön, röd, gul, grön, blå, röd."),initial,4,list(1,2,0,3,2,1,0),
                {colors},{s,_->s.chunked(4).joinToString("\n"){row->row.joinToString(" "){colors[it]}}},::flood,{s->s.all{it==s.first()}})
        }
        47->{
            val target=list(2,3,0,1)
            Spec(bi("The broken photograph","Det trasiga fotografiet"),bi("A four-frame photograph was cut apart. Start with the only fragment that has both sky and a left border; restore the strip.","Ett foto med fyra delar har klippts isär. Börja med den enda biten som har både himmel och vänsterkant; återställ remsan."),bi("The photograph tells a small story.","Fotot berättar en liten historia."),bi("Follow the rising sun and the bird from left to right.","Följ den stigande solen och fågeln från vänster till höger."),bi("Choose |☀, ☀▱, ▱🐦, 🐦|.","Välj |☀, ☀▱, ▱🐦, 🐦|."),emptyList(),2,target,
                {s->listOf("▱🐦","🐦|","|☀","☀▱").mapIndexed{i,v->if(i in s)"✓ $v"else v}},{s,_->s.joinToString("   "){listOf("▱🐦","🐦|","|☀","☀▱")[it]}},
                {s,a->if(a in s)s else if(s.size==4)list(a)else s+a},{it==target})
        }
        49->{
            val target=list(4,3)
            fun pour(s:List<Int>,a:Int):List<Int>{
                val x=s[0];val y=s[1]
                return when(a){0->list(5,y);1->list(x,3);2->list(0,y);3->list(x,0);4->{val k=minOf(x,3-y);list(x-k,y+k)};else->{val k=minOf(y,5-x);list(x+k,y-k)}}
            }
            // 5 -> 3; empty 3; transfer remaining 2; fill 5; transfer 1 = 4 in large jug.
            Spec(bi("The unmarked vessels","De omärkta kärlen"),bi("Get exactly 4 L in the 5 L vessel. + fills, − empties, and an arrow pours until the source is empty or the destination is full.","Få exakt 4 L i femliterskärlet. + fyller, − tömmer och en pil häller tills källan är tom eller målet är fullt."),bi("The smaller vessel can measure what the larger cannot.","Det mindre kärlet kan mäta det som det större inte kan."),bi("First leave two litres in the large vessel, then transfer them into the empty small one.","Lämna först två liter i stora kärlet, häll dem sedan i det tomma lilla."),bi("Fill 5, pour 5→3, empty 3, pour 5→3, fill 5, pour 5→3.","Fyll 5, häll 5→3, töm 3, häll 5→3, fyll 5, häll 5→3."),list(0,0),2,list(0,4,3,4,0,4),
                {listOf("5 +","3 +","5 −","3 −","5 → 3","3 → 5")},{s,_->"5L  ${"▰".repeat(s[0])}${"▱".repeat(5-s[0])}\n3L  ${"▰".repeat(s[1])}${"▱".repeat(3-s[1])}"},::pour,{it[0]==target[0]})
        }
        52->{
            val prerequisites=listOf(setOf(2),setOf(0,3),emptySet(),setOf(2),setOf(1))
            val seq=list(2,0,3,1,4)
            Spec(bi("The interlocked bolts","De spärrade bultarna"),bi("Five bolts block one another. Release every bolt without forcing it. An arrow A→B means A must be released before B.","Fem bultar blockerar varandra. Lossa alla utan att tvinga dem. En pil A→B betyder att A måste lossas före B."),bi("Find the bolt with no incoming arrow.","Hitta bulten utan inkommande pil."),bi("C frees A and D; both free B.","C frigör A och D; båda frigör B."),bi("Release C, A, D, B, E.","Lossa C, A, D, B, E."),emptyList(),3,seq,
                {s->(0..4).map{if(it in s)"✓ ${'A'+it}"else "▰ ${'A'+it}"}},{_,_->"C → A → B → E\nC → D → B"},
                {s,a->if(a !in s&&s.containsAll(prerequisites[a]))s+a else s},{it.size==5})
        }
        53->{
            Spec(bi("The stone skyline","Stensilhuetten"),
                bi("Tap a tower to change its height (0–3). Match the tallest tower in each row and column to its clue. The top-left tower is 1; bottom-right is empty.","Tryck på ett torn för att ändra höjden (0–3). Matcha det högsta tornet i varje rad och kolumn med ledtråden. Övre vänster är 1, nedre höger är tom."),
                bi("The bottom-right square has no tower.","Nedre högra rutan har inget torn."),
                bi("The empty bottom-right means top-right must match the right column clue. Then use the bottom row clue.","Den tomma nedre högra rutan gör att övre höger måste matcha högra kolumnens ledtråd. Använd sedan nedre radens ledtråd."),
                bi("Top row: 1, 2. Bottom row: 3, 0.","Övre raden: 1, 2. Nedre raden: 3, 0."),
                List(4){0},2,list(0,1,1,2,2,2),
                {s->s.map{it.toString()}},{_,_->""},
                {s,a->set(s,a,(s[a]+1)%4)},::skylineSolved)
        }
        54->choice(bi("The vanished artifact","Den försvunna artefakten"),bi("A gold coin vanished from the museum. The thief left wet footprints and blue thread. A: dry boots, blue coat. B: wet boots, red coat. C: wet boots, blue coat. D: dry boots, red coat.","Ett guldmynt försvann från museet. Tjuven lämnade våta fotspår och blå tråd. A: torra stövlar, blå rock. B: våta stövlar, röd rock. C: våta stövlar, blå rock. D: torra stövlar, röd rock."),bi("Use both pieces of evidence.","Använd båda bevisen."),bi("A blue coat alone is not enough.","En blå rock räcker inte."),bi("Choose C.","Välj C."),listOf("A  🧵","B  💧","C  💧🧵","D"),2)
        55->{
            val start=list(2,0,3,1,-1)
            Spec(bi("The tangled cords","De trassliga snörena"),bi("Untangle four cords between the left and right hooks. Tap two tiles to swap the right-hand cord ends. Arrange A, B, C, D in the same order as the fixed ends.","Red ut fyra snören mellan vänster och höger krokar. Tryck på två rutor för att byta snörenas högra ändar. Ordna A, B, C, D i samma ordning som de fasta ändarna."),bi("A crossing happens when the order at the two ends disagrees.","En korsning uppstår när ordningen skiljer sig i ändarna."),bi("Match the right-hook order to the left-hook order.","Matcha ordningen på högra krokarna med vänstra."),bi("Swap hooks 1↔2, 2↔4, 3↔4.","Byt krokar 1↔2, 2↔4, 3↔4."),start,4,list(0,1,1,3,2,3),
                {s->(0..3).map{(if(s[4]==it)"★ "else "")+('A'+s[it])}},{s,_->"A  B  C  D\n"+s.take(4).joinToString("  "){('A'+it).toString()}},
                {s,a->if(s[4]<0)set(s,4,a)else set(swap(s,s[4],a),4,-1)},{it.take(4)==list(0,1,2,3)})
        }
        56->{
            val lines=listOf(list(0,1,2),list(3,4,5),list(6,7,8),list(0,3,6),list(1,4,7),list(2,5,8),list(0,4,8),list(2,4,6))
            fun win(s:List<Int>,v:Int)=lines.any{line->line.all{s[it]==v}}
            fun play(s:List<Int>,a:Int):List<Int>{
                if(s[a]!=0||win(s,1)||win(s,2))return s
                val next=set(s,a,1);if(win(next,1))return next
                val empties=next.indices.filter{next[it]==0}
                val response=empties.firstOrNull{win(set(next,it,2),2)}?:empties.firstOrNull{win(set(next,it,1),1)}?:empties.firstOrNull()
                return if(response==null)next else set(next,response,2)
            }
            Spec(bi("The impossible fork","Den omöjliga gaffeln"),bi("Play X against the guardian O. Create two winning threats at once; win three in a row.","Spela X mot väktaren O. Skapa två vinsthot samtidigt; vinn tre i rad."),bi("One threat can be blocked.","Ett hot kan blockeras."),bi("Look for a corner that threatens both a row and a column.","Hitta ett hörn som hotar både en rad och en kolumn."),bi("From Reset: tap bottom-left, then bottom-middle after the guardian blocks the left column.","Från Återställ: tryck nere till vänster, sedan nere i mitten när väktaren blockerar vänstra kolumnen."),list(1,0,2,0,2,0,0,0,1),3,list(6,7),
                {s->s.map{listOf("·","X","O")[it]}},{s,sv->if(win(s,2))if(sv)"Väktaren vann. Återställ."else "The guardian won. Reset."else "X  vs  O"},::play,{win(it,1)})
        }
        57->{
            val walls=setOf(4,7,11)
            fun walk(s:List<Int>,d:Int):List<Int>{
                fun move(i:Int,dir:Int):Int{val next=CuriosityRules.adjacent(i,dir,4)?:return i;return if(next in walls)i else next}
                return list(move(s[0],d),move(s[1],(4-d)%4))
            }
            val initial=list(0,3);val sol=list(2,2,1,2,1)
            val target=sol.fold(initial,::walk)
            Spec(bi("The mirror twins","Spegeltvillingarna"),bi("Guide both travellers to their marked exits. They move together, but the second reverses left and right.","Led båda resenärerna till sina markerade utgångar. De rör sig samtidigt, men den andra vänder vänster och höger."),bi("Walls can separate the twins' movements.","Väggar kan skilja tvillingarnas rörelser."),bi("A blocked traveller stays while the other can move.","En blockerad resenär stannar medan den andra kan röra sig."),bi("From Reset: ↓ ↓ → ↓ →.","Från Återställ: ↓ ↓ → ↓ →."),initial,4,sol,
                { (0..3).map(::dirs)},{s,_->(0..3).joinToString("\n"){r->(0..3).joinToString("   "){c->val i=r*4+c;when{ i==s[0]&&i==s[1]->"✦";i==s[0]->"●";i==s[1]->"◆";i in walls->"■";i==target[0]->"○";i==target[1]->"◇";else->"·"}}}},::walk,{it==target})
        }
        else->ArchiveLater.spec(n)
    }
}
