package online.ramprasad.goodmorningalarm

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.ramprasad.core.sensors.StepTracker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import online.ramprasad.goodmorningalarm.designsystem.MorningStyle
import online.ramprasad.goodmorningalarm.home.HomeScreen
import online.ramprasad.goodmorningalarm.home.HomeViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val model by viewModels<HomeViewModel>()
    /** Persist the picker URI, leaving the system default dynamic. */
    private val picker =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                @Suppress("DEPRECATION")
                val uri =
                    result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                if (uri != null && RingtoneManager.isDefault(uri)) model.setTone(null, null)
                else if (uri != null)
                    lifecycleScope.launch {
                        val name =
                            withContext(Dispatchers.IO) {
                                runCatching {
                                        RingtoneManager.getRingtone(this@MainActivity, uri)
                                            ?.getTitle(this@MainActivity)
                                    }
                                    .getOrNull()
                            }
                        if (name != null) model.setTone(uri.toString(), name)
                        else
                            Toast.makeText(
                                    this@MainActivity,
                                    R.string.tone_unavailable,
                                    Toast.LENGTH_LONG,
                                )
                                .show()
                    }
            }
        }

    private fun pickTone() {
        val request =
            Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, DEFAULT_ALARM_ALERT_URI)
                .putExtra(
                    RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                    model.uiState.value.alarm.tone?.toUri() ?: DEFAULT_ALARM_ALERT_URI,
                )
        try {
            picker.launch(request)
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(this, R.string.tone_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private val movementRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            model.setWalk(granted)
            if (!granted) Toast.makeText(this, R.string.motion_denied, Toast.LENGTH_LONG).show()
        }

    /** Request physical activity access only after explicit opt-in. */
    private fun toggleWalking(enabled: Boolean) {
        when {
            !enabled -> model.setWalk(false)
            !StepTracker.available(this) ->
                Toast.makeText(this, R.string.no_sensor, Toast.LENGTH_LONG).show()
            Build.VERSION.SDK_INT >= 29 && !StepTracker.allowed(this) ->
                movementRequest.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            else -> model.setWalk(true)
        }
    }

    private val notificationRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { model.refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MorningStyle {
                HomeScreen(
                    onExact = {
                        if (Build.VERSION.SDK_INT >= 31) {
                            openSettings(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        }
                    },
                    onNotifications = ::requestNotifications,
                    onFullScreen = {
                        if (Build.VERSION.SDK_INT >= 34) {
                            openSettings(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
                        }
                    },
                    onPreview = {
                        startActivity(
                            Intent(this, RingActivity::class.java).putExtra("preview", true)
                        )
                    },
                    onError = ::showError,
                    onTone = ::pickTone,
                    onWalk = ::toggleWalking,
                    banner = {
                        PrivacyNotice()
                        HomeBanner(this@MainActivity)
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        model.refresh()
        if (model.uiState.value.alarm.walk && !StepTracker.allowed(this)) model.setWalk(false)
    }

    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action, "package:$packageName".toUri()))
        } catch (_: android.content.ActivityNotFoundException) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
            )
        }
    }

    private fun requestNotifications() {
        if (
            Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
        ) {
            notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            )
        }
    }

    private fun showError(error: ScheduleError) {
        val message =
            when (error) {
                ScheduleError.EXACT -> R.string.exact_required
                ScheduleError.NOTIFICATIONS -> R.string.notifications_required
                ScheduleError.FAILED -> R.string.failed
            }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        if (error == ScheduleError.NOTIFICATIONS && Build.VERSION.SDK_INT >= 33) {
            notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
