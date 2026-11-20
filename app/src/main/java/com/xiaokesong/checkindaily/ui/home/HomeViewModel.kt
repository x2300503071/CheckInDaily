package com.xiaokesong.checkindaily.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import com.xiaokesong.checkindaily.domain.DateFormats
import com.xiaokesong.checkindaily.domain.HabitDayItem
import com.xiaokesong.checkindaily.reminder.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * <summary>
 * 今日页 UI 状态。
 * </summary>
 */
data class HomeUiState(
    val dateLabel: String = "", // 顶部日期文案
    val completedCount: Int = 0, // 已完成数
    val totalCount: Int = 0, // 应打数
    val items: List<HabitDayItem> = emptyList(), // 今日清单
    val hasAnyHabit: Boolean = false, // 是否已创建过任务（含今日不排班）
)

/**
 * <summary>
 * 今日清单：打卡、排序、归档。
 * </summary>
 */
class HomeViewModel(
    private val repository: HabitRepository, // 数据仓库
    private val reminderScheduler: ReminderScheduler, // 提醒调度
) : ViewModel() {
    /** 今日页状态。 */ val uiState: StateFlow<HomeUiState> = combine(
        repository.observeActiveHabits(),
        repository.observeAllRecords(),
    ) { habits, records ->
        val today = LocalDate.now() // 今天
        val due = CheckInCalculator.dueHabits(habits, today) // 今日到期
        val items = due.map { habit ->
            val record = records.find { it.habitId == habit.id && it.date == today } // 今日记录
            val checkedDates = records.filter { it.habitId == habit.id }.map { it.date }.toSet() // 历史日期
            HabitDayItem(
                habit = habit,
                checked = record != null,
                streak = CheckInCalculator.habitStreak(habit, checkedDates, today),
                isMakeup = record?.isMakeup == true,
            )
        }
        HomeUiState(
            dateLabel = DateFormats.homeHeader(today),
            completedCount = items.count { it.checked },
            totalCount = items.size,
            items = items,
            hasAnyHabit = habits.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /**
     * <summary>
     * 切换今日打卡。
     * </summary>
     */
    fun toggle(habitId: Long) {
        viewModelScope.launch {
            val today = LocalDate.now() // 今天
            repository.toggleCheckIn(habitId, today, today)
        }
    }

    /**
     * <summary>
     * 按今日可见列表上移或下移。
     * </summary>
     */
    fun move(habitId: Long, delta: Int) {
        viewModelScope.launch {
            val items = uiState.value.items // 今日可见
            val index = items.indexOfFirst { it.habit.id == habitId } // 当前位置
            val target = index + delta // 目标
            if (index < 0 || target !in items.indices) return@launch
            repository.swapSortOrder(items[index].habit.id, items[target].habit.id) // 交换
        }
    }

    /**
     * <summary>
     * 归档任务并取消提醒。
     * </summary>
     */
    fun archive(habitId: Long) {
        viewModelScope.launch {
            repository.archiveHabit(habitId) // 软删除
            reminderScheduler.cancel(habitId) // 去掉闹钟
        }
    }
}
