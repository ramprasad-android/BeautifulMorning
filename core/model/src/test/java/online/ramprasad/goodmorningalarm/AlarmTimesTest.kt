package online.ramprasad.goodmorningalarm
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZonedDateTime

class AlarmTimesTest {
    private fun time(value: String) = ZonedDateTime.parse(value)
    @Test fun futureSameDay() {
        val now=time("2026-12-29T06:00:00+05:30[Asia/Kolkata]")
        assertEquals(now.plusMinutes(30).toInstant().toEpochMilli(),AlarmTimes.nextAt(6,30,now))
    }
    @Test fun afterAlarmRollsOverToTomorrow() {
        val now=time("2026-12-29T06:31:00+05:30[Asia/Kolkata]")
        val tomorrow=time("2026-12-30T06:30:00+05:30[Asia/Kolkata]")
        assertEquals(tomorrow.toInstant().toEpochMilli(),AlarmTimes.nextAt(6,30,now))
    }
    @Test fun exactMinuteIsNextDay() {
        val now=time("2026-12-29T06:30:00+05:30[Asia/Kolkata]")
        assertEquals(now.plusDays(1).toInstant().toEpochMilli(),AlarmTimes.nextAt(6,30,now))
    }
    @Test fun daylightSavingKeepsLocalTime() {
        val now=time("2026-03-07T07:00:00-05:00[America/New_York]")
        val expected=time("2026-03-08T06:30:00-04:00[America/New_York]")
        assertEquals(expected.toInstant().toEpochMilli(),AlarmTimes.nextAt(6,30,now))
    }
}
