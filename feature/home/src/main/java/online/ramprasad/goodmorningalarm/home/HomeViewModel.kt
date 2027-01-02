package online.ramprasad.goodmorningalarm.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import online.ramprasad.goodmorningalarm.AlarmAccess
import online.ramprasad.goodmorningalarm.AlarmRepository
import online.ramprasad.goodmorningalarm.AlarmState
import online.ramprasad.goodmorningalarm.ScheduleError
import online.ramprasad.goodmorningalarm.clockTicks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZonedDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val alarm: AlarmState = AlarmState(),
    val access: AlarmAccess = AlarmAccess(),
    val now: ZonedDateTime = ZonedDateTime.now(),
    val pickingTime: Boolean = false,
) {
    val minutesUntilAlarm: Long?
        get() {
            val millis = now.toInstant().toEpochMilli()
            val next =
                listOf(alarm.scheduledAt, alarm.snoozeUntil).filter { it > millis }.minOrNull()
                    ?: return null
            return (next - millis + 59999) / 60000
        }
}

@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: AlarmRepository,
) : ViewModel() {
    init {
        repository.restore()
    }

    private val access = MutableStateFlow(repository.access())
    private val pickingTime = savedStateHandle.getStateFlow("pickingTime", false)
    val uiState =
        combine(repository.alarms, access, clockTicks, pickingTime, ::HomeUiState)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                HomeUiState(repository.current, access.value, pickingTime = pickingTime.value),
            )

    fun refresh() {
        access.value = repository.access()
    }

    fun showPicker(show: Boolean) {
        savedStateHandle["pickingTime"] = show
    }

    fun setTone(uri: String?, name: String?) = repository.setTone(uri, name)

    fun setWalk(enabled: Boolean) = repository.setWalk(enabled)

    fun selectTheme(index: Int) = repository.selectTheme(index)

    fun setTime(hour: Int, minute: Int) =
        update(repository.current.copy(hour = hour, minute = minute, enabled = true))

    fun setEnabled(enabled: Boolean) = update(repository.current.copy(enabled = enabled))

    fun setDaily(daily: Boolean) = update(repository.current.copy(daily = daily))

    private fun update(alarm: AlarmState): ScheduleError? =
        repository.update(alarm).also { refresh() }
}
