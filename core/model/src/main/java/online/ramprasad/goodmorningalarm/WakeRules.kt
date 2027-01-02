package online.ramprasad.goodmorningalarm

/** Per-occurrence limits, shared by the service and its controls. */
object WakeRules {
    const val GOAL = 10
    const val LIMIT = 5

    fun canSnooze(count: Int) = count in 0 until LIMIT

    fun canDismiss(steps: Int?) = steps == null || steps >= GOAL
}
