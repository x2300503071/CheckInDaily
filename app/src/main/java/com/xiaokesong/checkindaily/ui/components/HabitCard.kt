package com.xiaokesong.checkindaily.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xiaokesong.checkindaily.R
import com.xiaokesong.checkindaily.domain.HabitDayItem

/**
 * <summary>
 * 任务行卡片：图标、名称、连续天数、打卡钮，可选更多菜单。
 * </summary>
 */
@Composable
fun HabitCard(
    item: HabitDayItem, // 当日状态
    checkEnabled: Boolean, // 是否允许打卡
    onToggle: () -> Unit, // 打卡/取消
    onOpenDetail: () -> Unit, // 进入详情
    modifier: Modifier = Modifier, // 外部修饰
    makeupHint: Boolean = false, // 是否显示补卡提示
    showMenu: Boolean = false, // 是否显示更多
    canMoveUp: Boolean = false, // 可上移
    canMoveDown: Boolean = false, // 可下移
    onEdit: (() -> Unit)? = null, // 编辑
    onMoveUp: (() -> Unit)? = null, // 上移
    onMoveDown: (() -> Unit)? = null, // 下移
    onDelete: (() -> Unit)? = null, // 删除
) {
    var menuOpen by remember { mutableStateOf(false) } // 菜单展开
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HabitIconBadge(iconKey = item.habit.iconKey, colorArgb = item.habit.colorArgb) // 左侧图标
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.habit.name, // 名称
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                val subtitle = buildString {
                    append(stringResource(R.string.streak_days, item.streak)) // 连续天数
                    if (makeupHint && item.isMakeup) {
                        append(" · ")
                        append(stringResource(R.string.makeup_tag)) // 补卡标记
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (showMenu) {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_detail)) },
                        onClick = {
                            menuOpen = false
                            onOpenDetail()
                        },
                    )
                    if (onEdit != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_edit)) },
                            onClick = {
                                menuOpen = false
                                onEdit()
                            },
                        )
                    }
                    if (onMoveUp != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_move_up)) },
                            enabled = canMoveUp,
                            onClick = {
                                menuOpen = false
                                onMoveUp()
                            },
                        )
                    }
                    if (onMoveDown != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_move_down)) },
                            enabled = canMoveDown,
                            onClick = {
                                menuOpen = false
                                onMoveDown()
                            },
                        )
                    }
                    if (onDelete != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_delete)) },
                            onClick = {
                                menuOpen = false
                                onDelete()
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            CheckCircleButton(checked = item.checked, enabled = checkEnabled, onClick = onToggle) // 打卡
        }
    }
}
