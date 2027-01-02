package online.ramprasad.goodmorningalarm.home

import android.app.TimePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import online.ramprasad.goodmorningalarm.ScheduleError
import online.ramprasad.goodmorningalarm.designsystem.*
import online.ramprasad.goodmorningalarm.feature.home.R
import java.time.LocalTime
import java.time.ZonedDateTime

@Composable
fun HomeScreen(
    onExact: () -> Unit,
    onNotifications: () -> Unit,
    onFullScreen: () -> Unit,
    onPreview: () -> Unit,
    onTone: () -> Unit,
    onWalk: (Boolean) -> Unit,
    banner: @Composable () -> Unit,
    onError: (ScheduleError) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    if (state.pickingTime) {
        DisposableEffect(context) {
            val dialog =
                TimePickerDialog(
                    context,
                    { _, hour, minute -> viewModel.setTime(hour, minute)?.let(onError) },
                    state.alarm.hour,
                    state.alarm.minute,
                    android.text.format.DateFormat.is24HourFormat(context),
                )
            dialog.setOnDismissListener { viewModel.showPicker(false) }
            dialog.show()
            onDispose {
                dialog.setOnDismissListener(null)
                dialog.dismiss()
            }
        }
    }
    HomeScreenContent(
        state,
        { viewModel.showPicker(true) },
        { viewModel.setEnabled(it)?.let(onError) },
        { viewModel.setDaily(it)?.let(onError) },
        viewModel::selectTheme,
        onExact,
        onNotifications,
        onFullScreen,
        onPreview,
        onTone,
        onWalk,
        banner,
        modifier,
    )
}

@Composable
private fun HomeScreenContent(
    state: HomeUiState,
    onTime: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDaily: (Boolean) -> Unit,
    onTheme: (Int) -> Unit,
    onExact: () -> Unit,
    onNotifications: () -> Unit,
    onFullScreen: () -> Unit,
    onPreview: () -> Unit,
    onTone: () -> Unit,
    onWalk: (Boolean) -> Unit,
    banner: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {

    val s = state.alarm
    val now = state.now
    val (exact, notifications, fullScreen) = state.access
    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MyCarBookSpacing.large, vertical = MyCarBookSpacing.normal),
        verticalArrangement = Arrangement.spacedBy(MyCarBookSpacing.large),
    ) {
        MorningHeader(now)
        MorningCard(state)
        if (!exact || !notifications || !fullScreen) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                Column(Modifier.fillMaxWidth().padding(MyCarBookSpacing.normal)) {
                    Text(
                        stringResource(R.string.set_up_your_wake_up_alarm),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!exact)
                        TextButton(onClick = onExact) {
                            Text(stringResource(R.string.allow_exact_alarms))
                        }
                    if (!notifications)
                        TextButton(onClick = onNotifications) {
                            Text(stringResource(R.string.allow_alarm_notifications))
                        }
                    if (!fullScreen)
                        TextButton(onClick = onFullScreen) {
                            Text(stringResource(R.string.allow_full_screen_wake_up))
                        }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.your_alarm),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                if (s.snoozeUntil > now.toInstant().toEpochMilli()) stringResource(R.string.snoozed)
                else if (s.enabled) stringResource(R.string.on) else stringResource(R.string.off),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(MyCarBookSpacing.large),
                verticalArrangement = Arrangement.spacedBy(MyCarBookSpacing.normal),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable(onClick = onTime)) {
                        val time = LocalTime.of(s.hour, s.minute)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                time.format(clockFormat),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                time.format(periodFormat),
                                Modifier.padding(
                                    start = MyCarBookSpacing.small,
                                    bottom = MyCarBookSpacing.small,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Text(
                            if (s.daily) stringResource(R.string.every_day)
                            else stringResource(R.string.once),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Switch(checked = s.enabled, onCheckedChange = onToggle)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.repeat_daily), fontWeight = FontWeight.Medium)
                        Text(
                            stringResource(R.string.make_mornings_a_habit),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = s.daily, onCheckedChange = onDaily)
                }

                state.minutesUntilAlarm?.let { mins ->
                    Text(
                        stringResource(R.string.countdown, mins / 60, mins % 60),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Button(
                    onClick = onTime,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(stringResource(R.string.set_alarm), fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Surface(shape = MaterialTheme.shapes.large) {
            Column {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.alarm_tone)) },
                    supportingContent = {
                        Text(s.toneName ?: stringResource(R.string.default_tone))
                    },
                    modifier = Modifier.clickable(onClick = onTone),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.walk)) },
                    supportingContent = { Text(stringResource(R.string.walk_detail)) },
                    trailingContent = { Switch(checked = s.walk, onCheckedChange = onWalk) },
                )
            }
        }
        Text(
            stringResource(R.string.morning_mood),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        MoodPicker(s.theme, onTheme)
        OutlinedButton(
            onClick = onPreview,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(stringResource(R.string.preview_wake_up_screen))
        }
        banner()
        Spacer(Modifier.height(MyCarBookSpacing.tiny))
    }
}

