package online.ramprasad.goodmorningalarm

import android.app.NotificationManager
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

interface AlarmScheduler {
    fun permitted(c: Context): Boolean

    fun configure(c: Context, s: AlarmState): Boolean

    fun restore(c: Context)
}

data class AlarmAccess(
    val exact: Boolean = true,
    val notifications: Boolean = true,
    val fullScreen: Boolean = true,
)

enum class ScheduleError {
    EXACT,
    NOTIFICATIONS,
    FAILED,
}

class AlarmRepository
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val scheduler: AlarmScheduler,
) {
    val current
        get() = AlarmStore.read(context)

    val alarms =
        callbackFlow {
                val prefs = AlarmStore.prefs(context)
                val listener =
                    SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(current) }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                trySend(current)
                awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
            }
            .distinctUntilChanged()

    fun access(): AlarmAccess {
        val manager = context.getSystemService(NotificationManager::class.java)
        return AlarmAccess(
            scheduler.permitted(context),
            manager.areNotificationsEnabled(),
            Build.VERSION.SDK_INT < 34 || manager.canUseFullScreenIntent(),
        )
    }

    fun restore() = scheduler.restore(context)

    /** Changing preferences must not reschedule an active snooze. */
    fun setTone(uri: String?, name: String?) =
        AlarmStore.write(context, current.copy(tone = uri, toneName = name))

    fun setWalk(enabled: Boolean) = AlarmStore.write(context, current.copy(walk = enabled))

    fun selectTheme(index: Int) = AlarmStore.write(context, current.copy(theme = index))

    fun update(alarm: AlarmState): ScheduleError? {
        val permissions = access()
        return when {
            alarm.enabled && !permissions.exact -> ScheduleError.EXACT
            alarm.enabled && !permissions.notifications -> ScheduleError.NOTIFICATIONS
            scheduler.configure(context, alarm) -> null
            else -> ScheduleError.FAILED
        }
    }
}
