package online.ramprasad.goodmorningalarm.ring

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import online.ramprasad.goodmorningalarm.AlarmRepository
import online.ramprasad.goodmorningalarm.AlarmState
import online.ramprasad.goodmorningalarm.RingSession
import online.ramprasad.goodmorningalarm.clockTicks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZonedDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RingUiState(
    val alarm: AlarmState = AlarmState(),
    val preview: Boolean = false,
    val now: ZonedDateTime = ZonedDateTime.now(),
    val steps: Int? = RingSession.steps.value,
)

@HiltViewModel
class RingViewModel
@Inject
constructor(savedStateHandle: SavedStateHandle, repository: AlarmRepository) : ViewModel() {
    private val preview = savedStateHandle.getStateFlow("preview", false)
    val uiState =
        combine(repository.alarms, preview, clockTicks, RingSession.steps, ::RingUiState)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                RingUiState(repository.current, preview.value),
            )
}
