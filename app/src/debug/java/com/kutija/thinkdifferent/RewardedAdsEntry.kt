package com.kutija.thinkdifferent

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.time.LocalDate

// Only Google's demo IDs are used in debug; real ads are never shown in these builds.
private const val TEST_REWARDED="ca-app-pub-3940256099942544/5224354917"
private object AdsInit { var initialized=false }
@Composable internal fun RewardedAdsEntry(save:Save){
    val context=LocalContext.current
    val activity=context as? Activity
    val consent=remember(context){UserMessagingPlatform.getConsentInformation(context)}
    var ad by remember{mutableStateOf<RewardedAd?>(null)}
    var busy by remember{mutableStateOf(false)}
    var message by remember{mutableStateOf("")}
    var privacyRequired by remember{mutableStateOf(false)}
    var alive by remember{mutableStateOf(true)}
    DisposableEffect(Unit){alive=true;onDispose{alive=false;ad=null}}
    fun bi(en:String,sv:String)=if(GameLanguage.swedish)sv else en
    fun finish(text:String){if(alive){busy=false;message=text}}
    fun load(){
        if(activity==null||!alive||!consent.canRequestAds()){finish(bi("Ads unavailable or consent not granted.","Reklam är inte tillgänglig eller samtycke saknas."));return}
        fun request(){
            if(!alive||activity.isFinishing||activity.isDestroyed)return
            RewardedAd.load(activity,TEST_REWARDED,AdRequest.Builder().build(),object:RewardedAdLoadCallback(){
                override fun onAdLoaded(value:RewardedAd){if(alive){ad=value;busy=false;message=bi("Test ad ready. Choose Watch to continue.","Testannonsen är klar. Välj Visa för att fortsätta.")}}
                override fun onAdFailedToLoad(error:LoadAdError){finish(bi("No test ad available. Try again later.","Ingen testannons tillgänglig. Försök igen senare."))}
            })
        }
        if(AdsInit.initialized)request()
        else Thread{MobileAds.initialize(activity.applicationContext){activity.runOnUiThread{AdsInit.initialized=true;request()}}}.start()
    }
    fun prepare(){
        if(activity==null||busy||save.adRemaining(LocalDate.now())==0)return
        busy=true;ad=null;message=bi("Checking privacy choices…","Kontrollerar integritetsval…")
        consent.requestConsentInfoUpdate(activity,ConsentRequestParameters.Builder().build(),{
            privacyRequired=consent.privacyOptionsRequirementStatus==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity){
                privacyRequired=consent.privacyOptionsRequirementStatus==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                if(consent.canRequestAds())load() else finish(bi("Ads not available with the current privacy choice.","Reklam är inte tillgänglig med det aktuella integritetsvalet."))
            }
        },{if(consent.canRequestAds())load() else finish(bi("Could not check consent. No ad requested.","Kunde inte kontrollera samtycke. Ingen annons begärdes."))})
    }
    fun show(){
        val item=ad?:return
        if(activity==null||busy||!consent.canRequestAds()||save.adRemaining(LocalDate.now())==0)return
        ad=null;busy=true;var earned=false
        item.fullScreenContentCallback=object:FullScreenContentCallback(){
            override fun onAdDismissedFullScreenContent(){finish(if(earned)bi("Reward collected: +2 coins","Belöning hämtad: +2 mynt") else bi("No reward earned.","Ingen belöning intjänad."))}
            override fun onAdFailedToShowFullScreenContent(error:AdError){finish(bi("Could not show test ad.","Kunde inte visa testannonsen."))}
        }
        item.show(activity){if(!earned)earned=save.grantTestAdReward(LocalDate.now())}
    }
    Spacer(Modifier.height(12.dp))
    LText(bi("Optional rewarded ads · TEST","Frivillig belöningsreklam · TEST"),fontSize=19.sp)
    LText(bi("Watch a Google test ad to earn 2 coins. Maximum 3 per day. No real ads or ad revenue.","Se en Google-testannons för att få 2 mynt. Högst 3 per dag. Ingen riktig reklam eller annonsintäkt."),fontSize=13.sp)
    LText(bi("Remaining today: ","Kvar idag: ")+save.adRemaining(LocalDate.now()),fontSize=12.sp)
    Button(onClick={if(ad==null)prepare()else show()},enabled=activity!=null&&!busy&&save.adRemaining(LocalDate.now())>0,modifier=Modifier.fillMaxWidth()){
        LText(if(ad==null)bi("Load test ad","Ladda testannons") else bi("Watch test ad · +2 coins","Visa testannons · +2 mynt"))
    }
    if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
    if(message.isNotEmpty())LText(message,fontSize=12.sp)
    if(privacyRequired&&activity!=null)TextButton(onClick={ad=null;UserMessagingPlatform.showPrivacyOptionsForm(activity){if(it!=null)message=bi("Privacy options unavailable.","Integritetsvalen är inte tillgängliga.")}},enabled=!busy){LText(bi("Privacy options","Integritetsval"))}
}
