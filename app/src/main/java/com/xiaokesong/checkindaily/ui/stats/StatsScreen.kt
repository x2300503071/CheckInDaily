package com.xiaokesong.checkindaily.ui.stats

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaokesong.checkindaily.R
import com.xiaokesong.checkindaily.ui.LocalAppContainer
import com.xiaokesong.checkindaily.ui.SimpleViewModelFactory
import com.xiaokesong.checkindaily.ui.components.EmptyState
import com.xiaokesong.checkindaily.ui.components.HabitIconBadge

/**
 * <summary>
 * 统计总览：周/月完成率、连续天数、任务排行。
 * </summary>
 */
@Composable
fun StatsScreen(
    onOpenDetail: (Long) -> Unit, // 打开详情
) {
    val container = LocalAppContainer.current // 依赖
    val viewModel: StatsViewModel = viewModel(
        factory = SimpleViewModelFactory { StatsViewModel(container.repository) },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.tab_stats),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(text = stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        if (state.isEmpty) {
            EmptyState(
                illustrationRes = R.drawable.illust_empty_stats,
                message = stringResource(R.string.empty_stats),
                modifier = Modifier.fillMaxSize(),
            )
            return
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile(
                title = stringResource(R.string.stat_week),
                value = percent(state.weekRate),
                caption = "${state.weekDone}/${state.weekDue}",
                modifier = Modifier.weight(1f),
            )
            StatTile(
                title = stringResource(R.string.stat_month),
                value = percent(state.monthRate),
                caption = "${state.monthDone}/${state.monthDue}",
                modifier = Modifier.weight(1f),
            )
            StatTile(
                title = stringResource(R.string.stat_streak),
                value = state.overallStreak.toString(),
                caption = stringResource(R.string.stat_streak_unit),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(text = stringResource(R.string.habit_ranking), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.rankings, key = { it.habit.id }) { rank ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(rank.habit.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(0.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HabitIconBadge(iconKey = rank.habit.iconKey, colorArgb = rank.habit.colorArgb)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = rank.habit.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.streak_days, rank.streak),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { rank.monthRate },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(MaterialTheme.shapes.extraSmall),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = percent(rank.monthRate),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * <summary>
 * 顶部统计小卡片。
 * </summary>
 */
@Composable
private fun StatTile(
    title: String, // 标题
    value: String, // 主数值
    caption: String, // 副文案
    modifier: Modifier = Modifier, // 外部修饰
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(text = caption, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * <summary>
 * 将 0~1 转为百分数字符串。
 * </summary>
 */
private fun percent(value: Float): String = "${(value * 100).toInt()}%" // 百分比
