package com.ramprasad.core.sensors

import org.junit.Assert.assertEquals
import org.junit.Test

class WalkProgressTest {
    @Test
    fun detectorExcludesQueuedStepsBeforeStart() {
        val walk = WalkProgress(100)
        assertEquals(0, walk.record(99, null))
        repeat(9) { walk.record(100L + it, null) }
        assertEquals(9, walk.steps)
        assertEquals(10, walk.record(110, null))
    }

    @Test
    fun counterUsesOnlyStepsSinceBaseline() {
        val walk = WalkProgress(100)
        assertEquals(0, walk.record(100, 7450))
        assertEquals(9, walk.record(105, 7459))
        assertEquals(10, walk.record(110, 7460))
    }

    @Test
    fun nextSessionStartsFresh() {
        val walk = WalkProgress(10)
        repeat(10) { walk.record(10L + it, null) }
        assertEquals(0, WalkProgress(20).steps)
    }
}
