package com.kutija.thinkdifferent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

object ModeRules {
    val kinds=listOf("gears","deduce","grid","pipes","rings","lights","panels","overlay","alchemy","domino","logicgate","statues")
    data class Round(val kind:String,val seed:Int)
    fun round(index:Int):Round{
        require(index>=0)
        val cycle=index/kinds.size
        val order=kinds.shuffled(Random(cycle.toLong()*39561L+1549L))
        return Round(order[index%kinds.size],101+(index%900_000_000))
    }
    fun endlessAvailable(done:Set<Int>,dev:Boolean)=dev||ArchitectStory.complete(done)
    fun challengeAvailable(n:Int,done:Set<Int>,dev:Boolean)=n in 1..100&&(dev||n in done)
}
@Composable internal fun ModesEntry(save:Save,onOpen:()->Unit){
    Surface(color=Color(0xFFFFF1D1),shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
            LText("Game modes",fontWeight=FontWeight.Black,fontSize=19.sp)
            LText("Endless mode & Challenge mode",fontSize=13.sp)
            LText(tr("Challenges completed")+": "+save.challengeDone.size+" / "+save.done.size,fontSize=12.sp)
            Button(onClick=onOpen,modifier=Modifier.fillMaxWidth()){LText("Explore game modes")}
        }
    }
}
@Composable internal fun ModesPage(save:Save,onEndless:()->Unit,onChallenge:(Int)->Unit){
    val available=ModeRules.endlessAvailable(save.done,save.devMode)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Surface(color=Color(0xFFFFF1D1),shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                LText("Endless mode",fontSize=23.sp,fontWeight=FontWeight.Black)
                LText("New generated puzzles, one at a time. No lives, timer or move limit.",fontSize=14.sp)
                LText(tr("Endless puzzles solved")+": "+save.endlessCleared,fontWeight=FontWeight.Bold)
                if(!available)LText("Open all 100 campaign doors to unlock Endless mode.",fontSize=12.sp)
                Button(onClick=onEndless,enabled=available,modifier=Modifier.fillMaxWidth()){LText(if(save.endlessCleared>0)"Continue Endless" else "Start Endless")}
            }
        }
        Surface(color=Color(0xFFFFF1D1),shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                LText("Challenge mode",fontSize=23.sp,fontWeight=FontWeight.Black)
                LText("Replay completed doors without hints or Solve. Your campaign coins and records do not change.",fontSize=14.sp)
                LText(tr("Challenges completed")+": "+save.challengeDone.size,fontWeight=FontWeight.Bold)
                if(save.done.isEmpty()&&!save.devMode)LText("Complete a campaign door first.",fontSize=12.sp)
                (1..100).filter{ModeRules.challengeAvailable(it,save.done,save.devMode)}.chunked(4).forEach{row->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        row.forEach{n->OutlinedButton(onClick={onChallenge(n)},modifier=Modifier.weight(1f),contentPadding=PaddingValues(3.dp)){LText(if(n in save.challengeDone)"✓ $n" else n.toString(),fontSize=13.sp)}}
                        repeat(4-row.size){Spacer(Modifier.weight(1f))}
                    }
                }
            }
        }
        if(save.devMode)LText("Developer mode: bonus rewards are disabled.",fontSize=12.sp)
    }
}
@Composable internal fun EndlessPage(save:Save){
    if(!ModeRules.endlessAvailable(save.done,save.devMode)){LText("Open all 100 campaign doors to unlock Endless mode.");return}
    var round by remember{mutableIntStateOf(save.endlessCleared)}
    var reset by remember{mutableIntStateOf(0)}
    var solved by remember(round){mutableStateOf(false)}
    var error by remember(round){mutableStateOf(false)}
    var recorded by remember(round){mutableStateOf(false)}
    val p=remember(round){ModeRules.round(round)}
    fun persist(){if(save.devMode)recorded=true else {recorded=save.finishEndless(round);error=!recorded}}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)){
        LText(tr("Endless puzzle")+" "+(round.toLong()+1),fontWeight=FontWeight.Black,fontSize=23.sp)
        if(save.devMode)LText("DEV TEST • No progress or coins changed",fontSize=12.sp)
        Surface(color=Color(0xFFFFF2D8),shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){
                if(solved){
                    LText("✦",fontSize=42.sp,color=Color(0xFF247E70))
                    LText("Puzzle solved!",fontSize=23.sp,fontWeight=FontWeight.Black)
                    if(error)LText("Your progress could not be saved. Try again.",fontSize=12.sp)
                    Button(onClick={
                        if(!recorded)persist()
                        if(recorded&&round<Int.MAX_VALUE-1){round=if(save.devMode)round+1 else save.endlessCleared;reset=0}
                    },modifier=Modifier.fillMaxWidth()){LText("Next puzzle  →")}
                }else key(round,reset){
                    fun win(){if(!solved){solved=true;persist()}}
                    when(p.kind){
                        "gears"->MechanicalBoard("gears",p.seed,true,::win)
                        "deduce","grid"->DeductionBoard(p.kind,p.seed,true,::win)
                        "panels","overlay","alchemy","domino","logicgate","statues"->CuriosityBoard(p.kind,p.seed,true,::win)
                        "pipes","rings"->WorkshopBoard(p.kind,p.seed,true,::win)
                        "lights"->LogicBoard("lights",p.seed,true,::win)
                    }
                }
            }
        }
        if(!solved)TextButton(onClick={reset++}){LText("Reset mechanism")}
    }
}
