package online.ramprasad.goodmorningalarm

/** Durable settings and counters for the current occurrence. */
data class AlarmState(
    val hour: Int = 6,
    val minute: Int = 30,
    val enabled: Boolean = false,
    val daily: Boolean = true,
    val theme: Int = 0,
    val snoozeUntil: Long = 0L,
    val scheduledAt: Long = 0L,
    val tone: String? = null,
    val toneName: String? = null,
    val walk: Boolean = false,
    val snoozes: Int = 0,
)
