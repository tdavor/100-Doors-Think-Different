package com.kutija.thinkdifferent
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Production ads stay off until the publisher supplies the app and rewarded unit IDs,
 * configures consent, and tests the actual SDK. Never simulate a paid reward. */
@Composable internal fun RewardedAdsEntry(save:Save){
    LText(if(GameLanguage.swedish)"Frivillig belöningsreklam" else "Optional rewarded ads")
    OutlinedButton(onClick={},enabled=false,modifier=Modifier.fillMaxWidth()){
        LText(if(GameLanguage.swedish)"Reklam inte aktiverad" else "Ads not enabled")
    }
    LText(if(GameLanguage.swedish)"Inga obligatoriska annonser. Belöningsreklam aktiveras först när AdMob har konfigurerats." else "No mandatory ads. Rewarded ads will be enabled only after AdMob is configured.")
}
