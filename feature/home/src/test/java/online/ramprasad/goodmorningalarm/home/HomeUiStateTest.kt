package online.ramprasad.goodmorningalarm.home

import online.ramprasad.goodmorningalarm.AlarmState
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeUiStateTest {
    private val now = ZonedDateTime.parse("2027-01-01T06:00:00+05:30")
    private val time = now.toInstant().toEpochMilli()

    @Test
    fun earlierSnoozeWinsAndRoundsUp() {
        val alarm = AlarmState(scheduledAt = time + 3600000, snoozeUntil = time + 60001)
        assertEquals(2L, HomeUiState(alarm, now = now).minutesUntilAlarm)
    }

    @Test
    fun expiredSnoozeDoesNotHideFutureAlarm() {
        val alarm = AlarmState(scheduledAt = time + 60000, snoozeUntil = time)
        assertEquals(1L, HomeUiState(alarm, now = now).minutesUntilAlarm)
    }

    @Test
    fun noFutureAlarmHasNoCountdown() {
        assertNull(HomeUiState(AlarmState(scheduledAt = time), now = now).minutesUntilAlarm)
    }
}
