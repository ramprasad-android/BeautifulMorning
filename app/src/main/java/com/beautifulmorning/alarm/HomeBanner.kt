package com.beautifulmorning.alarm

import android.app.Activity
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.beautifulmorning.alarm.designsystem.MyCarBookSpacing
import com.ramprasad.core.ads.AdMobBanner

/** Home is the only ad placement. Remove the banner throughout every alarm session. */
@Composable
internal fun HomeBanner(activity: Activity, modifier: Modifier = Modifier) {
    val ringing by RingSession.active.collectAsState()
    val id = stringResource(R.string.home_banner_id)
    if (!ringing && id != "disabled") {
        AdMobBanner(activity, id, modifier.padding(top = MyCarBookSpacing.large))
    }
}
