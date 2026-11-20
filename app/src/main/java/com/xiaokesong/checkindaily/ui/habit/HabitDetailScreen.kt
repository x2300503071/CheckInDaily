package com.xiaokesong.checkindaily.ui.habit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.xiaokesong.checkindaily.ui.components.HabitIconBadge
import com.xiaokesong.checkindaily.ui.components.MonthCalendar

/**
 * <summary>
 * 任务详情：连续天数、当月完成率与热力月历。
 * </summary>
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    habitId: Long, // 任务 id
    onBack: () -> Unit, // 返回
    onEdit: (Long) -> Unit, // 去编辑
) {
    val container = LocalAppContainer.current // 依赖
    val viewModel: HabitDetailViewModel = viewModel(
        factory = SimpleViewModelFactory {
            HabitDetailViewModel(habitId, container.repository)
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val habit = state.habit // 任务

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text(habit?.name ?: stringResource(R.string.tab_stats)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (habit != null) {
                        IconButton(onClick = { onEdit(habit.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.action_edit))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { inner ->
        if (habit == null) {
            Text(
                text = stringResource(R.string.habit_missing),
                modifier = Modifier.padding(inner).padding(20.dp),
            )
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HabitIconBadge(iconKey = habit.iconKey, colorArgb = habit.colorArgb, size = 56.dp)
                Spacer(Modifier.padding(10.dp))
                Column {
                    Text(text = stringResource(R.string.streak_days, state.streak), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = stringResource(R.string.month_rate_caption, state.monthDone, state.monthDue, (state.monthRate * 100).toInt()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = DateFormats.yearMonthTitle(state.yearMonth.year, state.yearMonth.monthValue),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = viewModel::previousMonth) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = stringResource(R.string.prev_month))
                        }
                        IconButton(onClick = viewModel::nextMonth) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.next_month))
                        }
                    }
                    MonthCalendar(
                        yearMonth = state.yearMonth,
                        selectedDate = state.today,
                        today = state.today,
                        dayRatios = state.dayRatios,
                        makeupDays = state.makeupDays,
                        onSelect = {},
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot(text = stringResource(R.string.legend_done))
                        Text(
                            text = stringResource(R.string.legend_makeup),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * <summary>
 * 热力图例文案。
 * </summary>
 */
@Composable
private fun LegendDot(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
