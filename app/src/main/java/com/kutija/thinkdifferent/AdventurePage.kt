package com.kutija.thinkdifferent

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.*

private val treasureGold=Color(0xFFFFCF64)
private val adventureInk=Color(0xFF70441F)
private val symbols=listOf("●","▲","■","◆")
private fun bi(en:String,sv:String)=if(GameLanguage.swedish)sv else en

@Composable private fun AdventureCard(title:String,content:@Composable ColumnScope.()->Unit){
    Surface(shape=RoundedCornerShape(18.dp),color=Color(0xFFFFF8E8),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            LText(title,fontSize=20.sp,fontWeight=FontWeight.Black,color=adventureInk)
            content()
        }
    }
}

@Composable internal fun AdventurePage(save:Save,onStory:()->Unit,onModes:()->Unit){
    var date by remember{mutableStateOf(LocalDate.now())}
    val foreground=rememberGameForeground()
    LaunchedEffect(foreground){if(foreground)while(true){date=LocalDate.now();delay(60_000L)}}
    var tab by remember{mutableIntStateOf(0)}
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(6.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){LText("Adventure",fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));CoinPill(save.coins,{})}
        if(save.devMode)LText(bi("Developer mode: bonus rewards are disabled.","Utvecklarläge: bonusbelöningar är avstängda."),fontSize=12.sp)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
            listOf(bi("Daily","Dagligt"),bi("Secrets","Hemligt"),bi("Collection","Samling")).forEachIndexed{i,title->FilterChip(selected=tab==i,onClick={tab=i},label={LText(title,fontSize=12.sp,maxLines=1)},modifier=Modifier.weight(1f))}
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
            when(tab){
                0->{ModesEntry(save,onModes);StoryEntry(save,onStory);DailyChallenge(save,date);DailyWheel(save,date);CalendarCard(save,date)}
                1->{SecretRooms(save);AdventureCard(bi("Hidden treasures","Gömda skatter")){LText(bi("Search the scenery. Move suspicious stones to reveal coins.","Sök i miljön. Flytta misstänkta stenar för att hitta mynt."));LText("${save.found.size} / ${AdventureRules.hiddenDoors.size}",fontWeight=FontWeight.Bold);LinearProgressIndicator(progress={save.found.size.toFloat()/AdventureRules.hiddenDoors.size},modifier=Modifier.fillMaxWidth())}}
                2->{ModesEntry(save,onModes);StoryEntry(save,onStory);DoorCollection(save)}
            }
        }
    }
}
@Composable private fun DailyChallenge(save:Save,date:LocalDate){
    val pattern=remember(date){AdventureRules.dailyPattern(date)}
    var phase by remember(date){mutableIntStateOf(0)}
    var entered by remember(date){mutableStateOf(emptyList<Int>())}
    var notice by remember(date){mutableStateOf("")}
    var round by remember(date){mutableIntStateOf(0)}
    val claimed=date.toString() in save.daily
    LaunchedEffect(date,round,phase){if(phase==1){delay(3200);phase=2}}
    AdventureCard(bi("Daily door","Dagens dörr")){
        LText(date.toString(),color=adventureInk)
        LText(bi("Remember today's five symbols, then enter them in order. A correct answer earns 2 coins; every seventh consecutive day earns 5 extra.","Kom ihåg dagens fem symboler och ange dem i rätt ordning. Rätt svar ger 2 mynt; var sjunde dag i följd ger 5 extra."))
        LText(bi("Current streak: ","Aktuell svit: ")+AdventureRules.streak(save.daily,if(claimed)date else date.minusDays(1)),fontWeight=FontWeight.Bold)
        if(claimed)LText(bi("Today's reward collected ✓","Dagens belöning hämtad ✓"),fontWeight=FontWeight.Bold,color=Color(0xFF257653))
        else when(phase){
            0->Button(onClick={entered=emptyList();notice="";phase=1;round++},enabled=!save.devMode,modifier=Modifier.fillMaxWidth()){LText(bi("Start daily door","Starta dagens dörr"))}
            1->LText(pattern.joinToString("  "){symbols[it]},fontSize=29.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
            2->{
                LText(entered.joinToString("  "){symbols[it]}.ifBlank{"•  •  •  •  •"},fontSize=22.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){symbols.forEachIndexed{i,s->
                    FilledTonalButton(onClick={
                        entered=entered+i
                        if(entered.size==pattern.size){
                            if(entered==pattern){val amount=save.claimDaily(date);notice=if(amount>0)bi("+$amount coins","+$amount mynt") else bi("Reward unavailable","Belöningen är inte tillgänglig");phase=3}
                            else{notice=bi("Wrong order. Try again.","Fel ordning. Försök igen.");phase=0;entered=emptyList()}
                        }
                    },modifier=Modifier.weight(1f),contentPadding=PaddingValues(3.dp)){LText(s,fontSize=23.sp)}
                }}
                TextButton(onClick={phase=0;entered=emptyList()}){LText(bi("Restart","Börja om"))}
            }
        }
        if(notice.isNotEmpty())LText(notice,fontWeight=FontWeight.Bold)
    }
}
@Composable private fun CalendarCard(save:Save,date:LocalDate){
    val start=date.withDayOfMonth(1)
    val days=(1..date.lengthOfMonth()).toList()
    val blanks=start.dayOfWeek.value-1
    AdventureCard(bi("Challenge calendar","Utmaningskalender")){
        LText(bi("Completed days are marked green.","Klarade dagar markeras gröna."),fontSize=12.sp)
        Row(Modifier.fillMaxWidth()){(if(GameLanguage.swedish)listOf("M","T","O","T","F","L","S") else listOf("M","T","W","T","F","S","S")).forEach{LText(it,modifier=Modifier.weight(1f),textAlign=TextAlign.Center,fontWeight=FontWeight.Bold,fontSize=12.sp)}}
        (List(blanks){0}+days).chunked(7).forEach{week->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){(week+List(7-week.size){0}).forEach{day->
                val done=day>0&&date.withDayOfMonth(day).toString() in save.daily
                Box(Modifier.weight(1f).height(32.dp).background(if(done)Color(0xFFB6E2B8) else if(day==date.dayOfMonth)treasureGold else Color.Transparent,RoundedCornerShape(8.dp)),contentAlignment=Alignment.Center){if(day>0)LText(day.toString(),fontSize=12.sp)}
            }}
        }
    }
}
@Composable private fun DailyWheel(save:Save,date:LocalDate){
    val prizes=listOf(1,2,1,3,1,2,5,1)
    var spinning by remember(date){mutableStateOf(false)}
    var rotation by remember(date){mutableFloatStateOf(0f)}
    var amount by remember(date){mutableIntStateOf(0)}
    val claimed=date.toString() in save.wheelDays
    LaunchedEffect(spinning){
        if(spinning){
            val index=prizes.indexOf(amount)
            val target=1080f+(360f-index*45f-22.5f)
            val start=withFrameNanos{it}
            var elapsed=0L
            while(elapsed<1200){elapsed=withFrameNanos{((it-start)/1_000_000L).coerceAtMost(1200L)};val q=elapsed/1200f;rotation=target*(1f-(1f-q).pow(3))}
            spinning=false
        }
    }
    AdventureCard(bi("Free daily wheel","Gratis dagligt hjul")){
        LText(bi("One free spin each day. No purchase or coins required.","Ett gratis snurr varje dag. Inga köp eller mynt krävs."),fontSize=12.sp)
        Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){
            Canvas(Modifier.size(155.dp)){
                val c=Offset(size.width/2,size.height/2)
                for(i in 0..7){drawArc(if(i%2==0)Color(0xFFF9C358) else Color(0xFFC68744),-90f+rotation+i*45f,45f,true)
                    val angle=(-90+rotation+i*45+22.5)*PI/180
                    val p=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.WHITE;textAlign=android.graphics.Paint.Align.CENTER;textSize=14.sp.toPx();typeface=android.graphics.Typeface.DEFAULT_BOLD}
                    drawContext.canvas.nativeCanvas.drawText(prizes[i].toString(),c.x+cos(angle).toFloat()*size.width*.31f,c.y+sin(angle).toFloat()*size.width*.31f+p.textSize*.3f,p)
                }
                drawCircle(Color(0xFF805329),size.width*.10f,c)
                val path=androidx.compose.ui.graphics.Path().apply{moveTo(c.x-10.dp.toPx(),0f);lineTo(c.x+10.dp.toPx(),0f);lineTo(c.x,18.dp.toPx());close()};drawPath(path,Color(0xFF6D3820))
            }
        }
        Button(onClick={amount=save.spin(date);if(amount>0)spinning=true},enabled=!claimed&&!spinning&&!save.devMode,modifier=Modifier.fillMaxWidth()){LText(if(claimed)bi("Today's spin collected","Dagens snurr hämtat") else bi("Spin for free","Snurra gratis"))}
        if(amount>0&&!spinning)LText(bi("You received $amount coins!","Du fick $amount mynt!"),fontWeight=FontWeight.Bold)
    }
}
@Composable private fun SecretRooms(save:Save){
    var active by remember{mutableIntStateOf(0)}
    var stage by remember(active){mutableIntStateOf(0)}
    var notice by remember(active){mutableStateOf("")}
    for(id in 1..5){
        val unlocked=AdventureRules.secretUnlocked(id,save.done)
        val solved=id in save.secrets
        AdventureCard(bi("Secret room ","Hemligt rum ")+id){
            LText(AdventureRules.worlds[id-1],fontSize=14.sp)
            if(solved)LText(bi("Discovered ✓","Upptäckt ✓"),color=Color(0xFF257653))
            else if(!unlocked)LText(bi("Open boss door ${id*20} to unlock.","Öppna bossdörr ${id*20} för att låsa upp."))
            else if(active!=id)Button(onClick={active=id},enabled=!save.devMode,modifier=Modifier.fillMaxWidth()){LText(bi("Explore · 3 coins","Utforska · 3 mynt"))}
            else {
                LText(bi("Mechanism ${stage+1} / 2","Mekanism ${stage+1} / 2"),fontWeight=FontWeight.Bold)
                key(id,stage){MechanicalBoard(if((id+stage)%2==0)"wire" else "gears",id*20+stage,true){
                    if(stage==0)stage=1 else if(save.claimSecret(id)){notice=bi("Secret room opened! +3 coins","Hemligt rum öppnat! +3 mynt");active=0}
                }}
                if(notice.isNotEmpty())LText(notice)
                TextButton(onClick={active=0}){LText(bi("Leave room","Lämna rummet"))}
            }
        }
    }
}
@Composable private fun DoorCollection(save:Save){
    AdventureCard(bi("Door collection","Dörrsamling")){
        LText("${save.done.size} / 100",fontSize=24.sp,fontWeight=FontWeight.Black)
        for(world in 0..4){
            LText(AdventureRules.worlds[world],fontWeight=FontWeight.Bold)
            ((world*20+1)..(world*20+20)).toList().chunked(5).forEach{row->
                Row(Modifier.fillMaxWidth()){row.forEach{n->
                    Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                        DoorTileIcon(n in save.done,n in save.done,Modifier.fillMaxWidth().height(43.dp),world=world)
                        LText(n.toString(),fontSize=10.sp)
                    }
                }}
            }
        }
    }
}
@Composable internal fun HiddenTreasure(modifier:Modifier=Modifier,onCollect:()->Boolean){
    var moved by remember{mutableFloatStateOf(0f)}
    var revealed by remember{mutableStateOf(false)}
    val view=LocalView.current
    Box(modifier.size(62.dp,58.dp),contentAlignment=Alignment.Center){
        if(revealed){
            Canvas(Modifier.size(30.dp).clickable{if(onCollect())view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)}.semantics{contentDescription=bi("Collect hidden coin","Plocka upp gömt mynt")}){
                FantasyArt.coin(drawContext.canvas.nativeCanvas,size.width*.5f,size.height*.5f,size.width*.43f)
            }
        }
        if(!revealed)Canvas(Modifier.fillMaxSize().pointerInput(Unit){detectDragGestures(onDragCancel={moved=0f},onDragEnd={if(abs(moved)>size.width*.26f)revealed=true else moved=0f}){change,amount->change.consume();moved+=amount.x}}.semantics{contentDescription=bi("Suspicious loose stone","Misstänkt lös sten")}){
            val p=androidx.compose.ui.graphics.Path().apply{moveTo(size.width*.12f+moved,size.height*.68f);lineTo(size.width*.24f+moved,size.height*.40f);lineTo(size.width*.68f+moved,size.height*.34f);lineTo(size.width*.84f+moved,size.height*.66f);lineTo(size.width*.72f+moved,size.height*.78f);lineTo(size.width*.26f+moved,size.height*.82f);close()}
            drawPath(p,Color(0xFFAB957E));drawPath(p,Color(0xFF725F4D),style=androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
        }
    }
}
@Composable internal fun AdventureStats(save:Save){
    AdventureCard(bi("Statistics","Statistik")){
        fun value(label:String,v:String)=label+"  •  "+v
        listOf(value(bi("Doors opened","Öppnade dörrar"),"${save.done.size}/100"),value(bi("Boss doors","Bossdörrar"),"${save.done.count{it in AdventureRules.bosses}}/5"),value(bi("Attempts since this update","Försök sedan uppdateringen"),save.tries.toString()),value(bi("Puzzle time since this update","Pusseltid sedan uppdateringen"),"${save.playMs/60000} "+bi("min","min")),value(bi("Hints purchased","Köpta ledtrådar"),save.hints.values.sum().toString()),value("Solve",save.assisted.size.toString()),value(bi("Hidden coins","Gömda mynt"),"${save.found.size}/10"),value(bi("Daily doors","Dagens dörrar"),save.daily.size.toString()),value(bi("Secret rooms","Hemliga rum"),"${save.secrets.size}/5")).forEach{LText(it)}
    }
}
@Composable internal fun ShareProgress(save:Save){
    val ctx=LocalContext.current
    OutlinedButton(onClick={
        val text=bi("I've opened ${save.done.size}/100 doors in 100 Doors: Think Different!","Jag har öppnat ${save.done.size}/100 dörrar i 100 Doors: Think Different!")+"\nhttps://github.com/tdavor/100-Doors-Think-Different/releases"
        ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,text),null))
    },modifier=Modifier.fillMaxWidth()){LText(bi("Share achievement","Dela framsteg"))}
}