@Composable
private fun MorningHeader(now: ZonedDateTime, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                stringResource(R.string.good_morning_alarm),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                now.format(dateFormat),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(
            Modifier.size(48.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            val ink = MaterialTheme.colorScheme.onSurface
            Canvas(Modifier.size(28.dp)) {
                drawCircle(ink, radius = size.width * .23f)
                for (i in 0..7) {
                    val a = i * Math.PI / 4
                    val x = kotlin.math.cos(a).toFloat()
                    val y = kotlin.math.sin(a).toFloat()
                    drawLine(
                        ink,
                        Offset(center.x + x * size.width * .32f, center.y + y * size.width * .32f),
                        Offset(center.x + x * size.width * .44f, center.y + y * size.width * .44f),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MorningCard(state: HomeUiState, modifier: Modifier = Modifier) {
    val now = state.now
    val s = state.alarm
    val theme = themes[s.theme]
    Box(modifier.fillMaxWidth().height(296.dp).clip(MaterialTheme.shapes.extraLarge)) {
        Landscape(theme, s.theme, Modifier.matchParentSize())
        Column(
            Modifier.fillMaxSize().padding(MyCarBookSpacing.extraLarge),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    if (now.hour < 12) stringResource(R.string.good_morning)
                    else if (now.hour < 18) stringResource(R.string.good_afternoon)
                    else stringResource(R.string.good_evening),
                    color = MaterialTheme.colorScheme.surface,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        now.format(clockFormat),
                        color = MaterialTheme.colorScheme.surface,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Light,
                    )
                    Text(
                        now.format(periodFormat),
                        Modifier.padding(
                            start = MyCarBookSpacing.small,
                            bottom = MyCarBookSpacing.medium,
                        ),
                        color = MaterialTheme.colorScheme.surface,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Text(
                stringResource(theme.quote),
                color = MaterialTheme.colorScheme.surface,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.widthIn(max = 284.dp),
            )
        }
    }
}

@Composable
private fun MoodPicker(selected: Int, onTheme: (Int) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        state = rememberLazyListState(initialFirstVisibleItemIndex = selected),
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MyCarBookSpacing.small),
    ) {
        itemsIndexed(themes) { index, item ->
            Column(
                Modifier.width(112.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onTheme(index) }
                    .border(
                        if (selected == index) 2.dp else 0.dp,
                        if (selected == index) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        MaterialTheme.shapes.large,
                    )
                    .padding(MyCarBookSpacing.tiny),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().height(72.dp).clip(MaterialTheme.shapes.small)) {
                    Landscape(item, index, Modifier.matchParentSize())
                    if (selected == index)
                        Box(
                            Modifier.align(Alignment.TopEnd)
                                .padding(MyCarBookSpacing.tiny)
                                .size(MyCarBookSpacing.large)
                                .background(
                                    MaterialTheme.colorScheme.surface,
                                    MaterialTheme.shapes.extraSmall,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.selected),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                }
                Text(
                    stringResource(item.name),
                    Modifier.padding(top = MyCarBookSpacing.small, bottom = MyCarBookSpacing.tiny),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenContentPreview() {
    MorningStyle { HomeScreenContent(HomeUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) }
}
