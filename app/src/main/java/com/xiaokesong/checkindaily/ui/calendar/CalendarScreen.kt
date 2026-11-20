package com.xiaokesong.checkindaily.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaokesong.checkindaily.R
import com.xiaokesong.checkindaily.domain.DateFormats
import com.xiaokesong.checkindaily.ui.LocalAppContainer
import com.xiaokesong.checkindaily.ui.SimpleViewModelFactory
import com.xiaokesong.checkindaily.ui.components.EmptyState
import com.xiaokesong.checkindaily.ui.components.HabitCard
import com.xiaokesong.checkindaily.ui.components.MonthCalendar

/**
 * <summary>
 * 月历回看与补卡页。
 * </summary>
 */
@Composable
fun CalendarScreen(
    onOpenDetail: (Long) -> Unit, // 打开详情
) {
    val container = LocalAppContainer.current // 依赖
    val viewModel: CalendarViewModel = viewModel(
        factory = SimpleViewModelFactory { CalendarViewModel(container.repository) },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.tab_calendar),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = DateFormats.yearMonthTitle(state.yearMonth.year, state.yearMonth.monthValue),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = viewModel::previousMonth) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = stringResource(R.string.prev_month))
            }
            IconButton(onClick = viewModel::nextMonth) {
                Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.next_month))
            }
        }
        Spacer(Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp),
        ) {
            MonthCalendar(
                yearMonth = state.yearMonth,
                selectedDate = state.selectedDate,
                today = state.today,
                dayRatios = state.dayRatios,
                makeupDays = state.makeupDays,
                onSelect = viewModel::select,
                modifier = Modifier.padding(12.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        val selectedLabel = DateFormats.homeHeader(state.selectedDate) // 选中日文案
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = selectedLabel,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            if (state.totalCount > 0) {
                Text(
                    text = "${state.completedCount}/${state.totalCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (!state.canModify) {
            Text(
                text = stringResource(R.string.cannot_modify_day),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        } else if (state.selectedDate.isBefore(state.today)) {
            Text(
                text = stringResource(R.string.makeup_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        if (state.items.isEmpty()) {
            EmptyState(
                illustrationRes = R.drawable.illust_empty_today,
                message = stringResource(R.string.empty_day_tasks),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.items, key = { it.habit.id }) { item ->
                    HabitCard(
                        item = item,
                        checkEnabled = state.canModify,
                        onToggle = { viewModel.toggle(item.habit.id) },
                        onOpenDetail = { onOpenDetail(item.habit.id) },
                        makeupHint = true,
                    )
                }
            }
        }
    }
}
