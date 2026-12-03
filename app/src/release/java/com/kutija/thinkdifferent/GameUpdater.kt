package com.kutija.thinkdifferent

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

// Store builds must use the store's update mechanism, never the GitHub APK installer.
class GameUpdater
@Composable fun rememberGameUpdater()=GameUpdater()
@Composable fun GameUpdateSettings(updater:GameUpdater){LText("Updates are managed by Google Play.",fontSize=12.sp)}
@Composable fun GameUpdateDialogs(updater:GameUpdater){}
