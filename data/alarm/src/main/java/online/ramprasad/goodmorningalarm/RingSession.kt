package online.ramprasad.goodmorningalarm

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Ephemeral sensor state. Never restore steps from a previous alarm or process. */
object RingSession {
    private val ringing = MutableStateFlow(false)
    val active = ringing.asStateFlow()

    fun setActive(value: Boolean) {
        ringing.value = value
    }

    private val progress = MutableStateFlow<Int?>(null)
    val steps = progress.asStateFlow()

    fun report(value: Int?) {
        progress.value = value
    }
}
