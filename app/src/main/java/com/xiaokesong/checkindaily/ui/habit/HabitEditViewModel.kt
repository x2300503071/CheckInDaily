package com.xiaokesong.checkindaily.ui.habit

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import com.xiaokesong.checkindaily.domain.Habit
import com.xiaokesong.checkindaily.domain.HabitColors
import com.xiaokesong.checkindaily.domain.HabitIcon
import com.xiaokesong.checkindaily.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * <summary>
 * 新建/编辑任务表单状态。
 * </summary>
 */
data class HabitEditUiState(
    val isEdit: Boolean = false, // 是否编辑已有任务
    val name: String = "", // 名称
    val iconKey: String = HabitIcon.CUSTOM.key, // 图标
    val colorArgb: Int = HabitColors.presets.first().toArgb(), // 颜色
    val weekdaysMask: Int = CheckInCalculator.ALL_WEEKDAYS, // 重复星期
    val reminderEnabled: Boolean = false, // 提醒开关
    val reminderHour: Int = 9, // 提醒时
    val reminderMinute: Int = 0, // 提醒分
    val loaded: Boolean = false, // 是否加载完成
    val finished: Boolean = false, // 保存或删除后关闭页
    val errorMessage: String? = null, // 校验错误
)

/**
 * <summary>
 * 任务新建与编辑。
 * </summary>
 */
class HabitEditViewModel(
    private val habitId: Long, // <=0 表示新建
    private val repository: HabitRepository, // 仓库
    private val reminderScheduler: ReminderScheduler, // 提醒
) : ViewModel() {
    /** 表单状态。 */ private val _uiState = MutableStateFlow(
        HabitEditUiState(isEdit = habitId > 0L),
    )
    /** 对外只读状态。 */ val uiState: StateFlow<HabitEditUiState> = _uiState.asStateFlow()

    init {
        if (habitId > 0L) {
            viewModelScope.launch { loadExisting() } // 编辑态加载
        } else {
            _uiState.update { it.copy(loaded = true) } // 新建可直接填
        }
    }

    /**
     * <summary>
     * 用模板填充表单（仅新建时使用）。
     * </summary>
     */
    fun applyTemplate(name: String, iconKey: String, colorArgb: Int) {
        _uiState.update {
            it.copy(name = name, iconKey = iconKey, colorArgb = colorArgb, errorMessage = null)
        }
    }

    /**
     * <summary>
     * 更新名称。
     * </summary>
     */
    fun updateName(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    /**
     * <summary>
     * 更新图标。
     * </summary>
     */
    fun updateIcon(key: String) {
        _uiState.update { it.copy(iconKey = key) }
    }

    /**
     * <summary>
     * 更新颜色。
     * </summary>
     */
    fun updateColor(argb: Int) {
        _uiState.update { it.copy(colorArgb = argb) }
    }

    /**
     * <summary>
     * 切换某一星期的重复。
     * </summary>
     */
    fun toggleWeekday(bit: Int) {
        _uiState.update { state ->
            val next = state.weekdaysMask xor bit // 翻转该位
            val mask = if (next == 0) state.weekdaysMask else next // 至少保留一天
            state.copy(weekdaysMask = mask)
        }
    }

    /**
     * <summary>
     * 开关提醒。
     * </summary>
     */
    fun updateReminderEnabled(enabled: Boolean) {
        _uiState.update { it.copy(reminderEnabled = enabled) }
    }

    /**
     * <summary>
     * 更新提醒时刻。
     * </summary>
     */
    fun updateReminderTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(reminderHour = hour, reminderMinute = minute) }
    }

    /**
     * <summary>
     * 保存任务并同步闹钟。
     * </summary>
     */
    fun save() {
        val state = _uiState.value // 当前表单
        val name = state.name.trim() // 去空白
        if (name.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "请填写任务名称") }
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis() // 创建时间
            if (habitId > 0L) {
                val existing = repository.getHabit(habitId) ?: return@launch
                val updated = existing.copy(
                    name = name,
                    iconKey = state.iconKey,
                    colorArgb = state.colorArgb,
                    weekdaysMask = state.weekdaysMask,
                    reminderEnabled = state.reminderEnabled,
                    reminderHour = state.reminderHour,
                    reminderMinute = state.reminderMinute,
                )
                repository.updateHabit(updated)
                reminderScheduler.sync(updated)
            } else {
                val createdId = repository.createHabit(
                    Habit(
                        id = 0L,
                        name = name,
                        iconKey = state.iconKey,
                        colorArgb = state.colorArgb,
                        weekdaysMask = state.weekdaysMask,
                        reminderEnabled = state.reminderEnabled,
                        reminderHour = state.reminderHour,
                        reminderMinute = state.reminderMinute,
                        sortOrder = 0,
                        archived = false,
                        createdAt = now,
                    ),
                )
                val saved = repository.getHabit(createdId)
                if (saved != null) reminderScheduler.sync(saved)
            }
            _uiState.update { it.copy(finished = true) }
        }
    }

    /**
     * <summary>
     * 归档任务。
     * </summary>
     */
    fun delete() {
        if (habitId <= 0L) return
        viewModelScope.launch {
            repository.archiveHabit(habitId)
            reminderScheduler.cancel(habitId)
            _uiState.update { it.copy(finished = true) }
        }
    }

    /**
     * <summary>
     * 加载已有任务到表单。
     * </summary>
     */
    private suspend fun loadExisting() {
        val habit = repository.getHabit(habitId) ?: return // 找不到则保持空白
        _uiState.update {
            it.copy(
                isEdit = true,
                name = habit.name,
                iconKey = habit.iconKey,
                colorArgb = habit.colorArgb,
                weekdaysMask = habit.weekdaysMask,
                reminderEnabled = habit.reminderEnabled,
                reminderHour = habit.reminderHour,
                reminderMinute = habit.reminderMinute,
                loaded = true,
            )
        }
    }
}
