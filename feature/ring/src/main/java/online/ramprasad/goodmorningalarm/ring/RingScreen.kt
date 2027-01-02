package online.ramprasad.goodmorningalarm.ring

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import online.ramprasad.goodmorningalarm.WakeRules
import online.ramprasad.goodmorningalarm.designsystem.*
import online.ramprasad.goodmorningalarm.feature.ring.R

@Composable
fun RingScreen(
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RingScreenContent(state, onDismiss, onSnooze, modifier)
}

@Composable
private fun RingScreenContent(
    state: RingUiState,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (s, preview, now) = state
    Box(modifier.fillMaxSize()) {
        Landscape(themes[s.theme], s.theme, Modifier.matchParentSize())
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(MyCarBookSpacing.huge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = MyCarBookSpacing.header),
            ) {
                Text(
                    if (preview) stringResource(R.string.wake_up_preview)
                    else stringResource(R.string.good_morning),
                    color = MaterialTheme.colorScheme.surface,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    now.format(clockFormat),
                    color = MaterialTheme.colorScheme.surface,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Light,
                )
                Text(
                    stringResource(
                        R.string.date_period,
                        now.format(periodFormat),
                        now.format(dateFormat),
                    ),
                    color = MaterialTheme.colorScheme.surface,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                stringResource(themes[s.theme].quote),
                color = MaterialTheme.colorScheme.surface,
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )

            RingControls(state, onDismiss, onSnooze)
        }
    }
}

@Composable
private fun RingControls(
    state: RingUiState,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MyCarBookSpacing.medium),
    ) {
        val preview = state.preview
        if (!preview && state.steps != null) {
            Text(
                stringResource(R.string.walk_progress, state.steps, WakeRules.GOAL),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.surface,
            )
            LinearProgressIndicator(
                progress = { state.steps.toFloat() / WakeRules.GOAL },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            )
        } else
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.large,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
            ) {
                Text(
                    if (preview) stringResource(R.string.back_to_alarm)
                    else stringResource(R.string.i_m_awake),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        if (!preview && WakeRules.canSnooze(state.alarm.snoozes))
            OutlinedButton(
                onClick = onSnooze,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.large,
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.surface
                    ),
                border =
                    androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.surface.copy(alpha = .7f),
                    ),
            ) {
                Text(stringResource(R.string.snooze_minutes, WakeRules.LIMIT - state.alarm.snoozes))
            }
    }
}

@Preview
@Composable
private fun RingScreenContentPreview() {
    MorningStyle { RingScreenContent(RingUiState(), {}, {}) }
}
