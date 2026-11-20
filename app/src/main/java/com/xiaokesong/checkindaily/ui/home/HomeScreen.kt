package com.xiaokesong.checkindaily.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaokesong.checkindaily.R
import com.xiaokesong.checkindaily.domain.Habit
import com.xiaokesong.checkindaily.ui.LocalAppContainer
import com.xiaokesong.checkindaily.ui.SimpleViewModelFactory
import com.xiaokesong.checkindaily.ui.components.EmptyState
import com.xiaokesong.checkindaily.ui.components.HabitCard

/**
 * <summary>
 * 今日打卡清单页。
 * </summary>
 */
@Composable
fun HomeScreen(
    onAddHabit: () -> Unit, // 新建
    onEditHabit: (Long) -> Unit, // 编辑
    onOpenDetail: (Long) -> Unit, // 详情
) {
    val container = LocalAppContainer.current // 依赖
    val viewModel: HomeViewModel = viewModel(
        factory = SimpleViewModelFactory {
            HomeViewModel(container.repository, container.reminderScheduler)
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<Habit?>(null) } // 待确认删除

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = onAddHabit, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_habit), tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.tab_today),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(text = state.dateLabel, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            if (state.hasAnyHabit && state.totalCount > 0) {
                ProgressHeader(completed = state.completedCount, total = state.totalCount)
                Spacer(Modifier.height(12.dp))
            }
            when {
                !state.hasAnyHabit -> {
                    EmptyState(
                        illustrationRes = R.drawable.illust_empty_today,
                        message = stringResource(R.string.empty_today),
                        actionLabel = stringResource(R.string.add_habit),
                        onAction = onAddHabit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                state.items.isEmpty() -> {
                    EmptyState(
                        illustrationRes = R.drawable.illust_empty_today,
                        message = stringResource(R.string.empty_today_not_due),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(state.items, key = { _, item -> item.habit.id }) { index, item ->
                            HabitCard(
                                item = item,
                                checkEnabled = true,
                                onToggle = { viewModel.toggle(item.habit.id) },
                                onOpenDetail = { onOpenDetail(item.habit.id) },
                                showMenu = true,
                                canMoveUp = index > 0,
                                canMoveDown = index < state.items.lastIndex,
                                onEdit = { onEditHabit(item.habit.id) },
                                onMoveUp = { viewModel.move(item.habit.id, -1) },
                                onMoveDown = { viewModel.move(item.habit.id, 1) },
                                onDelete = { pendingDelete = item.habit },
                            )
                        }
                    }
                }
            }
        }
    }

    val deleting = pendingDelete
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message, deleting.name)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.archive(deleting.id)
                    pendingDelete = null
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/**
 * <summary>
 * 今日进度条与「4/6」数字。
 * </summary>
 */
@Composable
private fun ProgressHeader(
    completed: Int, // 完成
    total: Int, // 总数
) {
    val progress = if (total == 0) 0f else completed.toFloat() / total.toFloat() // 进度
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.today_progress, completed, total),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Spacer(Modifier.height(8.dp))
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(MaterialTheme.shapes.extraSmall),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}
