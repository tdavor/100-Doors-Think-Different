package com.kutija.thinkdifferent

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.delay
import androidx.compose.foundation.verticalScroll
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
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

private val Ink=Color(0xFF51321F)
private val Cream=Color(0xFFFFEAC6)
private val Teal=Color(0xFF885022)
private val Gold=Color(0xFFFFC34B)
private val Muted=Color(0xFF80664F)
private val White=Color(0xFFFFF8E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme=lightColorScheme(primary=Teal,onPrimary=Color.White,background=Cream,onBackground=Ink,surface=White,onSurface=Ink,secondary=Gold)) { GameLaunch{ready->Game(ready)} } }
    }
}
internal class Save(context:Context) {
    private val pref=context.getSharedPreferences("doors_progress_v1",Context.MODE_PRIVATE)
    var done by mutableStateOf(pref.getStringSet("done", emptySet())!!.mapNotNull{it.toIntOrNull()}.filter{it in 1..Levels.all.size}.toSet());private set
    var assisted by mutableStateOf(pref.getStringSet("assisted",emptySet())!!.mapNotNull{it.toIntOrNull()}.toSet());private set
    var noHints by mutableStateOf(pref.getStringSet("no_hints", emptySet())!!.mapNotNull{it.toIntOrNull()}.toSet());private set
    var bestMs by mutableLongStateOf(pref.getLong("best_ms",Long.MAX_VALUE));private set
    var active by mutableIntStateOf(pref.getInt("active",1).coerceIn(1,Levels.all.size));private set
    var coins by mutableIntStateOf(pref.getInt("coins",CoinRules.START+done.size)); private set
    var hints by mutableStateOf(pref.getStringSet("purchased_hints",emptySet())!!.mapNotNull{val s=it.split(":"); if(s.size==2){val n=s[0].toIntOrNull();val h=s[1].toIntOrNull();if(n!=null && h!=null && h in 1..3) n to h else null}else null}.toMap());private set
    var daily by mutableStateOf(pref.getStringSet("daily",emptySet())!!.toSet());private set
    var wheelDays by mutableStateOf(pref.getStringSet("wheel_days",emptySet())!!.toSet());private set
    var found by mutableStateOf(pref.getStringSet("hidden_coins",emptySet())!!.mapNotNull{it.toIntOrNull()}.toSet());private set
    var secrets by mutableStateOf(pref.getStringSet("secret_rooms",emptySet())!!.mapNotNull{it.toIntOrNull()}.toSet());private set
    var adRewards by mutableStateOf(pref.getStringSet("ad_rewards",emptySet())!!.mapNotNull{val p=it.split("=");if(p.size==2){p[1].toIntOrNull()?.let{v->p[0] to v}}else null}.toMap());private set
    fun adRemaining(date:java.time.LocalDate)=if(devMode)0 else (3-(adRewards[date.toString()]?:0)).coerceAtLeast(0)
    internal fun grantTestAdReward(date:java.time.LocalDate):Boolean {
        if(adRemaining(date)==0)return false
        val next=adRewards+(date.toString() to ((adRewards[date.toString()]?:0)+1));val balance=addCoins(2)
        if(!pref.edit().putStringSet("ad_rewards",next.map{(k,v)->"$k=$v"}.toSet()).putInt("coins",balance).commit())return false
        adRewards=next;coins=balance;return true
    }
    var endlessCleared by mutableIntStateOf(pref.getInt("endless_cleared",0).coerceIn(0,Int.MAX_VALUE-1));private set
    var challengeDone by mutableStateOf(pref.getStringSet("challenge_done",emptySet())!!.mapNotNull{it.toIntOrNull()}.filter{it in 1..100}.toSet());private set
    fun finishEndless(round:Int):Boolean {if(devMode||!ArchitectStory.complete(done)||round!=endlessCleared||endlessCleared>=Int.MAX_VALUE-1)return false;val next=endlessCleared+1;if(!pref.edit().putInt("endless_cleared",next).commit())return false;endlessCleared=next;return true}
    fun finishChallenge(n:Int){if(devMode||n !in done||n in challengeDone)return;val next=challengeDone+n;if(pref.edit().putStringSet("challenge_done",next.map{it.toString()}.toSet()).commit())challengeDone=next}
    var playMs by mutableLongStateOf(pref.getLong("play_ms",0L));private set
    var tries by mutableIntStateOf(pref.getInt("tries",0));private set
    private fun addCoins(amount:Int):Int=(coins.toLong()+amount).coerceAtMost(1_000_000L).toInt()
    fun claimDaily(date:java.time.LocalDate):Int {if(devMode)return 0;val amount=AdventureRules.dailyReward(daily,date);if(amount<=0)return 0;val next=daily+date.toString();val balance=addCoins(amount);if(!pref.edit().putStringSet("daily",next).putInt("coins",balance).commit())return 0;daily=next;coins=balance;return amount}
    fun spin(date:java.time.LocalDate):Int {if(devMode||date.toString() in wheelDays)return 0;val amount=AdventureRules.wheel(date);val next=wheelDays+date.toString();val balance=addCoins(amount);if(!pref.edit().putStringSet("wheel_days",next).putInt("coins",balance).commit())return 0;wheelDays=next;coins=balance;return amount}
    fun findCoin(n:Int):Boolean {if(devMode||n !in AdventureRules.hiddenDoors||n in found||!unlocked(n))return false;val next=found+n;val balance=addCoins(1);if(!pref.edit().putStringSet("hidden_coins",next.map{it.toString()}.toSet()).putInt("coins",balance).commit())return false;found=next;coins=balance;return true}
    fun claimSecret(id:Int):Boolean {if(devMode||id in secrets||!AdventureRules.secretUnlocked(id,done))return false;val next=secrets+id;val balance=addCoins(3);if(!pref.edit().putStringSet("secret_rooms",next.map{it.toString()}.toSet()).putInt("coins",balance).commit())return false;secrets=next;coins=balance;return true}
    fun recordPlay(ms:Long){if(devMode)return;playMs=(playMs+ms.coerceIn(0L,86_400_000L)).coerceAtMost(Long.MAX_VALUE/2);tries=(tries+1).coerceAtMost(1_000_000);pref.edit().putLong("play_ms",playMs).putInt("tries",tries).apply()}
    val devAvailable = context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
    var swedish by mutableStateOf(pref.getBoolean("swedish",java.util.Locale.getDefault().language=="sv"));private set
    fun chooseLanguage(value:Boolean){swedish=value;GameLanguage.swedish=value;pref.edit().putBoolean("swedish",value).apply()}
    var effectsEnabled by mutableStateOf(pref.getBoolean("effects_enabled",true));private set
    fun chooseEffects(enabled:Boolean){effectsEnabled=enabled;pref.edit().putBoolean("effects_enabled",enabled).apply()}
    var musicEnabled by mutableStateOf(pref.getBoolean("music_enabled",true));private set
    fun setMusic(enabled:Boolean){musicEnabled=enabled;pref.edit().putBoolean("music_enabled",enabled).apply()}
    var devMode by mutableStateOf(devAvailable && pref.getBoolean("dev_mode",false));private set
    fun setDeveloperMode(enabled:Boolean){devMode=devAvailable&&enabled;pref.edit().putBoolean("dev_mode",devMode).apply()}
    fun buyHint(n:Int):Boolean { val old=hints[n]?:0;if(old>=3)return true;val price=CoinRules.price(old,old+1);if(!CoinRules.canReveal(coins,old,old+1,false))return false;coins-=price;hints=hints+(n to old+1);pref.edit().putInt("coins",coins).putStringSet("purchased_hints",hints.map{(k,v)->"$k:$v"}.toSet()).commit();return true }
    fun solveCost(n:Int)=CoinRules.solveCost(hints[n]?:0,devMode,n in done)
    fun solveDoor(n:Int):Boolean {
        if(!unlocked(n))return false
        if(devMode||n in done)return true
        val price=solveCost(n)
        if(!CoinRules.canSolve(coins,hints[n]?:0))return false
        val newCoins=coins-price;val newDone=done+n;val newAssisted=assisted+n
        if(!pref.edit().putInt("coins",newCoins).putStringSet("done",newDone.map{it.toString()}.toSet()).putStringSet("assisted",newAssisted.map{it.toString()}.toSet()).commit())return false
        coins=newCoins;done=newDone;assisted=newAssisted;return true
    }
    fun select(n:Int){ if(!devMode){active=n;pref.edit().putInt("active",n).apply()} }
    fun win(n:Int,hints:Int,ms:Long) {
        if(devMode)return
        coins=addCoins(AdventureRules.reward(n,n !in done));done=done+n;assisted=assisted-n;if(hints==0) noHints=noHints+n;if(ms<bestMs) bestMs=ms
        pref.edit().putInt("coins",coins).putStringSet("done",done.map{it.toString()}.toSet()).putStringSet("no_hints",noHints.map{it.toString()}.toSet()).putLong("best_ms",bestMs).putStringSet("assisted",assisted.map{it.toString()}.toSet()).apply()
    }
    fun backup():String {
        val j=org.json.JSONObject().put("format","thinkdifferent-progress").put("schema",1)
        fun arr(values:Collection<*>)=org.json.JSONArray(values.toList())
        return j.put("done",arr(done)).put("assisted",arr(assisted)).put("noHints",arr(noHints)).put("bestMs",bestMs)
            .put("active",active).put("coins",coins).put("hints",org.json.JSONObject(hints.mapKeys{it.key.toString()}))
            .put("adRewards",org.json.JSONObject(adRewards)).put("daily",arr(daily)).put("wheelDays",arr(wheelDays)).put("found",arr(found)).put("secrets",arr(secrets)).put("playMs",playMs).put("tries",tries)
            .put("endlessCleared",endlessCleared).put("challengeDone",arr(challengeDone)).put("swedish",swedish).put("music",musicEnabled).put("effects",effectsEnabled).toString(2)
    }
    fun restore(data:String):Boolean {
        return runCatching{
            require(data.length<=2_000_000)
            val j=org.json.JSONObject(data);require(j.getString("format")=="thinkdifferent-progress"&&j.getInt("schema")==1)
            fun intSet(key:String,range:IntRange):Set<Int>{val a=j.getJSONArray(key);require(a.length()<=range.count());return (0 until a.length()).map{a.getInt(it).also{v->require(v in range)}}.toSet()}
            fun dates(key:String):Set<String>{val a=j.getJSONArray(key);require(a.length()<=40000);return (0 until a.length()).map{java.time.LocalDate.parse(a.getString(it)).toString()}.toSet()}
            val nd=intSet("done",1..100);val na=intSet("assisted",1..100);val nh=intSet("noHints",1..100);require(nd.containsAll(na)&&nd.containsAll(nh))
            val nc=j.getInt("coins");val level=j.getInt("active");val best=j.getLong("bestMs");require(nc in 0..1_000_000&&level in 1..100&&best>=0)
            val h=j.getJSONObject("hints");val hm=h.keys().asSequence().associate{key->key.toInt().also{require(it in 1..100)} to h.getInt(key).also{require(it in 1..3)}}
            val ad=j.optJSONObject("adRewards")?:org.json.JSONObject();require(ad.length()<=40000);val newAd=ad.keys().asSequence().associate{key->java.time.LocalDate.parse(key).toString() to ad.getInt(key).also{require(it in 1..3)}}
            val ndaily=dates("daily");val nwheel=dates("wheelDays");val nf=intSet("found",1..100);val ns=intSet("secrets",1..5);require(AdventureRules.hiddenDoors.containsAll(nf)&&ns.all{AdventureRules.secretUnlocked(it,nd)})
            val time=j.getLong("playMs");val attempts=j.getInt("tries");require(time in 0..Long.MAX_VALUE/2&&attempts in 0..1_000_000)
            val ec=j.optInt("endlessCleared",0);require(ec in 0..Int.MAX_VALUE-1);val cd=if(j.has("challengeDone"))intSet("challengeDone",1..100) else emptySet();require(nd.containsAll(cd));require(ec==0||ArchitectStory.complete(nd))
            val sv=j.getBoolean("swedish");val mus=j.getBoolean("music");val eff=j.getBoolean("effects")
            fun stringSet(v:Set<Int>)=v.map{it.toString()}.toSet()
            require(pref.edit().putStringSet("done",stringSet(nd)).putStringSet("assisted",stringSet(na)).putStringSet("no_hints",stringSet(nh)).putLong("best_ms",best).putInt("active",level).putInt("coins",nc)
                .putStringSet("purchased_hints",hm.map{(k,v)->"$k:$v"}.toSet()).putStringSet("ad_rewards",newAd.map{(k,v)->"$k=$v"}.toSet()).putStringSet("daily",ndaily).putStringSet("wheel_days",nwheel).putStringSet("hidden_coins",stringSet(nf)).putStringSet("secret_rooms",stringSet(ns)).putLong("play_ms",time).putInt("tries",attempts).putBoolean("swedish",sv).putBoolean("music_enabled",mus).putBoolean("effects_enabled",eff).putBoolean("dev_mode",false).putInt("endless_cleared",ec).putStringSet("challenge_done",stringSet(cd)).commit())
            endlessCleared=ec;challengeDone=cd;done=nd;assisted=na;noHints=nh;bestMs=best;active=level;coins=nc;hints=hm;daily=ndaily;adRewards=newAd;wheelDays=nwheel;found=nf;secrets=ns;playMs=time;tries=attempts;swedish=sv;GameLanguage.swedish=sv;musicEnabled=mus;effectsEnabled=eff;devMode=false
            true
        }.getOrDefault(false)
    }
    fun reset(){pref.edit().clear().putBoolean("swedish",swedish).putBoolean("music_enabled",musicEnabled).putBoolean("effects_enabled",effectsEnabled).apply();endlessCleared=0;challengeDone=emptySet();done=emptySet();assisted=emptySet();noHints=emptySet();bestMs=Long.MAX_VALUE;active=1;coins=CoinRules.START;hints=emptyMap();adRewards=emptyMap();daily=emptySet();wheelDays=emptySet();found=emptySet();secrets=emptySet();playMs=0L;tries=0;devMode=false}
    fun unlocked(n:Int)=DoorAccess.allowed(n,Levels.all.size,done,devMode)
    private fun normalUnlocked(n:Int)=DoorAccess.allowed(n,Levels.all.size,done,false)
    fun resume()=if(normalUnlocked(active)&&active !in done) active else (1..Levels.all.size).firstOrNull{it !in done&&normalUnlocked(it)}?:Levels.all.size
}
private enum class Page { HOME, LEVELS, PLAY, ACHIEVEMENTS, SETTINGS, SHOP, ADVENTURE, STORY, MODES, ENDLESS, CHALLENGE_PLAY }
@Composable private fun Game(ready:Boolean) {
    val ctx=LocalContext.current
    val save=remember{Save(ctx.applicationContext)}
    SideEffect{GameLanguage.swedish=save.swedish}
    val updater=rememberGameUpdater()
    val microphoneSetup=rememberMicrophoneSetup()
    var page by remember{mutableStateOf(Page.HOME)}
    var level by remember{mutableIntStateOf(save.resume())}
    var attempt by remember{mutableIntStateOf(0)}
    var reset by remember{mutableStateOf(false)}
    val usesMic=remember(level){MasterRules.usesMicrophone(level)}
    BackgroundMusic(ready&&save.musicEnabled && !(page in setOf(Page.PLAY,Page.CHALLENGE_PLAY) && usesMic),if(page in setOf(Page.PLAY,Page.CHALLENGE_PLAY))AdventureRules.world(level) else 0)
    fun open(n:Int){if(save.unlocked(n)){level=n;save.select(n);attempt++;page=Page.PLAY}}
    BackHandler(ready&&page!=Page.HOME){page=when(page){Page.PLAY->Page.LEVELS;Page.STORY,Page.MODES->Page.ADVENTURE;Page.ENDLESS,Page.CHALLENGE_PLAY->Page.MODES;else->Page.HOME}}
    Surface(Modifier.fillMaxSize(),color=Cream){
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal=18.dp,vertical=10.dp)){
            when(page){
                Page.HOME -> Home(save.done.size,save.coins,{open(save.resume())},{page=Page.LEVELS},{page=Page.ACHIEVEMENTS},{page=Page.SETTINGS},{page=Page.SHOP},{page=Page.ADVENTURE})
                Page.ADVENTURE -> {Header("Adventure"){page=Page.HOME};AdventurePage(save,{page=Page.STORY},{page=Page.MODES})}
                Page.MODES -> {Header("Game modes"){page=Page.ADVENTURE};ModesPage(save,{page=Page.ENDLESS},{n->level=n;attempt++;page=Page.CHALLENGE_PLAY})}
                Page.ENDLESS -> {Header("Endless mode"){page=Page.MODES};EndlessPage(save)}
                Page.CHALLENGE_PLAY -> key(level,attempt){Play(level,save,{page=Page.MODES},{attempt++},{page=Page.MODES},{},{},challenge=true)}
                Page.STORY -> {Header("Story"){page=Page.ADVENTURE};StoryPage(save,{open(save.resume())},{page=Page.ACHIEVEMENTS})}
                Page.LEVELS -> { Header("Choose a door"){page=Page.HOME};LText("CHAPTERS 01–05  /  THINK DIFFERENT",color=Teal,fontWeight=FontWeight.Bold,fontSize=12.sp);Spacer(Modifier.height(9.dp));LText("${save.done.size} of ${Levels.all.size} doors completed",color=Muted);if(save.devMode)LText("DEV MODE • All doors available",color=Teal,fontWeight=FontWeight.Bold,fontSize=12.sp);Spacer(Modifier.height(18.dp));LazyVerticalGrid(columns=GridCells.Fixed(4),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                    for(ch in 0..4){item(span={GridItemSpan(maxLineSpan)}){LText(AdventureRules.worlds[ch],fontWeight=FontWeight.Black,fontSize=17.sp,color=Ink,modifier=Modifier.padding(top=10.dp,bottom=3.dp))};items(((ch*20+1)..(ch*20+20)).toList()){n->val available=n<=Levels.all.size&&save.unlocked(n);val done=n in save.done
                        Surface(shape=RoundedCornerShape(14.dp),color=if(done)Color(0xFFFFDEA0) else if(available)White else Color(0xFFE8D3B7),modifier=Modifier.aspectRatio(.82f).clickable(enabled=available){open(n)}){Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){DoorTileIcon(done,available,Modifier.fillMaxWidth(.8f).height(54.dp),handle=n !in setOf(4,9,60),world=ch);LText("%02d".format(n),fontWeight=FontWeight.Bold,color=if(done||available)Ink else Muted);if(n in AdventureRules.bosses)LText("BOSS",fontSize=9.sp,color=Teal);if(n%10==0)LText("✉",fontSize=12.sp,color=Teal)}}
                    }}
                }}
                Page.PLAY -> key(level,attempt){ Play(level,save,{page=Page.LEVELS},{attempt++},{if(level<Levels.all.size)open(level+1)else page=if(ArchitectStory.complete(save.done))Page.STORY else Page.ACHIEVEMENTS},{page=Page.SHOP},{page=Page.STORY}) }
                Page.ACHIEVEMENTS -> { Header("Awards"){page=Page.HOME};Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){LText("Small victories. Big brain energy.",color=Muted);Spacer(Modifier.height(15.dp));Achievement("First step","Open your first door",save.done.isNotEmpty());Achievement("Halfway there","Open 10 doors",save.done.size>=10);Achievement("Door master","Open all 100 doors",save.done.size>=100);Achievement("Architect’s secret","Find all ten letter fragments",ArchitectStory.complete(save.done));StoryEntry(save){page=Page.STORY};Achievement("Independent thinker","Solve 5 doors without hints",save.noHints.size>=5);Achievement("Speedster","Solve a door in under 3 seconds",save.bestMs<3000L);AdventureStats(save);ShareProgress(save) } }
                Page.SETTINGS -> { Header("Settings"){page=Page.HOME};Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){
                    LText("About",fontSize=24.sp,fontWeight=FontWeight.Black);LText("100 Doors: Think Different",fontSize=19.sp,fontWeight=FontWeight.Bold);LText("Version 0.12.5 • Kutija",color=Muted);Spacer(Modifier.height(12.dp));LText("A playful offline puzzle game. No lives, no energy, no account.");TextButton(onClick={external(ctx,"mailto:t.davor@gmail.com")}){LText("Contact: t.davor@gmail.com")}
                    OutlinedButton(onClick={external(ctx,"https://buymeacoffee.com/wjkrddbhyx")},modifier=Modifier.fillMaxWidth()){LText("☕ Buy me a coffee")}
                    GameUpdateSettings(updater)
                    MicrophoneSettings(microphoneSetup)
                    BackupControls(save)
                    Spacer(Modifier.height(12.dp));Surface(shape=RoundedCornerShape(14.dp),color=White,modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){LText("Background music",fontWeight=FontWeight.Bold);LText("Soft instrumental soundtrack",fontSize=13.sp,color=Muted)};Switch(checked=save.musicEnabled,onCheckedChange={save.setMusic(it)})}}
                    Spacer(Modifier.height(10.dp));Surface(shape=RoundedCornerShape(14.dp),color=White,modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){LText("Sound effects",fontWeight=FontWeight.Bold);LText("Coin and door sounds",fontSize=13.sp,color=Muted)};Switch(checked=save.effectsEnabled,onCheckedChange={save.chooseEffects(it)})}}
                    Spacer(Modifier.height(12.dp));OutlinedButton(onClick={page=Page.SHOP},modifier=Modifier.fillMaxWidth()){LText("Coin shop • ${save.coins} coins")}
                    if(save.devAvailable){Spacer(Modifier.height(12.dp));Surface(shape=RoundedCornerShape(14.dp),color=Color(0xFFFFE6B1),modifier=Modifier.fillMaxWidth()){
                        Column(Modifier.padding(12.dp)){Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){LText("Developer Mode",fontWeight=FontWeight.Bold);LText("All doors unlocked • free hints",fontSize=13.sp,color=Muted)};Switch(checked=save.devMode,onCheckedChange={save.setDeveloperMode(it)})};LText("Debug builds only. Play any door in any order. Test attempts do not change normal progress, achievements or coins. Free hints are temporary.",fontSize=12.sp,color=Muted)}
                    }}
                    OutlinedButton(onClick={reset=true},modifier=Modifier.fillMaxWidth()){LText("Reset progress")};Spacer(Modifier.height(12.dp));LText(if(save.swedish)"Språk" else "Language",fontWeight=FontWeight.Bold);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(selected=!save.swedish,onClick={save.chooseLanguage(false)},label={LText("English")},modifier=Modifier.weight(1f));FilterChip(selected=save.swedish,onClick={save.chooseLanguage(true)},label={LText("Svenska")},modifier=Modifier.weight(1f))}
                    if(reset)AlertDialog(onDismissRequest={reset=false},title={LText("Reset everything?")},text={LText(if(save.swedish)"Alla framsteg, ledtrådar, mynt och bonusar återställs. Du börjar med 10 mynt." else "All progress, hints, coins and bonus claims will be reset. You start with 10 coins.")},confirmButton={TextButton(onClick={save.reset();reset=false}){LText("Reset")}},dismissButton={TextButton(onClick={reset=false}){LText("Cancel")}}) }}
                Page.SHOP -> { Header("Coin shop"){page=Page.HOME};Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){Row(verticalAlignment=Alignment.CenterVertically){GoldCoinIcon(Modifier.size(37.dp));Spacer(Modifier.width(8.dp));LText("Your balance: ${save.coins} coins",fontSize=24.sp,fontWeight=FontWeight.Bold)};LText("Earn one coin for each new door and five for each boss door. Hints cost 2, 3 and 5 coins.",color=Muted);LText("Solve costs 15 coins minus hints already purchased for that door.",color=Muted);Spacer(Modifier.height(16.dp));listOf("10 coins — $1.99","40 coins — $4.99").forEach{item->Surface(shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth().padding(bottom=12.dp)){Column(Modifier.padding(16.dp)){LText(item,fontSize=20.sp,fontWeight=FontWeight.Bold);LText("Planned price • purchases not available in this test build",color=Muted);Button(onClick={},enabled=false,modifier=Modifier.fillMaxWidth()){LText("Coming soon")}}}};LText("No real payments are collected in this version. All doors can be solved without hints.");RewardedAdsEntry(save) } }

            }
        }
    }
    if(ready){
        if(microphoneSetup.prompt)MicrophoneIntroduction(microphoneSetup)
        else if(!microphoneSetup.requesting)GameUpdateDialogs(updater)
    }
}
private fun external(ctx:Context,url:String){try{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(e:Exception){Toast.makeText(ctx,"No app can open this link",Toast.LENGTH_SHORT).show()}}
@Composable private fun Header(title:String,back:()->Unit){Row(Modifier.fillMaxWidth().padding(bottom=18.dp),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=back){LText("‹  Back")};LText(title,fontSize=21.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f),textAlign=TextAlign.End)}}
@Composable private fun Home(done:Int,coins:Int,play:()->Unit,levels:()->Unit,achieve:()->Unit,settings:()->Unit,shop:()->Unit,adventure:()->Unit){
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){TextButton(onClick=settings){LText("Settings ⚙")};CoinPill(coins,shop)}
        Spacer(Modifier.weight(.24f));LText("100",fontSize=76.sp,fontWeight=FontWeight.Black,color=Color(0xFFB36B17),lineHeight=76.sp);LText("DOORS",fontSize=43.sp,fontWeight=FontWeight.Black,color=Ink,letterSpacing=3.sp);LText("THINK DIFFERENT",fontWeight=FontWeight.Bold,letterSpacing=2.sp,color=Teal,fontSize=13.sp)
        Spacer(Modifier.height(12.dp));DoorScene(solved=false,hasKey=false,modifier=Modifier.fillMaxWidth().weight(1.6f))
        Spacer(Modifier.height(20.dp));LText("The obvious answer is rarely the answer.",color=Muted,textAlign=TextAlign.Center);Spacer(Modifier.weight(.5f));LText("$done / ${Levels.all.size} doors completed",color=Teal,fontWeight=FontWeight.Bold,fontSize=13.sp);LinearProgressIndicator(progress={done/Levels.all.size.toFloat()},modifier=Modifier.fillMaxWidth().padding(top=8.dp,bottom=20.dp));Button(onClick=play,modifier=Modifier.fillMaxWidth().height(55.dp),shape=RoundedCornerShape(16.dp)){LText(if(done==0)"START PLAYING  →" else "CONTINUE  →",fontWeight=FontWeight.Black,fontSize=16.sp)};Spacer(Modifier.height(9.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){OutlinedButton(onClick=levels,modifier=Modifier.weight(1f)){LText("All doors",fontSize=13.sp,maxLines=1)};OutlinedButton(onClick=achieve,modifier=Modifier.weight(1f)){LText("Awards",fontSize=13.sp,maxLines=1)}};Spacer(Modifier.height(6.dp));FilledTonalButton(onClick=adventure,modifier=Modifier.fillMaxWidth()){LText("Adventure · Daily door & rewards",maxLines=1,fontSize=13.sp)}
    }
}
@Composable private fun Achievement(title:String,desc:String,earned:Boolean){Surface(shape=RoundedCornerShape(15.dp),color=White,modifier=Modifier.fillMaxWidth().padding(bottom=9.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(43.dp).background(if(earned)Gold else Cream,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){LText(if(earned)"★" else "☆",fontSize=24.sp,color=Ink)};Column(Modifier.weight(1f).padding(start=12.dp)){LText(title,fontWeight=FontWeight.Bold);LText(desc,color=Muted,fontSize=12.sp)};LText(if(earned)"✓" else "—",color=Teal,fontWeight=FontWeight.Bold)}}}
@Composable private fun Play(n:Int,save:Save,back:()->Unit,retry:()->Unit,next:()->Unit,shop:()->Unit,story:()->Unit,challenge:Boolean=false){
    val puzzle=remember{Puzzle(n)};val data=remember(n,save.swedish){localizedLevel(n,save.swedish)};val beforeStory=remember{save.done.toSet()};val newLetter=if(save.devMode||challenge)null else ArchitectStory.newlyUnlocked(beforeStory,save.done).lastOrNull();var hintStage by remember{mutableIntStateOf(0)}
    var solved by remember{mutableStateOf(false)};var showHint by remember{mutableStateOf(false)};var hintCount by remember{mutableIntStateOf(save.hints[n]?:0)};var showCoins by remember{mutableStateOf(false)};val firstSolve=remember{n !in save.done};val rewardAmount=AdventureRules.reward(n,firstSolve);var showSolve by remember{mutableStateOf(false)};var assistedSolve by remember{mutableStateOf(false)};var paidSolve by remember{mutableIntStateOf(0)};var solveError by remember{mutableStateOf(false)}
    fun revealHint():Boolean {if(hintCount>=3)return true;if(save.devMode){hintCount++;return true};if(save.buyHint(n)){hintCount=save.hints[n]?:hintCount;return true};return false}
    val started=remember{android.os.SystemClock.elapsedRealtime()}
    var recorded by remember{mutableStateOf(false)}
    DisposableEffect(n){onDispose{if(!recorded&&!challenge){recorded=true;save.recordPlay(android.os.SystemClock.elapsedRealtime()-started)}}}
    var reward by remember{mutableStateOf(false)};var flight by remember{mutableFloatStateOf(1f)};var victoryReady by remember{mutableStateOf(false)}
    var rootPos by remember{mutableStateOf(Offset.Zero)};var source by remember{mutableStateOf(Offset.Zero)};var destination by remember{mutableStateOf(Offset.Zero)}
    LaunchedEffect(solved){if(solved){
        val duration=if(reward)1450L else 400L
        val startFrame=withFrameNanos{it}
        var elapsed=0L
        while(elapsed<duration){elapsed=withFrameNanos{((it-startFrame)/1_000_000L).coerceAtMost(duration)};if(reward)flight=((elapsed-250L)/1200f).coerceIn(0f,1f)}
        if(save.effectsEnabled){val tone=runCatching{ToneGenerator(AudioManager.STREAM_MUSIC,28)}.getOrNull();if(tone!=null)try{tone.startTone(if(reward)ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP,120);delay(140)}finally{tone.release()}}
        victoryReady=true
    }}
    fun complete(){if(!solved){if(challenge){save.finishChallenge(n);solved=true;return};reward=firstSolve&&!save.devMode;flight=if(reward)0f else 1f;save.win(n,hintCount,android.os.SystemClock.elapsedRealtime()-started);if(!recorded){recorded=true;save.recordPlay(android.os.SystemClock.elapsedRealtime()-started)};solved=true}}
    Box(Modifier.fillMaxSize().onGloballyPositioned{rootPos=it.positionInRoot()}){
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=back,enabled=!solved){LText("‹ Doors")};Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){LText(if(challenge)tr("Challenge mode")+" %02d".format(n) else "DOOR %02d".format(n),fontWeight=FontWeight.Black,fontSize=19.sp);LText(AdventureRules.worlds[AdventureRules.world(n)],fontSize=10.sp,color=Muted,maxLines=1)};if(!challenge)CoinPill(if(reward&&flight<1f)save.coins-rewardAmount else save.coins,{if(!solved)shop()},modifier=Modifier.onGloballyPositioned{destination=it.positionInRoot()+Offset(it.size.width*.25f,it.size.height*.5f)},highlight=reward&&flight>.82f)}
        LinearProgressIndicator(progress={n/Levels.all.size.toFloat()},modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(10.dp));if(MasterRules.steps(n).isEmpty())LText(data.clue,fontSize=20.sp,fontWeight=FontWeight.Black,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().weight(1f).onGloballyPositioned{if(MasterRules.steps(n).isEmpty()){val scale=minOf(it.size.width/360f,it.size.height/440f);source=it.positionInRoot()+Offset(it.size.width*.5f,(it.size.height-440*scale)/2+182*scale)}}){
        if(MasterRules.steps(n).isNotEmpty()) MasterRoom(n,Modifier.fillMaxSize(),solved,onDoorCenter={source=it}){answer->val before=puzzle.masterStage;if(puzzle.act(Action.MASTER,answer))complete();hintStage=puzzle.masterStage;puzzle.masterStage>before} else if(n>=61) MindRoom(n,Modifier.fillMaxSize(),solved){answer->if(puzzle.act(Action.MIND,answer)){complete();true}else false} else if(n>=41) DeviceRoom(n,Modifier.fillMaxSize(),solved){if(puzzle.act(Action.DEVICE))complete()} else AndroidView(factory={if(n<=20) PuzzleRoom(it,puzzle,::complete) else PhysicalRoom(it,puzzle,::complete)},modifier=Modifier.fillMaxSize(),update={it.invalidate()})
        if(!challenge&&n in AdventureRules.hiddenDoors&&n !in save.found&&!save.devMode&&!solved)HiddenTreasure(Modifier.align(Alignment.TopEnd).padding(5.dp)){save.findCoin(n)}
        }
        Row(Modifier.fillMaxWidth().padding(top=9.dp),verticalAlignment=Alignment.CenterVertically){if(!challenge){OutlinedButton(onClick={if(hintCount>0){showHint=true}else if(revealHint()){showHint=true}else showCoins=true},enabled=!solved,contentPadding=PaddingValues(horizontal=10.dp,vertical=6.dp)){LText(if(hintCount==0)if(save.devMode)"✦ Hint · FREE" else "✦ Hint · ${CoinRules.hintCost(1)}" else "✦ Hints $hintCount/3",fontSize=13.sp,maxLines=1)};Spacer(Modifier.width(4.dp));OutlinedButton(onClick={showSolve=true},enabled=!solved,contentPadding=PaddingValues(horizontal=10.dp,vertical=6.dp)){LText(if(save.solveCost(n)==0)"Solve · FREE" else "Solve · ${save.solveCost(n)}",fontSize=13.sp,maxLines=1)}}else LText("No hints or Solve in Challenge mode.",fontSize=12.sp,color=Muted,modifier=Modifier.weight(1f));Spacer(Modifier.weight(1f));TextButton(onClick=retry,enabled=!solved,contentPadding=PaddingValues(horizontal=6.dp,vertical=4.dp)){LText("↻ Reset",fontSize=12.sp,maxLines=1)}}
    }
    if(reward&&flight<1f)RewardFlight(flight,source-rootPos,destination-rootPos,Modifier.matchParentSize())
    }
    if(showSolve&&!solved){
        val cost=save.solveCost(n)
        val enough=save.coins>=cost
        AlertDialog(onDismissRequest={showSolve=false},title={LText("Solve this door?")},text={Column{
            LText(if(cost==0)"Open this door for free." else "Open this door for $cost coins.")
            if(!save.devMode&&n !in save.done)LText("Hints already purchased are deducted from the Solve price.",color=Muted,fontSize=13.sp)
            LText("The next door unlocks, but no coin reward, hint-free award or speed record is earned.",modifier=Modifier.padding(top=8.dp))
            LText("Balance: ${save.coins} coins",color=Muted,modifier=Modifier.padding(top=8.dp))
            if(!enough)LText("Not enough coins",color=Color(0xFFB63D45))
        }},confirmButton={TextButton(onClick={
            showSolve=false
            if(!enough)shop()
            else if(save.solveDoor(n)){paidSolve=cost;assistedSolve=true;puzzle.skip();solved=true;showHint=false;showCoins=false}
            else solveError=true
        }){LText(if(!enough)"Coin shop" else if(cost==0)"Solve · FREE" else "Solve · $cost")}},dismissButton={TextButton(onClick={showSolve=false}){LText("Cancel")}})
    }
    if(solveError)AlertDialog(onDismissRequest={solveError=false},title={LText("Could not open door")},text={LText("Your progress could not be saved. Try again.")},confirmButton={TextButton(onClick={solveError=false}){LText("OK")}})
    if(showHint&&!solved){val hints=remember(n,hintStage,save.swedish){StageHints.forStage(n,hintStage,save.swedish)};AlertDialog(onDismissRequest={showHint=false},title={LText("Hint $hintCount / 3")},text={Column(Modifier.verticalScroll(rememberScrollState())){hints.take(hintCount).forEachIndexed{i,h->LText("${i+1}. $h",modifier=Modifier.padding(bottom=8.dp))};LText("Balance: ${save.coins} coins",color=Muted)}},confirmButton={TextButton(onClick={if(hintCount<3){if(!revealHint()){showHint=false;showCoins=true}}else showHint=false}){LText(if(hintCount<3)if(save.devMode)"Next hint · FREE" else "Next hint · ${CoinRules.hintCost(hintCount+1)} coins" else "Close")}},dismissButton={TextButton(onClick={showHint=false}){LText("Back to door")}})}
    if(showCoins)AlertDialog(onDismissRequest={showCoins=false},title={LText("Not enough coins")},text={LText("The next hint costs ${CoinRules.hintCost(hintCount+1)} coins. You have ${save.coins}. Try this puzzle without a hint or revisit the coin shop.")},confirmButton={TextButton(onClick={showCoins=false;shop()}){LText("Coin shop")}},dismissButton={TextButton(onClick={showCoins=false}){LText("Keep trying")}})
    if(solved&&victoryReady){Dialog(onDismissRequest={},properties=DialogProperties(dismissOnBackPress=false,dismissOnClickOutside=false)){Surface(color=White,shape=RoundedCornerShape(24.dp)){Column(Modifier.heightIn(max=550.dp).verticalScroll(rememberScrollState()).padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){LText("✦",fontSize=52.sp,color=Teal);LText(if(challenge)"Challenge complete!" else if(n==100&&!save.devMode&&save.done.size==100)"ALL DOORS OPEN!" else "DOOR OPEN!",fontSize=27.sp,fontWeight=FontWeight.Black);Spacer(Modifier.height(8.dp));LText(if(assistedSolve)"Opened with Solve." else data.win,textAlign=TextAlign.Center,color=Muted);LText(if(challenge)"Challenge solved without hints or Solve." else if(save.devMode)"DEV TEST • No progress or coins changed" else if(assistedSolve)if(paidSolve>0)"−$paidSolve coins • no reward" else "Opened • no reward" else if(firstSolve)if(save.swedish)"+$rewardAmount mynt • ${save.coins} totalt" else "+$rewardAmount coins • ${save.coins} total" else "Already completed • no extra coin",color=Teal,fontWeight=FontWeight.Bold);if(newLetter!=null){Spacer(Modifier.height(10.dp));StoryMilestone(newLetter,save.swedish,story)};Spacer(Modifier.height(17.dp));Button(onClick=next,modifier=Modifier.fillMaxWidth()){LText(if(challenge)"Game modes" else if(n==100&&ArchitectStory.complete(save.done))"Read final letter" else if(n==100)"View awards" else "Next door  →")};TextButton(onClick=back){LText(if(challenge)"Game modes" else "All doors")}}}}}
}
