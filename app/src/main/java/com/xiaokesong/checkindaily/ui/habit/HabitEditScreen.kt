package com.xiaokesong.checkindaily.ui.habit

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaokesong.checkindaily.R
import com.xiaokesong.checkindaily.domain.HabitColors
import com.xiaokesong.checkindaily.domain.HabitIcon
import com.xiaokesong.checkindaily.domain.HabitTemplates
import com.xiaokesong.checkindaily.ui.LocalAppContainer
import com.xiaokesong.checkindaily.ui.SimpleViewModelFactory
import com.xiaokesong.checkindaily.ui.components.HabitIconBadge
import java.util.Locale

/**
 * <summary>
 * 新建或编辑打卡任务。
 * </summary>
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditScreen(
    habitId: Long, // <=0 新建
    onFinished: () -> Unit, // 保存/删除/返回后关闭
) {
    val container = LocalAppContainer.current // 依赖
    val viewModel: HabitEditViewModel = viewModel(
        factory = SimpleViewModelFactory {
            HabitEditViewModel(habitId, container.repository, container.reminderScheduler)
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() } // 错误提示
    val context = LocalContext.current // 权限与闹钟设置
    var showTimePicker by remember { mutableStateOf(false) } // 时间选择
    var confirmDelete by remember { mutableStateOf(false) } // 删除确认
    val weekdayLabels = stringArrayResource(R.array.weekdays_full) // 周一到周日

    val notifyPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) viewModel.updateReminderEnabled(false) // 拒绝则关提醒
    }

    LaunchedEffect(state.finished) {
        if (state.finished) onFinished() // 保存成功关闭
    }
    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage ?: return@LaunchedEffect
        snackbar.showSnackbar(message)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = stringResource(if (state.isEdit) R.string.edit_habit else R.string.add_habit),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onFinished) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { inner ->
        if (!state.loaded) return@Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            if (!state.isEdit) {
                Text(text = stringResource(R.string.templates), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitTemplates.all().forEach { template ->
                        AssistChip(
                            onClick = { viewModel.applyTemplate(template.name, template.iconKey, template.colorArgb) },
                            label = { Text(template.name) },
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::updateName,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.habit_name)) },
            )
            Spacer(Modifier.height(20.dp))
            Text(text = stringResource(R.string.pick_icon), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HabitIcon.entries.forEach { icon ->
                    val selected = state.iconKey == icon.key // 是否选中
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { viewModel.updateIcon(icon.key) }
                            .padding(3.dp),
                    ) {
                        HabitIconBadge(iconKey = icon.key, colorArgb = state.colorArgb, size = 48.dp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(text = stringResource(R.string.pick_color), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HabitColors.presets.forEach { color ->
                    val argb = color.toArgbCompat() // 转 int
                    val selected = state.colorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { viewModel.updateColor(argb) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(text = stringResource(R.string.repeat_weekdays), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                weekdayLabels.forEachIndexed { index, label ->
                    val bit = 1 shl index // 周一为 bit0
                    val selected = (state.weekdaysMask and bit) != 0
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.toggleWeekday(bit) },
                        label = { Text(label) },
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.reminder_switch), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.reminder_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.reminderEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val alarmManager = context.getSystemService(AlarmManager::class.java)
                            if (!alarmManager.canScheduleExactAlarms()) {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM),
                                )
                            }
                        }
                        viewModel.updateReminderEnabled(enabled)
                    },
                )
            }
            if (state.reminderEnabled) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { showTimePicker = true }) {
                    Text(
                        text = stringResource(
                            R.string.reminder_time,
                            String.format(Locale.CHINA, "%02d:%02d", state.reminderHour, state.reminderMinute),
                        ),
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_save))
            }
            if (state.isEdit) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateReminderTime(pickerState.hour, pickerState.minute)
                    showTimePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            title = { Text(stringResource(R.string.pick_time)) },
            text = { TimePicker(state = pickerState) },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message, state.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete()
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/**
 * <summary>
 * 将 Compose Color 转为 ARGB Int，避免直接依赖 toArgb 在部分预览环境的差异。
 * </summary>
 */
private fun Color.toArgbCompat(): Int {
    val a = (alpha * 255).toInt() // 透明
    val r = (red * 255).toInt() // 红
    val g = (green * 255).toInt() // 绿
    val b = (blue * 255).toInt() // 蓝
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
