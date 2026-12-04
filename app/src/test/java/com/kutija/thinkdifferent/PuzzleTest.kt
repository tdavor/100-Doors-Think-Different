package com.kutija.thinkdifferent
import org.junit.Assert.*
import org.junit.Test
class PuzzleTest {
    @Test fun allLevels() {
        val solutions=mapOf(1 to listOf(Action.KEY_DRAG),2 to listOf(Action.MOVE_SIGN,Action.KEY_DRAG),4 to listOf(Action.PULL),5 to listOf(Action.BOTH),6 to listOf(Action.RED),7 to listOf(Action.BRIGHT),9 to listOf(Action.CORNER),10 to listOf(Action.WAIT),11 to listOf(Action.MOVE_SIGN,Action.KEY_DRAG),12 to listOf(Action.SHAKE),13 to listOf(Action.ROTATE,Action.KEY_DRAG),14 to listOf(Action.QUESTION),15 to listOf(Action.KEY_DRAG),18 to listOf(Action.OPEN_DOOR),19 to listOf(Action.LEFT),20 to listOf(Action.SKIP),21 to listOf(Action.DOUBLE),22 to listOf(Action.HOLD),23 to listOf(Action.UP),24 to listOf(Action.DOWN),25 to listOf(Action.THREE),26 to listOf(Action.TILT_LEFT),27 to listOf(Action.TILT_RIGHT),28 to listOf(Action.FACE_UP),29 to listOf(Action.FACE_DOWN),30 to listOf(Action.KEY_DRAG),31 to listOf(Action.ORDER),32 to listOf(Action.PINCH),33 to listOf(Action.SPREAD),34 to listOf(Action.SHAKE_KEY,Action.KEY,Action.DOOR),35 to listOf(Action.ROTATE_DOOR,Action.DOOR),36 to listOf(Action.HOLD_TAP),37 to listOf(Action.CONNECT),38 to listOf(Action.WIPE),39 to listOf(Action.TRIPLE),40 to listOf(Action.STILL),41 to listOf(Action.DEVICE),42 to listOf(Action.DEVICE),43 to listOf(Action.DEVICE),44 to listOf(Action.DEVICE),45 to listOf(Action.DEVICE),46 to listOf(Action.DEVICE),47 to listOf(Action.DEVICE),48 to listOf(Action.DEVICE),49 to listOf(Action.DEVICE),50 to listOf(Action.DEVICE),51 to listOf(Action.DEVICE),52 to listOf(Action.DEVICE),53 to listOf(Action.DEVICE),54 to listOf(Action.DEVICE),55 to listOf(Action.DEVICE),56 to listOf(Action.DEVICE),57 to listOf(Action.DEVICE),58 to listOf(Action.DEVICE),59 to listOf(Action.DEVICE),60 to listOf(Action.DEVICE))
        val codes=mapOf(3 to "2580",8 to "4",16 to "16",17 to "0017")
        for(n in 1..60){if(MasterRules.steps(n).isNotEmpty())continue;val p=Puzzle(n);assertEquals(3,Levels[n].hints.size);assertFalse(p.act(Action.CODE,"wrong"));if(n in codes){assertTrue(p.act(Action.CODE,codes.getValue(n)))}else{val steps=solutions.getValue(n);steps.dropLast(1).forEach{assertFalse(p.act(it))};assertTrue(p.act(steps.last()))};assertTrue(p.solved);assertFalse(p.act(Action.DOOR))}
    }
    @Test fun hiddenKeyRequiresReveal(){
        for(n in listOf(2,13)){
            val p=Puzzle(n);assertFalse(p.keyAvailable);assertFalse(p.act(Action.KEY_DRAG));assertFalse(p.act(Action.KEY));assertFalse(p.act(Action.DOOR))
            assertFalse(p.act(if(n==13)Action.ROTATE else Action.MOVE_SIGN))
            assertTrue(p.keyAvailable);assertFalse(p.act(Action.KEY));assertFalse(p.act(Action.DOOR));assertTrue(p.act(Action.KEY_DRAG))
        }
        for(n in listOf(1,15)){
            val p=Puzzle(n);assertTrue(p.keyAvailable);assertFalse(p.act(Action.KEY));assertFalse(p.act(Action.TINY));assertFalse(p.act(Action.DOOR));assertTrue(p.act(Action.KEY_DRAG))
        }
    }
    @Test fun keyDragGeometry(){
        assertFalse(KeyDragRules.drop(180f,356f,180f,356f,231f,187f,39f,20f))
        assertFalse(KeyDragRules.drop(180f,356f,230f,320f,231f,187f,39f,20f))
        assertTrue(KeyDragRules.drop(180f,356f,231f,187f,231f,187f,39f,20f))
        assertTrue(KeyDragRules.drop(273f,330f,231f,187f,231f,187f,39f,20f))
        assertEquals(81,(1..100).count{MasterRules.steps(it).size==1})
    }
    @Test fun coins(){assertEquals(11,CoinRules.reward(10,true));assertEquals(10,CoinRules.reward(10,false));assertEquals(2,CoinRules.price(0,1));assertEquals(3,CoinRules.price(1,2));assertEquals(5,CoinRules.price(2,3));assertEquals(10,(1..3).sumOf{CoinRules.hintCost(it)});assertEquals(0,CoinRules.price(1,1));assertEquals(0,CoinRules.price(0,3))}
    @Test fun deviceSnapshotAndTiming(){
        val s=DeviceSnapshot(73,true,8,4,2,"Wednesday","Tall",false,false,"Vibrate")
        assertTrue(s.accepts(41,"73"));assertFalse(s.accepts(41,"72"));assertTrue(s.accepts(43,"08"));assertFalse(s.accepts(43,"8"));assertTrue(s.accepts(44,"04"));assertTrue(s.accepts(60,"34"));assertFalse(s.accepts(60,"43"))
        assertTrue(s.accepts(42,"Plugged in"));assertTrue(s.accepts(47,"Vibrate"));assertTrue(s.accepts(55,"02"));assertTrue(s.accepts(56,"Wednesday"));assertTrue(s.accepts(57,"Tall"));assertTrue(s.accepts(58,"Light"));assertTrue(s.accepts(59,"Off"))
        assertFalse(DeviceRules.elapsedWindow(4999));assertTrue(DeviceRules.elapsedWindow(5000));assertTrue(DeviceRules.elapsedWindow(6999));assertFalse(DeviceRules.elapsedWindow(7000));assertTrue(DeviceRules.roundSecond(10));assertFalse(DeviceRules.roundSecond(11));assertTrue(DeviceRules.darkEnough(2f,3f));assertFalse(DeviceRules.darkEnough(Float.NaN,3f));assertTrue(DeviceRules.brightEnough(100f,80f));assertTrue(DeviceRules.quiet(0));assertFalse(DeviceRules.changedVolume(2,2))
        val unknown=s.copy(battery=null,plugged=null,airplane=null,ringer=null);assertTrue(unknown.accepts(41,"Unknown"));assertTrue(unknown.accepts(60,"04"))
    }
    @Test fun mindTricks(){val solutions=mapOf(61 to "BLUE",62 to "circle",63 to "32",64 to "12",65 to "OPEN",66 to "right",67 to "-4",68 to "circle",69 to "drag",70 to "6",71 to "K",72 to "SAME",73 to "O",74 to "hidden",75 to "erase",76 to "3+3=9",77 to "729",78 to "5",79 to "word",80 to "OPEN");for((n,answer) in solutions){if(MasterRules.steps(n).isNotEmpty())continue;val p=Puzzle(n);assertEquals(3,Levels[n].hints.size);assertFalse(p.act(Action.MIND,"wrong-answer"));assertTrue(p.act(Action.MIND,answer));assertFalse(p.act(Action.MIND,answer))}}
    @Test fun developerHints(){assertTrue(CoinRules.canReveal(0,0,1,true));assertEquals(0,CoinRules.price(0,1,true));assertFalse(CoinRules.canReveal(0,0,1,false));assertTrue(CoinRules.canReveal(2,0,1,false));assertFalse(CoinRules.canReveal(1,0,1,false));assertFalse(CoinRules.canReveal(0,1,3,true))}
    @Test fun masterChallenges(){for(n in (1..100).filter{MasterRules.steps(it).isNotEmpty()}){val p=Puzzle(n);val steps=MasterRules.steps(n);assertEquals(1,steps.size);assertFalse(p.act(Action.MASTER,"key"));assertEquals(3,Levels[n].hints.size);assertFalse(p.act(Action.MASTER,"invalid"));assertEquals(0,p.masterStage);steps.forEachIndexed{i,s->assertEquals(i==steps.lastIndex,p.act(Action.MASTER,s.answer));assertEquals(i+1,p.masterStage)};assertTrue(p.solved);assertFalse(p.act(Action.MASTER,steps.last().answer))};assertFalse(MasterRules.green(2199));assertTrue(MasterRules.green(2200));assertFalse(MasterRules.green(3200))}
    @Test fun developerDoorAccess(){val done=setOf(1,2);assertTrue(DoorAccess.allowed(3,100,done,false));assertFalse(DoorAccess.allowed(100,100,done,false));assertTrue(DoorAccess.allowed(100,100,done,true));assertTrue(DoorAccess.allowed(81,100,emptySet(),true));assertFalse(DoorAccess.allowed(101,100,done,true));assertFalse(DoorAccess.allowed(0,100,done,true));assertFalse(DoorAccess.allowed(81,100,emptySet(),false))}
    @Test fun progressiveHintEconomy(){var balance=CoinRules.START;for(tier in 1..3){assertTrue(CoinRules.canReveal(balance,tier-1,tier,false));balance-=CoinRules.price(tier-1,tier)};assertEquals(0,balance);assertFalse(CoinRules.canReveal(2,1,2,false));assertFalse(CoinRules.canReveal(4,2,3,false));assertTrue(CoinRules.canReveal(3,1,2,false));assertTrue(CoinRules.canReveal(5,2,3,false));for(tier in 1..3){assertTrue(CoinRules.canReveal(0,tier-1,tier,true));assertEquals(0,CoinRules.price(tier-1,tier,true))};assertFalse(CoinRules.canReveal(100,3,4,false));assertFalse(CoinRules.canReveal(100,0,2,false))}
    @Test fun redesignedCoverage(){
        assertEquals(100,Levels.all.size);assertEquals(81,(1..100).count{MasterRules.steps(it).isNotEmpty()})
        for(n in 1..100){assertEquals(3,Levels[n].hints.size);for(s in MasterRules.steps(n)){assertFalse(s.kind in setOf("text","memoryText"));if(s.kind in setOf("sequence","memorySequence","switch"))assertTrue(s.answer.split("|").all{it in s.options});if(s.kind=="switch")assertEquals(s.answer.split("|").sorted(),s.answer.split("|"))}}
        val snap=DeviceSnapshot(73,true,8,4,2,"Wednesday","Tall",false,false,"Vibrate");assertEquals("50–74%",snap.challengeAnswer(41));assertEquals("06–11",snap.challengeAnswer(43));assertEquals("00–14",snap.challengeAnswer(44));assertEquals("1–10",snap.challengeAnswer(55))
    }
    @Test fun solvePricing(){
        assertEquals(listOf(15,13,10,5),(0..3).map{CoinRules.solveCost(it)})
        assertFalse(CoinRules.canSolve(14,0));assertTrue(CoinRules.canSolve(15,0))
        assertFalse(CoinRules.canSolve(4,3));assertTrue(CoinRules.canSolve(5,3))
        assertEquals(0,CoinRules.solveCost(0,true));assertEquals(0,CoinRules.solveCost(0,false,true))
        assertTrue(CoinRules.canSolve(0,0,true));assertTrue(CoinRules.canSolve(0,0,false,true))
        val p=Puzzle(81);p.skip();assertTrue(p.solved);assertFalse(p.act(Action.MASTER,"B|C|D"))
    }
    @Test fun closeBreathGate(){
        val quiet=WindFrame(100.0,.2,.3,.1,.6,3.0,45.0)
        val wind=WindFrame(3800.0,.85,.05,.22,.52,3.5,3500.0)
        val speech=WindFrame(5000.0,.75,.05,.82,.4,4.0,4300.0)
        val music=WindFrame(7000.0,.7,.07,.92,.6,3.0,5800.0)
        val clap=WindFrame(9000.0,.8,.08,.2,.01,8.0,8000.0)
        val distant=WindFrame(900.0,.8,.03,.15,.6,3.5,800.0)
        val hiss=WindFrame(5000.0,.12,.65,.1,.6,3.5,1700.0)
        val gate=CloseBreathRules.Gate()
        repeat(8){assertFalse(gate.accept(quiet))}
        for(f in listOf(speech,music,clap,distant,hiss)){assertFalse(gate.accept(f));assertEquals(0,gate.streak)}
        repeat(14){assertTrue(gate.accept(wind))}
        assertFalse(gate.complete)
        assertFalse(gate.accept(quiet));assertEquals(0,gate.streak)
        repeat(15){assertTrue(gate.accept(wind))};assertTrue(gate.complete)
        val tone=ShortArray(1600){i->(9000*kotlin.math.sin(2*kotlin.math.PI*160*i/16000)).toInt().toShort()}
        assertFalse(CloseBreathRules.qualifies(CloseBreathRules.measure(tone),100.0,45.0))
        val random=kotlin.random.Random(17);var v=0.0
        val syntheticWind=ShortArray(1600){v=.96*v+random.nextDouble(-2800.0,2800.0);v.coerceIn(-30000.0,30000.0).toInt().toShort()}
        val features=CloseBreathRules.measure(syntheticWind)
        assertTrue(features.low>.66);assertTrue(features.periodicity<.48)
        assertFalse(CloseBreathRules.qualifies(CloseBreathRules.measure(ShortArray(1600)),100.0,45.0))
    }
    @Test fun localizationCoverage(){
        for(n in 1..100){
            val en=localizedLevel(n,false);val sv=localizedLevel(n,true)
            assertEquals(3,sv.hints.size);assertFalse(sv.clue.isBlank())
            assertEquals(3,en.hints.size);assertNotEquals("Door $n: untranslated clue",en.clue,sv.clue)
            for(step in MasterRules.steps(n)){
                for(value in listOf(step.prompt,step.display)+step.options){
                    assertEquals(value,translate(value,false))
                    for(line in value.split('\n')){
                        val invariant=!line.contains(Regex("[A-Za-z]{2}"))||
                            line in setOf("KNIFE","DBU → CAT","EPPS → ?","Atlas","Magnet")||
                            line.matches(Regex("[0-9]+ min"))
                        if(!invariant)assertNotEquals("Door $n: $line",line,translate(line,true))
                    }
                }
            }
        }
        assertEquals("A och C har samma läge.\nB är av.\nExakt två är på.",translate("A and C match.\nB is OFF.\nExactly two ON.",true))
        assertEquals("Ansluten",translate("Plugged in",true))
        assertEquals("Frånkopplad",translate("Unplugged",true))
        assertEquals("150 lx / mål 200 lx",translate("150 lx  /  target 200 lx",true))
        val s=DeviceSnapshot(73,true,8,4,2,"Wednesday","Tall",false,false,"Vibrate")
        assertEquals("Plugged in",s.challengeAnswer(42))
    }
    @Test fun adventureRules(){
        val d=java.time.LocalDate.of(2026,12,3)
        val days=(1L..6L).map{d.minusDays(it).toString()}.toSet()
        assertEquals(7,AdventureRules.dailyReward(days,d))
        assertEquals(0,AdventureRules.dailyReward(days+d.toString(),d))
        assertEquals(5,AdventureRules.reward(20,true));assertEquals(0,AdventureRules.reward(20,false))
        assertEquals(4,AdventureRules.world(100));assertEquals(5,AdventureRules.dailyPattern(d).size)
        assertTrue(AdventureRules.wheel(d) in 1..5);assertFalse(AdventureRules.secretUnlocked(1,emptySet()))
        for(n in AdventureRules.bosses)assertEquals(1,MasterRules.steps(n).size)
    }
    @Test fun advancedPuzzlesAreSolvableAndProgressive(){
        for(n in listOf(20,40,41,60,61,80,81,100)){
            val g=AdvancedLogic.gears(n)
            assertEquals(g.shortest,AdvancedLogic.gearDistance(g.start,g.target))
            assertTrue(g.shortest>=4)
            assertNotEquals(g.start,g.target)
            for(i in g.start.indices)assertEquals(g.start,AdvancedLogic.rotate(AdvancedLogic.rotate(g.start,i,1),i,-1))
        }
        assertTrue(AdvancedLogic.gears(100).shortest>AdvancedLogic.gears(40).shortest)
        for(n in 41..100){
            val steps=MasterRules.steps(n)
            assertEquals("Door $n must have one puzzle",1,steps.size)
            if(steps.any{it.kind=="deduce"}){
                val p=AdvancedLogic.code(n);assertEquals(listOf(p.secret),AdvancedLogic.codeSolutions(p));assertTrue(p.clues.none{it.digits==p.secret})
            }
            if(steps.any{it.kind=="grid"}){
                val p=AdvancedLogic.grid(n);assertEquals(listOf(p.solution),AdvancedLogic.gridSolutions(p));assertTrue(AdvancedLogic.validGrid(p,p.solution));assertFalse(AdvancedLogic.validGrid(p,p.given))
            }
        }
    }
    @Test fun advancedBoardDifficulty(){
        for(n in listOf(46,70,83,93,96)){
            val p=AdvancedLogic.lamps(n);assertEquals(p.minimum,AdvancedLogic.lampDistance(p));assertTrue(p.minimum>=5)
            if(n>=81)assertEquals(4,p.size)
        }
        for(n in listOf(57,63,89,99,100)){
            val expected=when{n<61->14;n<81->18;n<96->22;else->24}
            assertEquals(expected,AdvancedLogic.slideDistance(AdvancedLogic.sliding(n)))
        }
        for(n in 41..100){
            if(MasterRules.steps(n).any{it.kind=="route"}){
                val p=AdvancedLogic.route(n);assertTrue(AdvancedLogic.validRoute(p,p.solution))
                assertFalse(AdvancedLogic.validRoute(p,p.solution.dropLast(1)))
                assertTrue(p.open.size>p.solution.size)
            }
        }
    }
    @Test fun workshopMechanisms(){
        for(n in 41..100){
            val pipes=WorkshopRules.pipes(n)
            assertFalse(WorkshopRules.pipesSolved(pipes,pipes.start));assertTrue(WorkshopRules.pipesSolved(pipes,pipes.solution))
            val laser=WorkshopRules.laser(n);assertFalse(WorkshopRules.ray(laser,laser.start).won);assertTrue(WorkshopRules.ray(laser,laser.solution).won)
            val rings=WorkshopRules.rings(n);assertFalse(WorkshopRules.ringsSolved(rings,rings.start));assertTrue(WorkshopRules.ringsSolved(rings,rings.target))
            val balance=WorkshopRules.balance(n);assertTrue(WorkshopRules.balanceSolved(balance,balance.solution));assertFalse(WorkshopRules.balanceSolved(balance,emptySet()))
            val recipe=WorkshopRules.recipe(n);assertEquals(recipe.result,WorkshopRules.combine(recipe,recipe.parts));assertNull(WorkshopRules.combine(recipe,emptySet()))
            for((index,step) in MasterRules.steps(n).withIndex()){
                if(step.kind in setOf("pipes","laser","rings","balance","combine")){
                    assertEquals(3,StageHints.forStage(n,index,false).size);assertEquals(3,StageHints.forStage(n,index,true).size)
                }
            }
        }
    }
    @Test fun spatialMechanisms(){
        for(n in listOf(46,71,93)){
            val p=SpatialRules.blocks(n);assertTrue(SpatialRules.valid(p,p.start));assertFalse(SpatialRules.won(p.start))
            val moves=SpatialRules.solution(p);assertTrue(moves.size>=8)
            var state=p.start;for(move in moves){val next=SpatialRules.move(p,state,move.block,move.amount);assertNotEquals(state,next);assertTrue(SpatialRules.valid(p,next));state=next}
            assertTrue(SpatialRules.won(state))
        }
        for(n in 41..100){
            val pieces=SpatialRules.target(n);assertEquals(7,pieces.size);assertEquals(16.0,pieces.sumOf{SpatialRules.area(it)},.0001)
            val occupied=mutableSetOf<Int>()
            for(i in pieces.indices){val slot=SpatialRules.placement(n,i,0,pieces[i].center,occupied);assertEquals(i,slot);occupied.add(slot!!)}
            assertNull(SpatialRules.placement(n,0,0,pieces[0].center,occupied))
            assertNull(SpatialRules.placement(n,0,0,SpatialRules.Point(-3f,-3f),emptySet()))
        }
        assertTrue(SpatialRules.dualReady(.25f,.5f,.75f,.5f));assertFalse(SpatialRules.dualReady(.25f,.5f,.3f,.5f))
        assertTrue(SpatialRules.expanded(100f,165f));assertFalse(SpatialRules.expanded(100f,160f))
        for(n in 41..100)for((i,s) in MasterRules.steps(n).withIndex())if(s.kind in setOf("blocks","tangram","frost","dual","expand")){
            assertEquals(3,StageHints.forStage(n,i,false).size);assertEquals(3,StageHints.forStage(n,i,true).size)
        }
    }
    @Test fun architectStoryMilestones(){
        assertEquals((10..100 step 10).toList(),ArchitectStory.letters.map{it.door})
        for(count in 0..100){
            val done=(1..count).toSet()
            assertEquals(count/10,ArchitectStory.unlocked(done).size)
            assertEquals(count==100,ArchitectStory.complete(done))
            assertEquals(count==100,ArchitectStory.finalMessage(done,false)!=null)
            if(count>0)assertEquals(if(count%10==0)1 else 0,ArchitectStory.newlyUnlocked((1 until count).toSet(),done).size)
        }
        assertTrue(ArchitectStory.unlocked(setOf(10,20,100)).isEmpty())
        assertFalse(ArchitectStory.complete((1..100).toSet()-5))
        assertEquals("The real key was never hidden; you learned to see.",ArchitectStory.finalMessage((1..100).toSet(),false))
        assertEquals("Den verkliga nyckeln var aldrig gömd; du lärde dig se.",ArchitectStory.finalMessage((1..100).toSet(),true))
        for(l in ArchitectStory.letters){assertNotEquals(l.title(false),l.title(true));assertNotEquals(l.body(false),l.body(true));assertTrue(l.word(false).isNotBlank()&&l.word(true).isNotBlank())}
    }
    @Test fun singlePuzzleCampaign(){
        val demanding=setOf("gears","deduce","grid","lights","slide","route","jug","pipes","laser","rings","blocks")+CuriosityRules.kinds
        for(n in 1..100){
            assertTrue(MasterRules.steps(n).size<=1)
            assertEquals((n-1)/20+1,MasterRules.difficulty(n))
            if(n>=81)assertTrue("Final chapter door $n",n in ArchiveRules.levels||MasterRules.steps(n).single().kind in demanding)
        }
    }
    @Test fun gameModes(){
        assertFalse(ModeRules.endlessAvailable((1..99).toSet(),false))
        assertTrue(ModeRules.endlessAvailable((1..100).toSet(),false))
        assertTrue(ModeRules.endlessAvailable(emptySet(),true))
        assertTrue(ModeRules.challengeAvailable(5,setOf(5),false))
        assertFalse(ModeRules.challengeAvailable(6,setOf(5),false))
        for(cycle in 0..3)assertEquals(ModeRules.kinds.toSet(),(0 until ModeRules.kinds.size).map{ModeRules.round(cycle*ModeRules.kinds.size+it).kind}.toSet())
        for(n in 0..50){assertEquals(ModeRules.round(n),ModeRules.round(n));assertTrue(ModeRules.round(n).seed>=101)}
    }
    @Test fun curiosityPuzzlesAndCampaignVariety(){
        val stages=(1..100).flatMap{MasterRules.steps(it)}
        assertTrue(stages.none{it.kind in setOf("clock","balance")})
        assertFalse("balance" in ModeRules.kinds)
        for(kind in listOf("tangram","grid","rings","route"))assertTrue(stages.count{it.kind==kind}<=2)
        assertTrue(stages.count{it.kind in CuriosityRules.kinds}>=9)
        for(n in listOf(53,65,93,123)){
            val p=CuriosityRules.panels(n)
            assertFalse(CuriosityRules.panelSolved(p,p.start));assertTrue(CuriosityRules.panelSolved(p,p.tiles.indices.toList()))
        }
        for(n in listOf(41,73,90,115)){
            val p=CuriosityRules.overlay(n)
            assertNotEquals(p.target,CuriosityRules.overlap(p,CuriosityRules.Transform(0,0,0)))
            assertEquals(p.target,CuriosityRules.overlap(p,p.answer))
            assertEquals(1,(0..3).flatMap{r->(-2..2).flatMap{x->(-2..2).map{y->CuriosityRules.Transform(r,x,y)}}}.count{CuriosityRules.overlap(p,it)==p.target})
        }
        for(n in listOf(55,68,79,91,117)){
            val p=CuriosityRules.alchemy(n);var row=p.start
            assertEquals(1,CuriosityRules.reductions(row,p.target).size)
            for(i in p.solution)row=CuriosityRules.merge(row,i)!!
            assertEquals(listOf(p.target),row)
        }
        for(n in listOf(51,72,92,118)){
            val p=CuriosityRules.domino(n);assertTrue(CuriosityRules.dominoSolved(p,p.order,p.flips))
            assertFalse(CuriosityRules.dominoSolved(p,emptyList(),emptyList()))
        }
        for(n in listOf(60,76,96,121)){
            val p=CuriosityRules.gates(n);assertEquals(listOf(p.secret),(0 until (1 shl p.count)).filter{CuriosityRules.gateSolved(p,it)})
        }
        for(n in listOf(54,67,95,122)){
            val p=CuriosityRules.statues(n);assertFalse(CuriosityRules.statuesSolved(p,p.start))
            assertEquals(listOf(p.order),CuriosityRules.permutations(p.order.size).filter{CuriosityRules.statuesSolved(p,it)})
        }
        for(n in listOf(51,61,94)){
            val p=CuriosityRules.crates(n);var state=p.start
            assertFalse(CuriosityRules.cratesSolved(p,state));for(d in p.solution)state=CuriosityRules.push(p,state,d)
            assertTrue(CuriosityRules.cratesSolved(p,state))
        }
        for(n in listOf(70,82)){
            val p=CuriosityRules.gravity(n);var state=p.start
            assertNotEquals(p.target,state);for(d in p.solution)state=CuriosityRules.tilt(p,state,d)
            assertEquals(p.target,state)
        }
        for(n in 1..100)if(MasterRules.steps(n).firstOrNull()?.kind in CuriosityRules.kinds){
            assertEquals(3,StageHints.forStage(n,0,false).size);assertEquals(3,StageHints.forStage(n,0,true).size)
        }
    }
    @Test fun level51Rotation(){
        val p=CuriosityRules.domino(51)
        val start=List(p.tiles.size){false}
        for(i in p.tiles.indices){
            val flipped=CuriosityRules.flipTablet(start,i)
            assertTrue(flipped[i])
            assertEquals(p.tiles[i].a,CuriosityRules.oriented(p,i,flipped[i]).b)
            assertEquals(p.tiles[i].b,CuriosityRules.oriented(p,i,flipped[i]).a)
            assertEquals(start,CuriosityRules.flipTablet(flipped,i))
        }
        assertTrue(CuriosityRules.dominoSolved(p,p.order,p.flips))
    }
    @Test fun authoredCampaignSolutionsAndNoRepeatedMasterMechanics(){
        assertEquals(45,ArchiveRules.levels.size)
        val kinds=(1..100).mapNotNull{MasterRules.steps(it).singleOrNull()?.kind}
        assertEquals("Every master mechanism appears once",kinds.size,kinds.toSet().size)
        for(n in ArchiveRules.levels.sorted()){
            val p=ArchiveRules.spec(n)
            assertFalse("Door $n begins solved",p.won(p.initial))
            assertEquals(3,p.hints(false).size);assertEquals(3,p.hints(true).size)
            assertNotEquals(p.title.en,p.title.sv)
            var state=p.initial
            for(a in p.solution){
                assertTrue("Door $n action $a is visible",a in p.tiles(state).indices)
                state=p.move(state,a)
            }
            assertTrue("Door $n authored solution: $state",p.won(state))
        }
    }
    @Test fun level53SkylineCluesMatchUniqueSolution(){
        val all=(0..3).flatMap{a->(0..3).flatMap{b->(0..3).flatMap{c->(0..3).map{d->listOf(a,b,c,d)}}}}
        assertEquals(listOf(listOf(1,2,3,0)),all.filter{ArchiveRules.skylineSolved(it)})
        assertFalse(ArchiveRules.skylineSolved(listOf(1,3,2,0)))
        val p=ArchiveRules.spec(53)
        assertEquals(listOf(2,3),ArchiveRules.skylineRows)
        assertEquals(listOf(3,2),ArchiveRules.skylineColumns)
        assertEquals("Top row: 1, 2. Bottom row: 3, 0.",p.hints(false).last())
        assertEquals("Övre raden: 1, 2. Nedre raden: 3, 0.",p.hints(true).last())
        assertTrue(p.won(p.solution.fold(p.initial,p.move)))
    }
    @Test fun completeFinalHintsFollowActualRules(){
        val g=AdvancedLogic.gears(88);val gm=AdvancedLogic.gearSolution(g)
        assertEquals(g.shortest,gm.size)
        assertEquals(g.target,gm.fold(g.start){s,(i,d)->AdvancedLogic.rotate(s,i,d)})
        val l=AdvancedLogic.lamps(83);val lm=AdvancedLogic.lampSolution(l)
        assertEquals(l.minimum,lm.size);assertEquals(0,lm.fold(l.start){mask,i->AdvancedLogic.flipLamp(mask,i,l.size)})
        val start=AdvancedLogic.sliding(100);val moves=AdvancedLogic.slideSolution(start)!!
        assertEquals(24,moves.size);assertEquals(EscapeLogic.solvedTiles,moves.fold(start){s,v->val next=EscapeLogic.slide(s,s.indexOf(v));assertNotEquals(s,next);next})
        for(n in 1..100)for(sv in listOf(false,true)){
            val hints=StageHints.forStage(n,0,sv)
            assertEquals("Door $n",3,hints.size);assertTrue(hints.all{it.isNotBlank()})
            assertEquals("Door $n",3,hints.distinct().size)
        }
    }
    @Test fun reusableBreathWorkspacePreservesDetection(){
        val work=CloseBreathRules.Workspace()
        val full=CloseBreathRules.Gate();val fast=CloseBreathRules.Gate()
        val random=kotlin.random.Random(918)
        repeat(24){frame->
            val samples=ShortArray(CloseBreathRules.FRAME){random.nextInt(if(frame<9)-500 else -6000,if(frame<9)501 else 6001).toShort()}
            val exact=CloseBreathRules.measure(samples)
            assertEquals(exact,CloseBreathRules.measure(samples,work))
            val optimized=CloseBreathRules.measure(samples,work,skipQuietPeriodicity=true)
            assertEquals(exact.rms,optimized.rms,0.0)
            assertEquals(exact.lowRms,optimized.lowRms,0.0)
            assertEquals(full.accept(exact),fast.accept(optimized))
            assertEquals(full.progress,fast.progress,0f)
        }
    }
    @Test fun boardRules(){
        for(n in 1..100){var mask=EscapeLogic.lampStart(n);assertNotEquals(0,mask);val a=n%9;for(i in listOf(a,(a+4)%9,(a+7)%9))mask=EscapeLogic.flip(mask,i);assertEquals(0,mask);val path=EscapeLogic.route(n);assertEquals(0,path.first());assertEquals(15,path.last());assertTrue(path.zipWithNext().all{(x,y)->EscapeLogic.adjacent(x,y)})}
        val start=EscapeLogic.slidingStart(90);assertNotEquals(EscapeLogic.solvedTiles,start);val nonAdjacent=(0..8).first{it!=start.indexOf(0)&&kotlin.math.abs(it/3-start.indexOf(0)/3)+kotlin.math.abs(it%3-start.indexOf(0)%3)>1};assertEquals(start,EscapeLogic.slide(start,nonAdjacent))
        var j=0 to 0;for(a in listOf(0,4,3,4,0,4))j=EscapeLogic.jug(j.first,j.second,a);assertEquals(4,j.first)
        var river=0;assertNull(EscapeLogic.ferry(river,1));assertNull(EscapeLogic.ferry(river,3));for(i in listOf(2,0,1,2,3,0,2))river=EscapeLogic.ferry(river,i)!!;assertEquals(15,river)
    }
}
