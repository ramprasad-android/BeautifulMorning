package online.ramprasad.goodmorningalarm

import android.content.Context

object AlarmStore {
    internal fun prefs(c: Context) = c.getSharedPreferences("morning", Context.MODE_PRIVATE)

    fun read(c: Context): AlarmState =
        prefs(c).run {
            AlarmState(
                getInt("hour", 6),
                getInt("minute", 30),
                getBoolean("enabled", false),
                getBoolean("daily", true),
                getInt("theme", 0).coerceIn(0, 19),
                getLong("snooze", 0),
                getLong("scheduled", 0),
                getString("tone", null),
                getString("toneName", null),
                getBoolean("walk", false),
                getInt("snoozes", 0),
            )
        }

    fun write(c: Context, s: AlarmState) {
        prefs(c)
            .edit()
            .putInt("hour", s.hour)
            .putInt("minute", s.minute)
            .putBoolean("enabled", s.enabled)
            .putBoolean("daily", s.daily)
            .putInt("theme", s.theme)
            .putLong("snooze", s.snoozeUntil)
            .putLong("scheduled", s.scheduledAt)
            .putString("tone", s.tone)
            .putString("toneName", s.toneName)
            .putBoolean("walk", s.walk)
            .putInt("snoozes", s.snoozes)
            .commit()
    }
}
