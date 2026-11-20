package com.xiaokesong.checkindaily.ui.habit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import com.xiaokesong.checkindaily.domain.Habit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth

/**
 * <summary>
 * 任务详情热力与统计。
 * </summary>
 */
data class HabitDetailUiState(
    val habit: Habit? = null, // 任务，可能已删除
    val yearMonth: YearMonth = YearMonth.now(), // 热力月份
    val today: LocalDate = LocalDate.now(), // 今天
    val streak: Int = 0, // 连续天数
    val monthDone: Int = 0, // 当月完成
    val monthDue: Int = 0, // 当月应打
    val monthRate: Float = 0f, // 当月完成率
    val dayRatios: Map<LocalDate, Float> = emptyMap(), // 热力：1 正常、0.45 补卡、0 未打
    val makeupDays: Set<LocalDate> = emptySet(), // 补卡日
)

/**
 * <summary>
 * 单个任务的月历热力与完成率。
 * </summary>
 */
class HabitDetailViewModel(
    habitId: Long, // 任务 id
    repository: HabitRepository, // 仓库
) : ViewModel() {
    /** 热力月份。 */ private val yearMonth = MutableStateFlow(YearMonth.now()) // 当前月

    /** 详情状态。 */ val uiState: StateFlow<HabitDetailUiState> = combine(
        yearMonth,
        repository.observeHabit(habitId),
        repository.observeRecordsByHabit(habitId),
    ) { ym, habit, records ->
        val today = LocalDate.now() // 今天
        if (habit == null) {
            return@combine HabitDetailUiState(yearMonth = ym, today = today)
        }
        val checkedDates = records.map { it.date }.toSet() // 已打日期
        val (checked, makeup, scheduled) = CheckInCalculator.monthHeatmap(habit, records, ym)
        val ratios = mutableMapOf<LocalDate, Float>() // 热力值
        scheduled.forEach { date ->
            ratios[date] = when {
                date.isAfter(today) -> 0f // 未来不点亮
                date in makeup -> 0.45f // 补卡较浅
                date in checked -> 1f // 正常打卡
                else -> 0f // 未打
            }
        }
        val monthStart = ym.atDay(1) // 月初
        val monthEnd = ym.atEndOfMonth() // 月末
        val (done, due) = CheckInCalculator.completionRate(
            listOf(habit),
            records,
            monthStart,
            monthEnd,
            today,
        )
        HabitDetailUiState(
            habit = habit,
            yearMonth = ym,
            today = today,
            streak = CheckInCalculator.habitStreak(habit, checkedDates, today),
            monthDone = done,
            monthDue = due,
            monthRate = if (due == 0) 0f else done.toFloat() / due.toFloat(),
            dayRatios = ratios,
            makeupDays = makeup,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitDetailUiState())

    /**
     * <summary>
     * 热力日历上一月。
     * </summary>
     */
    fun previousMonth() {
        yearMonth.update { it.minusMonths(1) }
    }

    /**
     * <summary>
     * 热力日历下一月。
     * </summary>
     */
    fun nextMonth() {
        yearMonth.update { it.plusMonths(1) }
    }
}
