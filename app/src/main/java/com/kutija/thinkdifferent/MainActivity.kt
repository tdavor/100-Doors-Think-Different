package com.kutija.thinkdifferent

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
    var done by mutableStateOf(pref.getStringSet("done", emptySet())!!.mapNotNull{it.toIntOrNull()}.filter{it in 1..Levels.all.size}.toSet());private set
    var noHints by mutableStateOf(pref.getStringSet("no_hints", emptySet())!!.mapNotNull{it.toIntOrNull()}.toSet());private set
    var bestMs by mutableLongStateOf(pref.getLong("best_ms",Long.MAX_VALUE));private set
    var active by mutableIntStateOf(pref.getInt("active",1).coerceIn(1,Levels.all.size));private set
    var coins by mutableIntStateOf(pref.getInt("coins",CoinRules.START+done.size)); private set
    var hints by mutableStateOf(pref.getStringSet("purchased_hints",emptySet())!!.mapNotNull{val s=it.split(":"); if(s.size==2){val n=s[0].toIntOrNull();val h=s[1].toIntOrNull();if(n!=null && h!=null && h in 1..3) n to h else null}else null}.toMap());private set
    val devAvailable = context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
    var musicEnabled by mutableStateOf(pref.getBoolean("music_enabled",true));private set
    fun setMusic(enabled:Boolean){musicEnabled=enabled;pref.edit().putBoolean("music_enabled",enabled).apply()}
    var devMode by mutableStateOf(devAvailable && pref.getBoolean("dev_mode",false));private set
    fun setDeveloperMode(enabled:Boolean){devMode=devAvailable&&enabled;pref.edit().putBoolean("dev_mode",devMode).apply()}
    fun buyHint(n:Int):Boolean { val old=hints[n]?:0;if(old>=3)return true;val price=CoinRules.price(old,old+1);if(!CoinRules.canReveal(coins,old,old+1,false))return false;coins-=price;hints=hints+(n to old+1);pref.edit().putInt("coins",coins).putStringSet("purchased_hints",hints.map{(k,v)->"$k:$v"}.toSet()).commit();return true }
    fun select(n:Int){ if(!devMode){active=n;pref.edit().putInt("active",n).apply()} }
    fun win(n:Int,hints:Int,ms:Long) {
        if(devMode)return
        coins=CoinRules.reward(coins,n !in done);done=done+n;if(hints==0) noHints=noHints+n;if(ms<bestMs) bestMs=ms
        pref.edit().putInt("coins",coins).putStringSet("done",done.map{it.toString()}.toSet()).putStringSet("no_hints",noHints.map{it.toString()}.toSet()).putLong("best_ms",bestMs).apply()
    }
    fun reset(){pref.edit().clear().putBoolean("music_enabled",musicEnabled).apply();done=emptySet();noHints=emptySet();bestMs=Long.MAX_VALUE;active=1;coins=CoinRules.START;hints=emptyMap();devMode=false}
    fun unlocked(n:Int)=DoorAccess.allowed(n,Levels.all.size,done,devMode)
    private fun normalUnlocked(n:Int)=DoorAccess.allowed(n,Levels.all.size,done,false)
    fun resume()=if(normalUnlocked(active)&&active !in done) active else (1..Levels.all.size).firstOrNull{it !in done&&normalUnlocked(it)}?:Levels.all.size
}
private enum class Page { HOME, LEVELS, PLAY, ACHIEVEMENTS, SETTINGS, SHOP }
@Composable private fun Game() {
    val ctx=LocalContext.current
    val save=remember{Save(ctx.applicationContext)}
    val updater=rememberGameUpdater()
    var page by remember{mutableStateOf(Page.HOME)}
    var level by remember{mutableIntStateOf(save.resume())}
    var attempt by remember{mutableIntStateOf(0)}
    var reset by remember{mutableStateOf(false)}
    BackgroundMusic(save.musicEnabled && !(page==Page.PLAY && (level in 45..46 || MasterRules.usesMicrophone(level))))
    fun open(n:Int){if(save.unlocked(n)){level=n;save.select(n);attempt++;page=Page.PLAY}}
    BackHandler(page!=Page.HOME){page=if(page==Page.PLAY)Page.LEVELS else Page.HOME}
    Surface(Modifier.fillMaxSize(),color=Cream){
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal=18.dp,vertical=10.dp)){
            when(page){
                Page.HOME -> Home(save.done.size,save.coins,{open(save.resume())},{page=Page.LEVELS},{page=Page.ACHIEVEMENTS},{page=Page.SETTINGS},{page=Page.SHOP})
                Page.LEVELS -> { Header("Choose a door"){page=Page.HOME};Text("CHAPTERS 01–05  /  THINK DIFFERENT",color=Teal,fontWeight=FontWeight.Bold,fontSize=12.sp);Spacer(Modifier.height(9.dp));Text("${save.done.size} of ${Levels.all.size} doors completed",color=Muted);if(save.devMode)Text("DEV MODE • All doors available",color=Teal,fontWeight=FontWeight.Bold,fontSize=12.sp);Spacer(Modifier.height(18.dp));LazyVerticalGrid(columns=GridCells.Fixed(4),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                    items((1..100).toList()){n->val available=n<=Levels.all.size&&save.unlocked(n);val done=n in save.done
                        Surface(shape=RoundedCornerShape(14.dp),color=if(done)Teal else if(available)White else Color(0xFFE9E3D8),modifier=Modifier.aspectRatio(.82f).clickable(enabled=available){open(n)}){Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text(if(done)"✓" else if(available)"▯" else "·",fontSize=22.sp,color=if(done)Color.White else Muted);Text("%02d".format(n),fontWeight=FontWeight.Bold,color=if(done)Color.White else if(available)Ink else Muted)}}
                    }
                }}
                Page.PLAY -> key(level,attempt){ Play(level,save,{page=Page.LEVELS},{attempt++},{if(level<Levels.all.size)open(level+1)else page=Page.ACHIEVEMENTS},{page=Page.SHOP}) }
                Page.ACHIEVEMENTS -> { Header("Achievements"){page=Page.HOME};Text("Small victories. Big brain energy.",color=Muted);Spacer(Modifier.height(15.dp));Achievement("First step","Open your first door",save.done.isNotEmpty());Achievement("Halfway there","Open 10 doors",save.done.size>=10);Achievement("Door master","Open all 100 doors",save.done.size>=100);Achievement("Independent thinker","Solve 5 doors without hints",save.noHints.size>=5);Achievement("Speedster","Solve a door in under 3 seconds",save.bestMs<3000L) }
                Page.SETTINGS -> { Header("Settings"){page=Page.HOME};Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){
                    Text("About",fontSize=24.sp,fontWeight=FontWeight.Black);Text("100 Doors: Think Different",fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Version 0.6.0 • Kutija",color=Muted);Spacer(Modifier.height(12.dp));Text("A playful offline puzzle game. No lives, no energy, no account.");TextButton(onClick={external(ctx,"mailto:t.davor@gmail.com")}){Text("Contact: t.davor@gmail.com")}
                    OutlinedButton(onClick={external(ctx,"https://buymeacoffee.com/wjkrddbhyx")},modifier=Modifier.fillMaxWidth()){Text("☕ Buy me a coffee")}
                    GameUpdateSettings(updater)
                    Spacer(Modifier.height(12.dp));Surface(shape=RoundedCornerShape(14.dp),color=White,modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Background music",fontWeight=FontWeight.Bold);Text("Soft instrumental soundtrack",fontSize=13.sp,color=Muted)};Switch(checked=save.musicEnabled,onCheckedChange={save.setMusic(it)})}}
                    Spacer(Modifier.height(12.dp));OutlinedButton(onClick={page=Page.SHOP},modifier=Modifier.fillMaxWidth()){Text("Coin shop • ${save.coins} coins")}
                    if(save.devAvailable){Spacer(Modifier.height(12.dp));Surface(shape=RoundedCornerShape(14.dp),color=Color(0xFFFFE6B1),modifier=Modifier.fillMaxWidth()){
                        Column(Modifier.padding(12.dp)){Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Developer Mode",fontWeight=FontWeight.Bold);Text("All doors unlocked • free hints",fontSize=13.sp,color=Muted)};Switch(checked=save.devMode,onCheckedChange={save.setDeveloperMode(it)})};Text("Debug builds only. Play any door in any order. Test attempts do not change normal progress, achievements or coins. Free hints are temporary.",fontSize=12.sp,color=Muted)}
                    }}
                    OutlinedButton(onClick={reset=true},modifier=Modifier.fillMaxWidth()){Text("Reset progress")};Text("Language: English",color=Muted)
                    if(reset)AlertDialog(onDismissRequest={reset=false},title={Text("Reset everything?")},text={Text("Your completed doors, unlocked hints and earned coins will be reset to the initial 10 coins.")},confirmButton={TextButton(onClick={save.reset();reset=false}){Text("Reset")}},dismissButton={TextButton(onClick={reset=false}){Text("Cancel")}}) }}
                Page.SHOP -> { Header("Coin shop"){page=Page.HOME};Text("Your balance: ${save.coins} coins",fontSize=24.sp,fontWeight=FontWeight.Bold);Text("Earn one coin for each new door. Hint 1: 2 coins, hint 2: 3 coins, hint 3: 5 coins. All three cost 10 coins.",color=Muted);Spacer(Modifier.height(16.dp));listOf("10 coins — $1.99","40 coins — $4.99").forEach{item->Surface(shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth().padding(bottom=12.dp)){Column(Modifier.padding(16.dp)){Text(item,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Planned price • purchases not available in this test build",color=Muted);Button(onClick={},enabled=false,modifier=Modifier.fillMaxWidth()){Text("Coming soon")}}}};Text("No real payments are collected in this version. All doors can be solved without hints.") }

            }
        }
    }
    GameUpdateDialogs(updater)
}
private fun external(ctx:Context,url:String){try{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(e:Exception){Toast.makeText(ctx,"No app can open this link",Toast.LENGTH_SHORT).show()}}
@Composable private fun Header(title:String,back:()->Unit){Row(Modifier.fillMaxWidth().padding(bottom=18.dp),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=back){Text("‹  Back")};Text(title,fontSize=21.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f),textAlign=TextAlign.End)}}
@Composable private fun Home(done:Int,coins:Int,play:()->Unit,levels:()->Unit,achieve:()->Unit,settings:()->Unit,shop:()->Unit){
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("KUTIJA  /  PUZZLE LAB",fontWeight=FontWeight.Bold,fontSize=11.sp,color=Muted);TextButton(onClick=settings){Text("Settings ⚙")}}
        TextButton(onClick=shop){Text("● $coins coins",color=Teal,fontWeight=FontWeight.Bold)};Spacer(Modifier.weight(.35f));Text("100",fontSize=84.sp,fontWeight=FontWeight.Black,color=Ink,lineHeight=80.sp);Text("DOORS",fontSize=45.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp);Text("THINK DIFFERENT",fontWeight=FontWeight.Bold,letterSpacing=3.sp,color=Teal,fontSize=14.sp)
        Spacer(Modifier.height(20.dp));Box(Modifier.size(126.dp,155.dp).background(Ink,RoundedCornerShape(15.dp)).padding(8.dp),contentAlignment=Alignment.CenterStart){Box(Modifier.fillMaxSize().background(Gold,RoundedCornerShape(9.dp)));Box(Modifier.fillMaxHeight().fillMaxWidth(.65f).background(Teal,RoundedCornerShape(7.dp)).border(3.dp,Ink,RoundedCornerShape(7.dp)),contentAlignment=Alignment.CenterEnd){Text("●",color=Gold,modifier=Modifier.padding(8.dp))}}
        Spacer(Modifier.height(20.dp));Text("The obvious answer is rarely the answer.",color=Muted,textAlign=TextAlign.Center);Spacer(Modifier.weight(.5f));Text("$done / ${Levels.all.size} doors completed",color=Teal,fontWeight=FontWeight.Bold,fontSize=13.sp);LinearProgressIndicator(progress={done/Levels.all.size.toFloat()},modifier=Modifier.fillMaxWidth().padding(top=8.dp,bottom=20.dp));Button(onClick=play,modifier=Modifier.fillMaxWidth().height(55.dp),shape=RoundedCornerShape(16.dp)){Text(if(done==0)"START PLAYING  →" else "CONTINUE  →",fontWeight=FontWeight.Black,fontSize=16.sp)};Spacer(Modifier.height(9.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){OutlinedButton(onClick=levels,modifier=Modifier.weight(1f)){Text("All doors")};OutlinedButton(onClick=achieve,modifier=Modifier.weight(1f)){Text("Achievements")}};Spacer(Modifier.height(10.dp));Text("100 playable doors • five chapters",color=Muted,fontSize=12.sp)
    }
}
@Composable private fun Achievement(title:String,desc:String,earned:Boolean){Surface(shape=RoundedCornerShape(15.dp),color=White,modifier=Modifier.fillMaxWidth().padding(bottom=9.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(43.dp).background(if(earned)Gold else Cream,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){Text(if(earned)"★" else "☆",fontSize=24.sp,color=Ink)};Column(Modifier.weight(1f).padding(start=12.dp)){Text(title,fontWeight=FontWeight.Bold);Text(desc,color=Muted,fontSize=12.sp)};Text(if(earned)"✓" else "—",color=Teal,fontWeight=FontWeight.Bold)}}}
@Composable private fun Play(n:Int,save:Save,back:()->Unit,retry:()->Unit,next:()->Unit,shop:()->Unit){
    val puzzle=remember{Puzzle(n)};val data=Levels[n]
    var solved by remember{mutableStateOf(false)};var showHint by remember{mutableStateOf(false)};var hintCount by remember{mutableIntStateOf(save.hints[n]?:0)};var showCoins by remember{mutableStateOf(false)};val firstSolve=remember{n !in save.done};var code by remember{mutableStateOf("")};var wrong by remember{mutableStateOf(false)}
    fun revealHint():Boolean {if(hintCount>=3)return true;if(save.devMode){hintCount++;return true};if(save.buyHint(n)){hintCount=save.hints[n]?:hintCount;return true};return false}
    val started=remember{android.os.SystemClock.elapsedRealtime()}
    fun complete(){if(!solved){solved=true;save.win(n,hintCount,android.os.SystemClock.elapsedRealtime()-started)}}
    val codeLevel=n in listOf(3,8,16,17)
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=back){Text("‹ Doors")};Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){Text("DOOR %02d".format(n),fontWeight=FontWeight.Black,fontSize=19.sp);Text("CHAPTER %02d".format((n-1)/20+1),fontSize=10.sp,color=Muted)};TextButton(onClick=retry){Text("↻ Reset")}}
        LinearProgressIndicator(progress={n/Levels.all.size.toFloat()},modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(10.dp));Text(data.clue,fontSize=if(codeLevel)19.sp else 23.sp,fontWeight=FontWeight.Black,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(8.dp))
        if(MasterRules.steps(n).isNotEmpty()) MasterRoom(n,Modifier.fillMaxWidth().weight(1f),solved){answer->val before=puzzle.masterStage;if(puzzle.act(Action.MASTER,answer))complete();puzzle.masterStage>before} else if(n>=61) MindRoom(n,Modifier.fillMaxWidth().weight(1f),solved){answer->if(puzzle.act(Action.MIND,answer)){complete();true}else false} else if(n>=41) DeviceRoom(n,Modifier.fillMaxWidth().weight(1f),solved){if(puzzle.act(Action.DEVICE))complete()} else AndroidView(factory={if(n<=20) PuzzleRoom(it,puzzle,::complete) else PhysicalRoom(it,puzzle,::complete)},modifier=Modifier.fillMaxWidth().weight(1f),update={it.invalidate()})
        if(codeLevel&&!solved){
            val max=when(n){8->1;16->2;else->4}
            Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.Center){repeat(max){i->Box(Modifier.padding(3.dp).size(37.dp,39.dp).background(White,RoundedCornerShape(8.dp)).border(1.dp,if(wrong)Color(0xFFD04D54)else Muted,RoundedCornerShape(8.dp)),contentAlignment=Alignment.Center){Text(code.getOrNull(i)?.toString()?:"·",fontSize=22.sp,fontWeight=FontWeight.Bold)}}}
            if(wrong) Text("Not quite. Try again!",color=Color(0xFFB63D45),fontSize=12.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
            listOf(listOf("1","2","3"),listOf("4","5","6"),listOf("7","8","9"),listOf("⌫","0","OK")).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){row.forEach{k->FilledTonalButton(onClick={when(k){"⌫"->{code=code.dropLast(1);wrong=false};"OK"->{if(puzzle.act(Action.CODE,code))complete()else{wrong=true;code=""}};else->{if(code.length<max)code+=k;wrong=false}}},modifier=Modifier.weight(1f).height(39.dp).padding(vertical=1.dp),contentPadding=PaddingValues(0.dp),shape=RoundedCornerShape(9.dp)){Text(k,fontWeight=FontWeight.Bold)}}}}
        }
        Row(Modifier.fillMaxWidth().padding(top=9.dp),verticalAlignment=Alignment.CenterVertically){OutlinedButton(onClick={if(hintCount>0){showHint=true}else if(revealHint()){showHint=true}else showCoins=true},enabled=!solved){Text(if(hintCount==0)if(save.devMode)"✦ Hint · FREE" else "✦ Hint · ${CoinRules.hintCost(1)}" else "✦ Hints $hintCount/3")};Spacer(Modifier.weight(1f));TextButton(onClick=shop){Text(if(save.devMode)"DEV • ● ${save.coins}" else "● ${save.coins}",fontWeight=FontWeight.Bold)}}
    }
    if(showHint&&!solved){AlertDialog(onDismissRequest={showHint=false},title={Text("Hint $hintCount / 3")},text={Column{data.hints.take(hintCount).forEachIndexed{i,h->Text("${i+1}. $h",modifier=Modifier.padding(bottom=8.dp))};Text("Balance: ${save.coins} coins",color=Muted)}},confirmButton={TextButton(onClick={if(hintCount<3){if(!revealHint()){showHint=false;showCoins=true}}else showHint=false}){Text(if(hintCount<3)if(save.devMode)"Next hint · FREE" else "Next hint · ${CoinRules.hintCost(hintCount+1)} coins" else "Close")}},dismissButton={TextButton(onClick={showHint=false}){Text("Back to door")}})}
    if(showCoins)AlertDialog(onDismissRequest={showCoins=false},title={Text("Not enough coins")},text={Text("The next hint costs ${CoinRules.hintCost(hintCount+1)} coins. You have ${save.coins}. Try this puzzle without a hint or revisit the coin shop.")},confirmButton={TextButton(onClick={showCoins=false;shop()}){Text("Coin shop")}},dismissButton={TextButton(onClick={showCoins=false}){Text("Keep trying")}})
    if(solved){Dialog(onDismissRequest={},properties=DialogProperties(dismissOnBackPress=false,dismissOnClickOutside=false)){Surface(color=White,shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("✦",fontSize=52.sp,color=Teal);Text(if(n==100&&!save.devMode&&save.done.size==100)"ALL DOORS OPEN!" else "DOOR OPEN!",fontSize=27.sp,fontWeight=FontWeight.Black);Spacer(Modifier.height(8.dp));Text(data.win,textAlign=TextAlign.Center,color=Muted);Text(if(save.devMode)"DEV TEST • No progress or coins changed" else if(firstSolve)"+1 coin • ${save.coins} total" else "Already completed • no extra coin",color=Teal,fontWeight=FontWeight.Bold);Spacer(Modifier.height(17.dp));Button(onClick=next,modifier=Modifier.fillMaxWidth()){Text(if(n==100)"View all achievements" else "Next door  →")};TextButton(onClick=back){Text("All doors")}}}}}
}
