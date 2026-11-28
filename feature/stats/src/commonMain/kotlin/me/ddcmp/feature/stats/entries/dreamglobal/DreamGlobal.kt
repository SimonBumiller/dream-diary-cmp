package me.ddcmp.feature.stats.entries.dreamglobal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dream_diary_cmp.feature.stats.generated.resources.Res
import dream_diary_cmp.feature.stats.generated.resources.global_dream_streak_description
import dream_diary_cmp.feature.stats.generated.resources.global_dream_streak_title
import dream_diary_cmp.feature.stats.generated.resources.global_dream_time_frequency_description
import dream_diary_cmp.feature.stats.generated.resources.global_dream_time_frequency_title
import dream_diary_cmp.feature.stats.generated.resources.global_dream_title
import dream_diary_cmp.feature.stats.generated.resources.global_dream_top_person_count_label
import dream_diary_cmp.feature.stats.generated.resources.global_dream_top_person_index
import dream_diary_cmp.feature.stats.generated.resources.global_dream_top_persons_description
import dream_diary_cmp.feature.stats.generated.resources.global_dream_top_persons_title
import dream_diary_cmp.feature.stats.generated.resources.global_dream_weekday_frequency_description
import dream_diary_cmp.feature.stats.generated.resources.global_dream_weekday_frequency_title
import dream_diary_cmp.feature.stats.generated.resources.global_dream_weekly_average_description_30_days
import dream_diary_cmp.feature.stats.generated.resources.global_dream_weekly_average_description_6_months
import dream_diary_cmp.feature.stats.generated.resources.global_dream_weekly_average_description_7_days
import dream_diary_cmp.feature.stats.generated.resources.global_dream_weekly_average_title
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SATURDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlinx.datetime.LocalDate
import me.bumiller.ddcmp.domain.model.dream.Person
import me.bumiller.ddcmp.domain.model.stats.Histogram
import me.bumiller.ddcmp.domain.model.stats.Stat
import me.bumiller.ddcmp.domain.stats.dream.global.DreamStreakStatistic.StreakStatistic
import me.bumiller.ddcmp.domain.stats.dream.global.DreamWeeklyFrequencyStatistic.WeeklyFrequency
import me.bumiller.ddcmp.domain.stats.person.PersonsOccurrencesCountStatistic.PersonWithCount
import me.bumiller.ddcmp.ui.common.ViewModelScope
import me.bumiller.ddcmp.ui.common.component.BackIconButton
import me.bumiller.ddcmp.ui.common.component.StatCard
import me.bumiller.ddcmp.ui.common.dialog.DateRangeDialog
import me.bumiller.ddcmp.ui.common.dialog.PickedDateRange
import me.bumiller.ddcmp.ui.common.format.formatDayOfWeekShort
import me.bumiller.ddcmp.ui.common.layout.TopBarWithProgressIndicator
import me.bumiller.ddcmp.ui.common.plus
import me.bumiller.ddcmp.ui.diagram.histogram.Histogram
import me.bumiller.ddcmp.ui.diagram.histogram.HistogramLabelStyle
import me.bumiller.ddcmp.ui.diagram.histogram.TimeFrequencyTooltip
import me.bumiller.ddcmp.ui.diagram.histogram.WeekdayFrequencyTooltip
import me.ddcmp.feature.stats.components.StreakDashboard
import me.ddcmp.feature.stats.components.WeeklyAverageDashboard
import me.ddcmp.feature.stats.domain.DateRangeViewModel
import me.ddcmp.feature.stats.entries.dreamglobal.DreamGlobalViewModel.UiEvent
import me.ddcmp.feature.stats.entries.dreamglobal.DreamGlobalViewModel.ViewModelEvent
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DreamGlobal(
    onReturn: () -> Unit,
    onGoToPerson: (Long) -> Unit
) {
    ViewModelScope<UiEvent, ViewModelEvent, DreamGlobalViewModel>(
        onViewModelEvent = {
            when (it) {
                ViewModelEvent.Return -> onReturn()
                is ViewModelEvent.GoToPerson -> onGoToPerson(it.personId)
            }
        }
    ) { vm ->
        val timeFrequency by vm.timeHistogram.collectAsStateWithLifecycle()
        val weekdayFrequency by vm.weekdayHistogram.collectAsStateWithLifecycle()
        val weeklyFrequency by vm.weeklyFrequency.collectAsStateWithLifecycle()
        val streakStatistic by vm.streakStatistic.collectAsStateWithLifecycle()
        val dateRangeState by vm.dateRangeState.collectAsStateWithLifecycle()
        val topOccurringPersons by vm.topOccurringPersons.collectAsStateWithLifecycle()

        DreamGlobal(
            timeFrequency,
            weekdayFrequency,
            weeklyFrequency,
            streakStatistic,
            dateRangeState,
            topOccurringPersons,
            vm::onEvent
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DreamGlobal(
    timeFrequency: Stat<Histogram<LocalDate, DatePeriod, Int>>?,
    weekdayFrequency: Stat<Histogram<DayOfWeek, Unit, Int>>?,
    weeklyFrequency: Stat<WeeklyFrequency>?,
    streakStatistic: Stat<StreakStatistic>?,
    dateRangeState: DateRangeViewModel.DateRangeUiState,
    topOccurringPersons: Stat<List<PersonWithCount>>?,
    onEvent: (UiEvent) -> Unit
) {
    val isLoading = listOf(
        timeFrequency,
        weeklyFrequency,
        weekdayFrequency,
        streakStatistic,
        topOccurringPersons
    ).any { it == null }

    if (dateRangeState.showDateRangeDialog) {
        DateRangeDialog(
            modifier = Modifier,
            onDismiss = { onEvent(UiEvent.ToggleDateRangeDialogVisibility) },
            onRangeSelected = {
                it?.let {
                    onEvent(UiEvent.ChangeDateRange(it))
                }
            },
            currentRange = dateRangeState.dateRange ?: PickedDateRange.AllTime
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            TopBarWithProgressIndicator(
                loading = isLoading
            ) {
                CenterAlignedTopAppBar(
                    modifier = Modifier
                        .fillMaxWidth(),
                    title = {
                        Text(
                            text = stringResource(Res.string.global_dream_title)
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                onEvent(UiEvent.ToggleDateRangeDialogVisibility)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditCalendar,
                                contentDescription = null
                            )
                        }
                    },
                    navigationIcon = { BackIconButton { onEvent(UiEvent.Return) } }
                )
            }
        }
    ) { pv ->
        if (isLoading) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv + PaddingValues(horizontal = 8.dp))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier
                    .height(350.dp),
                stat = weekdayFrequency!!,
                title = stringResource(Res.string.global_dream_weekday_frequency_title),
                description = stringResource(Res.string.global_dream_weekday_frequency_description)
            ) { histogram ->
                Histogram(
                    meta = histogram,
                    bucketLabel = { formatDayOfWeekShort(it) },
                    bucketComparator = weekdayOrderComparator,
                    tooltip = { from, count, _ ->
                        WeekdayFrequencyTooltip(
                            from = from,
                            dreamCount = count
                        )
                    }
                )
            }

            val weeklyFrequencyDescription = when (weeklyFrequency) {
                is Stat.Present -> when (weeklyFrequency.stat.lastThirtyDays) {
                    is Stat.Present -> when (weeklyFrequency.stat.lastSixMonths) {
                        is Stat.Present -> stringResource(Res.string.global_dream_weekly_average_description_6_months)
                        is Stat.NotEnoughData -> stringResource(Res.string.global_dream_weekly_average_description_30_days)
                    }

                    is Stat.NotEnoughData -> stringResource(Res.string.global_dream_weekly_average_description_7_days)
                }

                is Stat.NotEnoughData, null -> stringResource(Res.string.global_dream_weekly_average_description_7_days)
            }
            StatCard(
                stat = weeklyFrequency!!,
                title = stringResource(Res.string.global_dream_weekly_average_title),
                description = weeklyFrequencyDescription
            ) { frequency ->

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WeeklyAverageDashboard(
                        modifier = Modifier
                            .fillMaxWidth(),
                        weeklyStats = frequency
                    )
                }
            }

            StatCard(
                stat = streakStatistic!!,
                title = stringResource(Res.string.global_dream_streak_title),
                description = stringResource(Res.string.global_dream_streak_description)
            ) { streak ->
                StreakDashboard(
                    streak = streak
                )
            }

            StatCard(
                stat = topOccurringPersons!!,
                title = stringResource(Res.string.global_dream_top_persons_title),
                description = stringResource(Res.string.global_dream_top_persons_description)
            ) { topPersons ->
                TopPersonsList(
                    topPersons = topPersons,
                    onPersonClick = { onEvent(UiEvent.ClickOnPerson(it.id)) }
                )
            }

            StatCard(
                modifier = Modifier
                    .height(350.dp),
                stat = timeFrequency!!,
                title = stringResource(Res.string.global_dream_time_frequency_title),
                description = stringResource(Res.string.global_dream_time_frequency_description)
            ) { histogram ->
                Histogram(
                    meta = histogram,
                    bucketLabel = { it.toString() },
                    bucketComparator = { date1, date2 ->
                        date1.toEpochDays().compareTo(date2.toEpochDays())
                    },
                    tooltip = { from, count, length ->
                        TimeFrequencyTooltip(
                            from = from,
                            length = length,
                            dreamCount = count
                        )
                    },
                    labelStyle = HistogramLabelStyle.PartiallyVisible(3)
                )
            }
        }
    }
}

@Composable
private fun TopPersonsList(
    topPersons: List<PersonWithCount>,
    onPersonClick: (Person) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        topPersons.forEachIndexed { index, topPerson ->
            TopPersonRow(
                index = index + 1,
                person = topPerson,
                onClick = { onPersonClick(topPerson.person) }
            )
        }
    }
}

@Composable
private fun TopPersonRow(
    modifier: Modifier = Modifier,
    index: Int,
    person: PersonWithCount,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.global_dream_top_person_index, index),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = person.person.name,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.weight(1F))

        Text(
            text = stringResource(
                Res.string.global_dream_top_person_count_label,
                person.count
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private val dayOfWeekOrder = listOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY)

private val weekdayOrderComparator = { dow1: DayOfWeek, dow2: DayOfWeek ->
    dayOfWeekOrder.indexOf(dow1) - dayOfWeekOrder.indexOf(dow2)
}