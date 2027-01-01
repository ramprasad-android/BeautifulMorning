package com.ramprasad.core.ads

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.ump.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/** Fixed-size AdMob banner with UMP consent. The host owns placement and the unit ID. */
@Composable
fun AdMobBanner(activity: Activity, unitId: String, modifier: Modifier = Modifier) {
    if (unitId.isBlank() || androidx.compose.ui.platform.LocalInspectionMode.current) return
    val scope = rememberCoroutineScope()
    val consent = remember(activity) { UserMessagingPlatform.getConsentInformation(activity) }
    var request by remember { mutableStateOf(false) }
    var choices by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    fun refresh() {
        choices =
            consent.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        request = consent.canRequestAds()
    }
    LaunchedEffect(activity) {
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                if (scope.isActive && !activity.isDestroyed && !activity.isFinishing)
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { refresh() }
            },
            { refresh() },
        )
    }
    LaunchedEffect(request) {
        if (request) {
            withContext(Dispatchers.IO) { MobileAds.initialize(activity.applicationContext) {} }
            ready = true
        }
    }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (choices)
            TextButton(
                onClick = {
                    request = false
                    UserMessagingPlatform.showPrivacyOptionsForm(activity) { refresh() }
                }
            ) {
                Text(stringResource(R.string.ads_privacy_choices))
            }
        if (request && ready)
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (maxWidth >= 320.dp)
                    key(unitId) {
                        AndroidView(
                            factory = { context ->
                                AdView(context).apply {
                                    adUnitId = unitId
                                    setAdSize(AdSize.BANNER)
                                    loadAd(AdRequest.Builder().build())
                                }
                            },
                            modifier = Modifier.size(320.dp, 52.dp),
                            onRelease = { it.destroy() },
                        )
                    }
            }
    }
}
