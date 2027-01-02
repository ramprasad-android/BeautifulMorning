package online.ramprasad.goodmorningalarm

import android.app.*
import android.content.*
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import com.ramprasad.core.sensors.StepTracker
import java.time.ZonedDateTime

object AlarmEngine : AlarmScheduler {
    private const val MAIN = 11
    private const val SNOOZE = 12

    private fun manager(c: Context) = c.getSystemService(AlarmManager::class.java)

    override fun permitted(c: Context) =
        Build.VERSION.SDK_INT < 31 || manager(c).canScheduleExactAlarms()

    fun nextAt(s: AlarmState, now: ZonedDateTime = ZonedDateTime.now()): Long =
        AlarmTimes.nextAt(s.hour, s.minute, now)

    private fun pending(c: Context, code: Int): PendingIntent =
        PendingIntent.getBroadcast(
            c,
            code,
            Intent(c, AlarmReceiver::class.java).putExtra("snooze", code == SNOOZE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun schedule(c: Context, whenAt: Long, code: Int) {
        val show =
            PendingIntent.getActivity(
                c,
                20,
                Intent(c, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        manager(c).setAlarmClock(AlarmManager.AlarmClockInfo(whenAt, show), pending(c, code))
    }

    override fun configure(c: Context, s: AlarmState): Boolean {
        if (s.enabled && !permitted(c)) return false
        manager(c).cancel(pending(c, MAIN))
        manager(c).cancel(pending(c, SNOOZE))
        val updated = s.copy(snoozeUntil = 0, scheduledAt = if (s.enabled) nextAt(s) else 0)
        return try {
            if (updated.enabled) schedule(c, updated.scheduledAt, MAIN)
            AlarmStore.write(c, updated)
            true
        } catch (_: SecurityException) {
            AlarmStore.write(c, updated.copy(enabled = false, scheduledAt = 0))
            false
        }
    }

    fun fired(c: Context, isSnooze: Boolean): Boolean {
        val s = AlarmStore.read(c)
        if (isSnooze) {
            if (s.snoozeUntil == 0L) return false
            AlarmStore.write(c, s.copy(snoozeUntil = 0))
        } else {
            if (!s.enabled) return false
            val next = if (s.daily) nextAt(s, ZonedDateTime.now().plusSeconds(2)) else 0L
            val updated =
                s.copy(snoozes = 0, enabled = s.daily, scheduledAt = next, snoozeUntil = 0)
            manager(c).cancel(pending(c, SNOOZE))
            try {
                if (s.daily) schedule(c, next, MAIN)
            } catch (_: SecurityException) {
                // The current alarm still rings, but do not display a nonexistent next alarm.
                AlarmStore.write(c, updated.copy(enabled = false, scheduledAt = 0))
                return true
            }
            AlarmStore.write(c, updated)
        }
        return true
    }

    fun snooze(c: Context): Boolean {
        val alarm = AlarmStore.read(c)
        if (!permitted(c) || !WakeRules.canSnooze(alarm.snoozes)) return false
        val until = System.currentTimeMillis() + 5 * 60_000L
        return try {
            schedule(c, until, SNOOZE)
            AlarmStore.write(c, alarm.copy(snoozeUntil = until, snoozes = alarm.snoozes + 1))
            true
        } catch (_: SecurityException) {
            false
        }
    }

    override fun restore(c: Context) {
        val s = AlarmStore.read(c)
        if (!permitted(c)) return
        try {
            if (s.enabled) {
                val next =
                    if (!s.daily && s.scheduledAt > System.currentTimeMillis()) s.scheduledAt
                    else if (s.daily) nextAt(s) else 0L
                if (next > 0L) schedule(c, next, MAIN)
                AlarmStore.write(c, s.copy(enabled = next > 0L, scheduledAt = next))
            }
            if (s.snoozeUntil > System.currentTimeMillis()) schedule(c, s.snoozeUntil, SNOOZE)
            else if (s.snoozeUntil > 0)
                AlarmStore.write(c, AlarmStore.read(c).copy(snoozeUntil = 0))
        } catch (_: SecurityException) {}
    }
}

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        when (i.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" ->
                AlarmEngine.restore(c)
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (AlarmEngine.fired(c, i.getBooleanExtra("snooze", false))) {
            c.startForegroundService(Intent(c, RingService::class.java))
        }
    }
}

/** Owns playback, step tracking and all dismissal paths for one ringing session. */
class RingService : Service() {
    companion object {
        const val CHANNEL = "morning_alarm"
        const val ID = 71
        const val STOP = "stop"
        const val SNOOZE = "snooze"
        const val RING_ENDED = "online.ramprasad.goodmorningalarm.END"
    }

    private var active = false
    private var tracker: StepTracker? = null
    private var wake: PowerManager.WakeLock? = null
    private var player: MediaPlayer? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val timeout = Runnable { finishRing() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action != null) {
            if (!active) stopSelf()
            else
                when (intent.action) {
                    STOP -> if (WakeRules.canDismiss(RingSession.steps.value)) finishRing()
                    SNOOZE ->
                        if (AlarmEngine.snooze(this)) finishRing()
                        else
                            android.widget.Toast.makeText(
                                    this,
                                    R.string.snooze_failed,
                                    android.widget.Toast.LENGTH_LONG,
                                )
                                .show()
                }
            return START_NOT_STICKY
        }
        if (active) return START_NOT_STICKY
        active = true
        RingSession.setActive(true)
        if (AlarmStore.read(this).walk && StepTracker.allowed(this)) {
            tracker =
                StepTracker(this) { steps ->
                    if (active) {
                        RingSession.report(steps)
                        if (WakeRules.canDismiss(steps)) finishRing()
                        else
                            getSystemService(NotificationManager::class.java)
                                .notify(ID, notification())
                    }
                }
            if (tracker?.start() == true) RingSession.report(0)
        }
        startForeground(ID, notification())
        // Give the system full-screen intent priority before waking the display directly.
        handler.postDelayed({ if (active) wakeDisplay() }, 1200)
        playTone()
        handler.postDelayed(timeout, 10 * 60_000L)
        return START_NOT_STICKY
    }

    /** Bounded fallback for devices that leave the screen asleep after posting the alarm. */
    @Suppress("DEPRECATION")
    private fun wakeDisplay() {
        val power = getSystemService(PowerManager::class.java)
        if (power.isInteractive) return
        try {
            wake =
                power
                    .newWakeLock(
                        PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                        "GoodMorningAlarm:alarm",
                    )
                    .apply { acquire(15000L) }
        } catch (_: SecurityException) {
            /* Full-screen notification remains available. */
        }
    }

    private fun notification(): Notification {
        val steps = RingSession.steps.value
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                    CHANNEL,
                    getString(R.string.channel),
                    NotificationManager.IMPORTANCE_HIGH,
                )
                .apply {
                    description = getString(R.string.channel_description)
                    setSound(null, null)
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 200)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
        )
        val screen =
            PendingIntent.getActivity(
                this,
                31,
                Intent(this, RingActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        fun action(value: String, id: Int) =
            PendingIntent.getService(
                this,
                id,
                Intent(this, RingService::class.java).setAction(value),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val n =
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(getString(R.string.title))
                .setOnlyAlertOnce(true)
                .setContentText(
                    if (steps == null) getString(R.string.message)
                    else getString(R.string.walk_progress, steps, WakeRules.GOAL)
                )
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setContentIntent(screen)
                .setFullScreenIntent(screen, true)

        if (WakeRules.canSnooze(AlarmStore.read(this).snoozes))
            n.addAction(
                Notification.Action.Builder(null, getString(R.string.snooze), action(SNOOZE, 32))
                    .build()
            )
        if (steps == null)
            n.addAction(
                Notification.Action.Builder(null, getString(R.string.dismiss), action(STOP, 33))
                    .build()
            )
        return n.build()
    }

    /** Try the selected tone and fall back if it was removed or access expired. */
    private fun playTone() {
        val choices =
            listOfNotNull(
                    AlarmStore.read(this).tone?.let { android.net.Uri.parse(it) },
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                )
                .distinct()
                .iterator()
        fun next() {
            player?.release()
            player = null
            if (!choices.hasNext()) return
            val uri = choices.next()
            try {
                val p = MediaPlayer()
                player = p
                p.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                p.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK)
                p.setDataSource(this, uri)
                p.isLooping = true
                p.setOnErrorListener { failed, _, _ ->
                    if (player === failed) next()
                    true
                }
                p.setOnPreparedListener { if (player === it) it.start() }
                p.prepareAsync()
            } catch (_: Exception) {
                next()
            }
        }
        next()
    }

    private fun finishRing() {
        if (!active) return
        active = false
        tracker?.stop()
        sendBroadcast(Intent(RING_ENDED).setPackage(packageName))
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        active = false
        handler.removeCallbacksAndMessages(null)
        tracker?.stop()
        RingSession.setActive(false)
        RingSession.report(null)
        wake?.let { if (it.isHeld) it.release() }
        player?.release()
        player = null
        super.onDestroy()
    }
}
