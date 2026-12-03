package com.kutija.thinkdifferent

object StageHints {
    fun forStage(n:Int,index:Int,swedish:Boolean):List<String>{
        val base=localizedLevel(n,swedish).hints
        val step=MasterRules.steps(n).getOrNull(index)?:return base
        fun bi(en:String,sv:String)=if(swedish)sv else en
        fun three(a:String,b:String,c:String)=listOf(a,b,c).map{translate(it,swedish)}
        return when(step.kind){
            "pipes"->{val p=WorkshopRules.pipes(n);val turns=p.start.indices.map{i->(0..3).first{t->(0 until t).fold(p.start[i]){v,_->WorkshopRules.rotate(v)}==p.solution[i]}};listOf(
                bi("Find the inlet and follow the connected pipes.","Hitta inloppet och följ de anslutna rören."),
                bi("Every tile must connect at both ends, with no leaks at the edges.","Varje ruta måste ansluta i båda ändarna utan läckor vid kanterna."),
                bi("From Reset, rotate each tile this many times, row by row: ","Från Återställ, vrid varje ruta så här många gånger, rad för rad: ")+turns.chunked(p.size).joinToString(" / "){it.joinToString(" ")})}
            "laser"->{val p=WorkshopRules.laser(n);listOf(bi("Trace the beam from the emitter.","Följ strålen från sändaren."),bi("A mirror changes direction by 90 degrees. Work towards the receiver.","En spegel ändrar riktningen 90 grader. Arbeta mot mottagaren."),bi("After Reset, turn the mirrors at row, column: ","Efter Återställ, vrid speglarna på rad, kolumn: ")+p.cells.take(4).joinToString("; "){"(${it/p.size+1}, ${it%p.size+1})"})}
            "rings"->{val p=WorkshopRules.rings(n);listOf(bi("The sums refer to the numbers under the green line.","Summorna gäller siffrorna under den gröna linjen."),bi("Add the first and third equations, subtract the second, then divide by two to find A.","Addera första och tredje ekvationen, subtrahera den andra och dela med två för att hitta A."),p.target.mapIndexed{i,v->"${'A'+i}=$v"}.joinToString(", "))}
            "balance"->{val p=WorkshopRules.balance(n);listOf(bi("Look at the number of weights as well as their total.","Titta på antalet vikter och deras totalsumma."),bi("Start with the largest weights below the target, then test smaller combinations.","Börja med de största vikterna under målet och prova mindre kombinationer."),bi("Use weights: ","Använd vikterna: ")+p.solution.sorted().joinToString(" + "){p.weights[it].toString()})}
            "combine"->{val p=WorkshopRules.recipe(n);listOf(bi("Collect the objects and consider what the obstacle needs.","Samla föremålen och fundera på vad hindret behöver."),bi("Two objects have complementary functions.","Två föremål kompletterar varandra."),bi("Combine ","Kombinera ")+p.parts.joinToString(" + "){translate(it,swedish)}+bi(", then use the combined object.",", använd sedan det kombinerade föremålet."))}
            "key"->listOf(bi("The mechanism is open.","Mekanismen är öppen."),bi("The key belongs in the lock.","Nyckeln hör hemma i låset."),bi("Drag the key from the tray to the door lock.","Dra nyckeln från brickan till dörrens lås."))
            "blow"->listOf(bi("The object is light enough to react without touch.","Föremålet är lätt nog att reagera utan beröring."),bi("A current of air can move it.","En luftström kan flytta det."),bi("Blow gently close to the microphone for about 1.5 seconds.","Blås försiktigt nära mikrofonen i cirka 1,5 sekunder."))
            "gears"->listOf(bi("The gears are linked.","Kugghjulen är kopplade."),bi("The neighbours rotate in the opposite direction. Work backwards from the marks.","Grannhjulen vrids åt motsatt håll. Arbeta bakåt från markeringarna."),bi("Use clockwise and counterclockwise turns, Undo when needed. There is no move limit.","Vrid medurs och moturs och ångra vid behov. Det finns ingen draggräns."))
            "deduce"->{val p=AdvancedLogic.code(n);listOf(bi("Compare clues with zero exact or misplaced digits first.","Jämför först ledtrådar med noll exakta eller felplacerade siffror."),bi("Eliminate every code that contradicts a clue.","Uteslut varje kod som motsäger en ledtråd."),bi("The code is ","Koden är ")+p.secret.joinToString(""))}
            "grid"->{val p=AdvancedLogic.grid(n);listOf(bi("Start with the most complete row or column.","Börja med den mest kompletta raden eller kolumnen."),bi("Each missing number must be absent in both its row and column.","Varje saknad siffra måste saknas både i raden och kolumnen."),p.solution.chunked(p.size).joinToString(" / "){it.joinToString(" ")})}
            "sequence","memorySequence","switch","choice","clock","tool","blue","red","green"->listOf(
                translate(step.prompt,swedish),
                bi("Compare the current clue with the available controls.","Jämför den aktuella ledtråden med de tillgängliga kontrollerna."),
                if(step.kind=="clock"){val p=step.answer.split("|");bi("Set the clock to ","Ställ klockan på ")+p[0]+":"+("%02d".format((p[1].toIntOrNull()?:0)%12*5))}
                else bi("Use: ","Använd: ")+step.answer.split("|").joinToString(" → "){translate(it,swedish)})
            "route"->listOf(bi("Plan before tapping tiles.","Planera innan du trycker på rutorna."),bi("Visit the checkpoints in order and backtrack from dead ends.","Besök kontrollpunkterna i ordning och gå tillbaka från återvändsgränder."),if(n>=41){val p=AdvancedLogic.route(n);bi("From S: ","Från S: ")+p.solution.zipWithNext().joinToString(" "){(a,b)->when(b-a){1->"→";-1->"←";p.size->"↓";else->"↑"}}}else bi("Follow the open tiles from S to E.","Följ de öppna rutorna från S till E."))
            "lights"->listOf(bi("A tap changes several lamps.","Ett tryck ändrar flera lampor."),bi("A lamp and its direct neighbours toggle together.","En lampa och dess direkta grannar växlar tillsammans."),bi("Work backwards from all lamps being off; reset if needed.","Arbeta bakåt från alla släckta lampor, återställ vid behov."))
            "slide"->listOf(bi("Move a tile beside the empty space.","Flytta en ruta bredvid den tomma platsen."),bi("Solve the top row first, then the remaining rows.","Lös översta raden först och sedan de återstående raderna."),bi("Place 1–8 in order, leaving the bottom-right space empty.","Placera 1–8 i ordning och lämna nedre högra rutan tom."))
            "dark","near","tilt","shake","faceup","facedown","rotate","device"->base
            "drag"->listOf(bi("The object may hide something.","Föremålet kan dölja något."),bi("Try moving the object away.","Försök flytta undan föremålet."),bi("Drag the object sideways until the latch is exposed.","Dra föremålet åt sidan tills spärren syns."))
            "hidden","corner"->listOf(bi("Inspect the edges.","Undersök kanterna."),bi("The obvious object is not the answer.","Det uppenbara föremålet är inte svaret."),if(step.kind=="hidden")bi("Tap the small clue in the lower-left corner.","Tryck på den lilla ledtråden nere till vänster.") else bi("Tap the small mark in the lower-right corner.","Tryck på den lilla markeringen nere till höger."))
            else->base
        }
    }
}
