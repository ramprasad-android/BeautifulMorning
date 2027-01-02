package online.ramprasad.goodmorningalarm

import java.time.ZonedDateTime

/** Uses wall-clock time rather than a fixed 24-hour delay, including across DST. */
object AlarmTimes {
    fun nextAt(hour: Int, minute: Int, now: ZonedDateTime): Long {
        var next = now.toLocalDate().atTime(hour, minute).atZone(now.zone)
        if (!next.isAfter(now))
            next = now.toLocalDate().plusDays(1).atTime(hour, minute).atZone(now.zone)
        return next.toInstant().toEpochMilli()
    }
}
