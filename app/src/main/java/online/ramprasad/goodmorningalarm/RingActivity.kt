package online.ramprasad.goodmorningalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import online.ramprasad.goodmorningalarm.designsystem.MorningStyle
import online.ramprasad.goodmorningalarm.ring.RingScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RingActivity : ComponentActivity() {
    private var registered = false
    private var preview = false
    private val ended =
        object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preview = intent.getBooleanExtra("preview", false)
        if (!preview && !RingSession.active.value) {
            finish()
            return
        }
        if (!preview) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= 33)
            registerReceiver(
                ended,
                IntentFilter(RingService.RING_ENDED),
                Context.RECEIVER_NOT_EXPORTED,
            )
        else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(ended, IntentFilter(RingService.RING_ENDED))
        }
        registered = true
        setContent {
            MorningStyle {
                RingScreen(
                    onDismiss = { action(RingService.STOP) },
                    onSnooze = { action(RingService.SNOOZE) },
                )
            }
        }
    }

    private fun action(value: String) {
        if (preview) finish()
        else startService(Intent(this, RingService::class.java).setAction(value))
    }

    override fun onDestroy() {
        if (registered) unregisterReceiver(ended)
        super.onDestroy()
    }
}
