package com.beautifulmorning.alarm

import android.app.*
import android.content.*
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import java.time.ZonedDateTime

data class AlarmState(
    val hour: Int = 6,
    val minute: Int = 30,
    val enabled: Boolean = false,
    val daily: Boolean = true,
    val theme: Int = 0,
    val snoozeUntil: Long = 0L,
    val scheduledAt: Long = 0L
)

object AlarmStore {
    private fun prefs(c: Context) = c.getSharedPreferences("morning", Context.MODE_PRIVATE)
    fun read(c: Context): AlarmState = prefs(c).run {
        AlarmState(getInt("hour",6), getInt("minute",30), getBoolean("enabled",false),
            getBoolean("daily",true), getInt("theme",0).coerceIn(0,2),
            getLong("snooze",0), getLong("scheduled",0))
    }
    fun write(c: Context, s: AlarmState) {
        prefs(c).edit().putInt("hour",s.hour).putInt("minute",s.minute)
            .putBoolean("enabled",s.enabled).putBoolean("daily",s.daily)
            .putInt("theme",s.theme).putLong("snooze",s.snoozeUntil)
            .putLong("scheduled",s.scheduledAt).commit()
    }
}

object AlarmEngine {
    private const val MAIN = 11
    private const val SNOOZE = 12
    private fun manager(c: Context) = c.getSystemService(AlarmManager::class.java)
    fun permitted(c: Context) = Build.VERSION.SDK_INT < 31 || manager(c).canScheduleExactAlarms()
    fun nextAt(s: AlarmState, now: ZonedDateTime = ZonedDateTime.now()): Long =
        AlarmTimes.nextAt(s.hour,s.minute,now)
    private fun pending(c: Context, code: Int): PendingIntent =
        PendingIntent.getBroadcast(c,code,Intent(c,AlarmReceiver::class.java).putExtra("snooze",code==SNOOZE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun schedule(c: Context, whenAt: Long, code: Int) {
        val show = PendingIntent.getActivity(c,20,Intent(c,MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        manager(c).setAlarmClock(AlarmManager.AlarmClockInfo(whenAt,show),pending(c,code))
    }
    fun configure(c: Context, s: AlarmState): Boolean {
        if (s.enabled && !permitted(c)) return false
        manager(c).cancel(pending(c,MAIN))
        manager(c).cancel(pending(c,SNOOZE))
        val updated = s.copy(snoozeUntil=0,scheduledAt=if(s.enabled) nextAt(s) else 0)
        return try {
            if(updated.enabled) schedule(c,updated.scheduledAt,MAIN)
            AlarmStore.write(c,updated)
            true
        } catch (_: SecurityException) {
            AlarmStore.write(c,updated.copy(enabled=false,scheduledAt=0))
            false
        }
    }
    fun fired(c: Context, isSnooze: Boolean): Boolean {
        val s = AlarmStore.read(c)
        if (isSnooze) {
            if(s.snoozeUntil == 0L) return false
            AlarmStore.write(c,s.copy(snoozeUntil=0))
        } else {
            if(!s.enabled) return false
            val next = if(s.daily) nextAt(s,ZonedDateTime.now().plusSeconds(2)) else 0L
            val updated = s.copy(enabled=s.daily,scheduledAt=next,snoozeUntil=0)
            manager(c).cancel(pending(c,SNOOZE))
            try { if(s.daily) schedule(c,next,MAIN) } catch (_: SecurityException) {}
            AlarmStore.write(c,updated)
        }
        return true
    }
    fun snooze(c: Context): Boolean {
        if(!permitted(c)) return false
        val until = System.currentTimeMillis()+5*60_000L
        return try {
            schedule(c,until,SNOOZE)
            AlarmStore.write(c,AlarmStore.read(c).copy(snoozeUntil=until))
            true
        } catch (_: SecurityException) { false }
    }
    fun restore(c: Context) {
        val s = AlarmStore.read(c)
        if(!permitted(c)) return
        try {
            if(s.enabled) {
                val next = if(!s.daily && s.scheduledAt>System.currentTimeMillis()) s.scheduledAt else if(s.daily) nextAt(s) else 0L
                if(next>0L) schedule(c,next,MAIN)
                AlarmStore.write(c,s.copy(enabled=next>0L,scheduledAt=next))
            }
            if(s.snoozeUntil>System.currentTimeMillis()) schedule(c,s.snoozeUntil,SNOOZE)
            else if(s.snoozeUntil>0) AlarmStore.write(c,AlarmStore.read(c).copy(snoozeUntil=0))
        } catch (_: SecurityException) {}
    }
}

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) = AlarmEngine.restore(c)
}
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if(AlarmEngine.fired(c,i.getBooleanExtra("snooze",false))) {
            c.startForegroundService(Intent(c,RingService::class.java))
        }
    }
}

class RingService : Service() {
    companion object {
        const val CHANNEL = "morning_alarm"
        const val ID = 71
        const val STOP = "stop"
        const val SNOOZE = "snooze"
        const val RING_ENDED = "com.beautifulmorning.alarm.END"
    }
    private var player: MediaPlayer? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val timeout = Runnable { finishRing() }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if(intent?.action==STOP || intent?.action==SNOOZE) {
            if(intent.action==SNOOZE) AlarmEngine.snooze(this)
            finishRing()
            return START_NOT_STICKY
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL,"Wake-up alarms",NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Alarm ringing and wake-up controls"
            setSound(null,null)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        })
        val screen = PendingIntent.getActivity(this,31,Intent(this,RingActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        fun action(value: String, id: Int) = PendingIntent.getService(this,id,Intent(this,RingService::class.java).setAction(value),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this,CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Good morning!")
            .setContentText("A beautiful new day is waiting for you.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(screen)
            .setFullScreenIntent(screen,true)
            .addAction(Notification.Action.Builder(null,"Snooze 5 min",action(SNOOZE,32)).build())
            .addAction(Notification.Action.Builder(null,"Dismiss",action(STOP,33)).build())
            .build()
        startForeground(ID,n)
        if(player==null) {
            try {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val p = MediaPlayer()
                player = p
                p.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                p.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK)
                p.setDataSource(this,uri)
                p.isLooping = true
                p.prepare()
                p.start()
            } catch(_: Exception) { player?.release(); player=null }
        }
        handler.removeCallbacks(timeout)
        handler.postDelayed(timeout,10*60_000L)
        return START_NOT_STICKY
    }
    private fun finishRing() {
        sendBroadcast(Intent(RING_ENDED).setPackage(packageName))
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    override fun onDestroy() {
        handler.removeCallbacks(timeout)
        player?.release()
        player=null
        super.onDestroy()
    }
}
