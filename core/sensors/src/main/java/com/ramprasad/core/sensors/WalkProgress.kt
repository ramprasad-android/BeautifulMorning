package com.ramprasad.core.sensors

/** A counter starts at boot. Discard its baseline and all events predating this session. */
internal class WalkProgress(private val startNanos: Long) {
    private var baseline: Long? = null
    var steps = 0
        private set

    fun record(timestamp: Long, total: Long?): Int {
        if (timestamp < startNanos) return steps
        if (total == null) steps++
        else {
            val first = baseline ?: total.also { baseline = it }
            steps = maxOf(steps, (total - first).toInt())
        }
        return steps
    }
}
