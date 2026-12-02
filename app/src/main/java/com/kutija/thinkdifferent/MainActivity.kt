package com.kutija.thinkdifferent

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val Ink=Color(0xFF233449)
private val Cream=Color(0xFFF7F2E7)
private val Teal=Color(0xFF247E70)
private val Gold=Color(0xFFFFC45C)
private val Muted=Color(0xFF637180)
private val White=Color(0xFFFFFCF6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme=lightColorScheme(primary=Teal,onPrimary=Color.White,background=Cream,onBackground=Ink,surface=White,onSurface=Ink,secondary=Gold)) { Game() } }
    }
}
private class Save(context:Context) {
    private val pref=context.getSharedPreferences("doors_progress_v1",Context.MODE_PRIVATE)
    var done by mutableStateOf(pref.getStringSet("done", emptySet())!!.mapNotNull{it.toIntOrNull()}.filter{it in 1..20}.toSet());private set
    var noHints by mutableStateOf(pref.getStringSet("no_hints", emptySet())!!.mapNotNull{it.toIntOrNull()}.toSet());private set
    var bestMs by mutableLongStateOf(pref.getLong("best_ms",Long.MAX_VALUE));private set
    var active by mutableIntStateOf(pref.getInt("active",1).coerceIn(1,20));private set
    fun select(n:Int){ active=n;pref.edit().putInt("active",n).apply() }
    fun win(n:Int,hints:Int,ms:Long) {
        done=done+n;if(hints==0) noHints=noHints+n;if(ms<bestMs) bestMs=ms
        pref.edit().putStringSet("done",done.map{it.toString()}.toSet()).putStringSet("no_hints",noHints.map{it.toString()}.toSet()).putLong("best_ms",bestMs).apply()
    }
    fun reset(){pref.edit().clear().apply();done=emptySet();noHints=emptySet();bestMs=Long.MAX_VALUE;active=1}
    fun unlocked(n:Int)=n==1||n in done||(n-1) in done
    fun resume()=if(unlocked(active)&&active !in done) active else (1..20).firstOrNull{it !in done&&unlocked(it)}?:20
}
private enum class Page { HOME, LEVELS, PLAY, ACHIEVEMENTS, SETTINGS }
@Composable private fun Game() {
    val ctx=LocalContext.current
    val save=remember{Save(ctx.applicationContext)}
    var page by remember{mutableStateOf(Page.HOME)}
    var level by remember{mutableIntStateOf(save.resume())}
    var attempt by remember{mutableIntStateOf(0)}
    var reset by remember{mutableStateOf(false)}
    fun open(n:Int){if(save.unlocked(n)){level=n;save.select(n);attempt++;page=Page.PLAY}}
    BackHandler(page!=Page.HOME){page=if(page==Page.PLAY)Page.LEVELS else Page.HOME}
    Surface(Modifier.fillMaxSize(),color=Cream){
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal=18.dp,vertical=10.dp)){
            when(page){
                Page.HOME -> Home(save.done.size,{open(save.resume())},{page=Page.LEVELS},{page=Page.ACHIEVEMENTS},{page=Page.SETTINGS})
                Page.LEVELS -> { Header("Choose a door"){page=Page.HOME};Text("CHAPTER 01  /  BASIC LOGIC",color=Teal,fontWeight=FontWeight.Bold,fontSize=12.sp);Spacer(Modifier.height(9.dp));Text("${save.done.size} of 20 doors unlocked",color=Muted);Spacer(Modifier.height(18.dp));LazyVerticalGrid(columns=GridCells.Fixed(4),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                    items((1..100).toList()){n->val available=n<=20&&save.unlocked(n);val done=n in save.done
                        Surface(shape=RoundedCornerShape(14.dp),color=if(done)Teal else if(available)White else Color(0xFFE9E3D8),modifier=Modifier.aspectRatio(.82f).clickable(enabled=available){open(n)}){Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text(if(done)"✓" else if(available)"▯" else "·",fontSize=22.sp,color=if(done)Color.White else Muted);Text("%02d".format(n),fontWeight=FontWeight.Bold,color=if(done)Color.White else if(available)Ink else Muted)}}
                    }
                }}
                Page.PLAY -> key(level,attempt){ Play(level,save,{page=Page.LEVELS},{attempt++},{if(level<20)open(level+1)else page=Page.ACHIEVEMENTS}) }
                Page.ACHIEVEMENTS -> { Header("Achievements"){page=Page.HOME};Text("Small victories. Big brain energy.",color=Muted);Spacer(Modifier.height(15.dp));Achievement("First step","Open your first door",save.done.isNotEmpty());Achievement("Halfway there","Open 10 doors",save.done.size>=10);Achievement("Door master","Open all 20 MVP doors",save.done.size>=20);Achievement("Independent thinker","Solve 5 doors without hints",save.noHints.size>=5);Achievement("Speedster","Solve a door in under 3 seconds",save.bestMs<3000L) }
                Page.SETTINGS -> { Header("Settings"){page=Page.HOME};Text("100 Doors: Think Different",fontSize=24.sp,fontWeight=FontWeight.Black);Text("Version 0.1.0 • MVP",color=Muted);Spacer(Modifier.height(18.dp));Text("Offline prototype. No account, no lives, no energy, no tracking.");Spacer(Modifier.height(16.dp));OutlinedButton(onClick={reset=true},modifier=Modifier.fillMaxWidth()){Text("Reset progress")};Text("Language: English",color=Muted);if(reset)AlertDialog(onDismissRequest={reset=false},title={Text("Reset everything?")},text={Text("Your completed doors and achievements will be removed from this device.")},confirmButton={TextButton(onClick={save.reset();reset=false}){Text("Reset")}},dismissButton={TextButton(onClick={reset=false}){Text("Cancel")}}) }
            }
        }
    }
}
@Composable private fun Header(title:String,back:()->Unit){Row(Modifier.fillMaxWidth().padding(bottom=18.dp),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=back){Text("‹  Back")};Text(title,fontSize=21.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f),textAlign=TextAlign.End)}}
@Composable private fun Home(done:Int,play:()->Unit,levels:()->Unit,achieve:()->Unit,settings:()->Unit){
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("KUTIJA  /  PUZZLE LAB",fontWeight=FontWeight.Bold,fontSize=11.sp,color=Muted);TextButton(onClick=settings){Text("Settings ⚙")}}
        Spacer(Modifier.weight(.35f));Text("100",fontSize=84.sp,fontWeight=FontWeight.Black,color=Ink,lineHeight=80.sp);Text("DOORS",fontSize=45.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp);Text("THINK DIFFERENT",fontWeight=FontWeight.Bold,letterSpacing=3.sp,color=Teal,fontSize=14.sp)
        Spacer(Modifier.height(20.dp));Box(Modifier.size(126.dp,155.dp).background(Ink,RoundedCornerShape(15.dp)).padding(8.dp),contentAlignment=Alignment.CenterStart){Box(Modifier.fillMaxSize().background(Gold,RoundedCornerShape(9.dp)));Box(Modifier.fillMaxHeight().fillMaxWidth(.65f).background(Teal,RoundedCornerShape(7.dp)).border(3.dp,Ink,RoundedCornerShape(7.dp)),contentAlignment=Alignment.CenterEnd){Text("●",color=Gold,modifier=Modifier.padding(8.dp))}}
        Spacer(Modifier.height(20.dp));Text("The obvious answer is rarely the answer.",color=Muted,textAlign=TextAlign.Center);Spacer(Modifier.weight(.5f));Text("$done / 20 doors completed",color=Teal,fontWeight=FontWeight.Bold,fontSize=13.sp);LinearProgressIndicator(progress={done/20f},modifier=Modifier.fillMaxWidth().padding(top=8.dp,bottom=20.dp));Button(onClick=play,modifier=Modifier.fillMaxWidth().height(55.dp),shape=RoundedCornerShape(16.dp)){Text(if(done==0)"START PLAYING  →" else "CONTINUE  →",fontWeight=FontWeight.Black,fontSize=16.sp)};Spacer(Modifier.height(9.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){OutlinedButton(onClick=levels,modifier=Modifier.weight(1f)){Text("All doors")};OutlinedButton(onClick=achieve,modifier=Modifier.weight(1f)){Text("Achievements")}};Spacer(Modifier.height(10.dp));Text("20 playable doors • more to come",color=Muted,fontSize=12.sp)
    }
}
@Composable private fun Achievement(title:String,desc:String,earned:Boolean){Surface(shape=RoundedCornerShape(15.dp),color=White,modifier=Modifier.fillMaxWidth().padding(bottom=9.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(43.dp).background(if(earned)Gold else Cream,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){Text(if(earned)"★" else "☆",fontSize=24.sp,color=Ink)};Column(Modifier.weight(1f).padding(start=12.dp)){Text(title,fontWeight=FontWeight.Bold);Text(desc,color=Muted,fontSize=12.sp)};Text(if(earned)"✓" else "—",color=Teal,fontWeight=FontWeight.Bold)}}}
@Composable private fun Play(n:Int,save:Save,back:()->Unit,retry:()->Unit,next:()->Unit){
    val puzzle=remember{Puzzle(n)};val data=Levels[n]
    var solved by remember{mutableStateOf(false)};var showHint by remember{mutableStateOf(false)};var hintCount by remember{mutableIntStateOf(0)};var code by remember{mutableStateOf("")};var wrong by remember{mutableStateOf(false)}
    val started=remember{android.os.SystemClock.elapsedRealtime()}
    fun complete(){if(!solved){solved=true;save.win(n,hintCount,android.os.SystemClock.elapsedRealtime()-started)}}
    val codeLevel=n in listOf(3,8,16,17)
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=back){Text("‹ Doors")};Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){Text("DOOR %02d".format(n),fontWeight=FontWeight.Black,fontSize=19.sp);Text("CHAPTER 01",fontSize=10.sp,color=Muted)};TextButton(onClick=retry){Text("↻ Reset")}}
        LinearProgressIndicator(progress={n/20f},modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(10.dp));Text(data.clue,fontSize=if(codeLevel)19.sp else 23.sp,fontWeight=FontWeight.Black,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(8.dp))
        AndroidView(factory={PuzzleRoom(it,puzzle,::complete)},modifier=Modifier.fillMaxWidth().weight(1f),update={it.invalidate()})
        if(codeLevel&&!solved){
            val max=when(n){8->1;16->2;else->4}
            Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.Center){repeat(max){i->Box(Modifier.padding(3.dp).size(37.dp,39.dp).background(White,RoundedCornerShape(8.dp)).border(1.dp,if(wrong)Color(0xFFD04D54)else Muted,RoundedCornerShape(8.dp)),contentAlignment=Alignment.Center){Text(code.getOrNull(i)?.toString()?:"·",fontSize=22.sp,fontWeight=FontWeight.Bold)}}}
            if(wrong) Text("Not quite. Try again!",color=Color(0xFFB63D45),fontSize=12.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
            listOf(listOf("1","2","3"),listOf("4","5","6"),listOf("7","8","9"),listOf("⌫","0","OK")).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){row.forEach{k->FilledTonalButton(onClick={when(k){"⌫"->{code=code.dropLast(1);wrong=false};"OK"->{if(puzzle.act(Action.CODE,code))complete()else{wrong=true;code=""}};else->{if(code.length<max)code+=k;wrong=false}}},modifier=Modifier.weight(1f).height(39.dp).padding(vertical=1.dp),contentPadding=PaddingValues(0.dp),shape=RoundedCornerShape(9.dp)){Text(k,fontWeight=FontWeight.Bold)}}}}
        }
        Row(Modifier.fillMaxWidth().padding(top=9.dp),verticalAlignment=Alignment.CenterVertically){OutlinedButton(onClick={showHint=true;if(hintCount==0)hintCount=1},enabled=!solved){Text("✦ Hint")};Spacer(Modifier.weight(1f));Text("${hintCount}/3 hints",fontSize=12.sp,color=Muted)}
    }
    if(showHint&&!solved){AlertDialog(onDismissRequest={showHint=false},title={Text("Hint $hintCount / 3")},text={Text(data.hints[(hintCount-1).coerceIn(0,2)])},confirmButton={TextButton(onClick={if(hintCount<3)hintCount++ else showHint=false}){Text(if(hintCount<3)"Next hint" else "Close")}},dismissButton={TextButton(onClick={showHint=false}){Text("Back to door")}})}
    if(solved){Dialog(onDismissRequest={},properties=DialogProperties(dismissOnBackPress=false,dismissOnClickOutside=false)){Surface(color=White,shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("✦",fontSize=52.sp,color=Teal);Text("DOOR OPEN!",fontSize=27.sp,fontWeight=FontWeight.Black);Spacer(Modifier.height(8.dp));Text(data.win,textAlign=TextAlign.Center,color=Muted);Spacer(Modifier.height(17.dp));Button(onClick=next,modifier=Modifier.fillMaxWidth()){Text(if(n==20)"See achievements" else "Next door  →")};TextButton(onClick=back){Text("All doors")}}}}}
}
