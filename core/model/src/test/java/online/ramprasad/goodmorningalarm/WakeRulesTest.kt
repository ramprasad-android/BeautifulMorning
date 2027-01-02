package online.ramprasad.goodmorningalarm

import org.junit.Assert.*
import org.junit.Test

class WakeRulesTest {
    @Test fun allowsExactlyFiveSnoozes() {
        assertEquals(listOf(0, 1, 2, 3, 4), (0..7).filter(WakeRules::canSnooze))
    }

    @Test fun manualDismissalRequiresNoActiveChallenge() {
        assertTrue(WakeRules.canDismiss(null))
        assertFalse(WakeRules.canDismiss(0))
        assertFalse(WakeRules.canDismiss(9))
        assertTrue(WakeRules.canDismiss(10))
    }
}
