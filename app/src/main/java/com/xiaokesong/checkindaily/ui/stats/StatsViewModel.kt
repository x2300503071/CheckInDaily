package com.xiaokesong.checkindaily.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import com.xiaokesong.checkindaily.domain.Habit
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/**
 * <summary>
 * 统计页中单个任务的排行信息。
 * </summary>
 */
data class HabitRank(
    val habit: Habit, // 任务
    val streak: Int, // 连续天数
    val monthDone: Int, // 本月完成
    val monthDue: Int, // 本月应打
    val monthRate: Float, // 本月完成率
)

/**
 * <summary>
 * 统计总览 UI 状态。
 * </summary>
 */
data class StatsUiState(
    val weekRate: Float = 0f, // 本周完成率
    val weekDone: Int = 0, // 本周完成次数
    val weekDue: Int = 0, // 本周应打次数
    val monthRate: Float = 0f, // 本月完成率
    val monthDone: Int = 0,
    val monthDue: Int = 0,
    val overallStreak: Int = 0, // 连续完美天数
    val rankings: List<HabitRank> = emptyList(), // 任务排行
    val isEmpty: Boolean = true, // 无任务
)

/**
 * <summary>
 * 本周/本月完成率、连续天数与任务排行。
 * </summary>
 */
class StatsViewModel(
    repository: HabitRepository, // 数据仓库
) : ViewModel() {
    /** 统计状态。 */ val uiState: StateFlow<StatsUiState> = combine(
        repository.observeActiveHabits(),
        repository.observeAllRecords(),
    ) { habits, records ->
        val today = LocalDate.now() // 今天
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) // 本周一
        val monthStart = YearMonth.from(today).atDay(1) // 月初
        val (weekDone, weekDue) = CheckInCalculator.completionRate(habits, records, weekStart, today, today)
        val (monthDone, monthDue) = CheckInCalculator.completionRate(habits, records, monthStart, today, today)
        val rankings = habits.map { habit ->
            val checkedDates = records.filter { it.habitId == habit.id }.map { it.date }.toSet()
            val (done, due) = CheckInCalculator.completionRate(listOf(habit), records, monthStart, today, today)
            HabitRank(
                habit = habit,
                streak = CheckInCalculator.habitStreak(habit, checkedDates, today),
                monthDone = done,
                monthDue = due,
                monthRate = if (due == 0) 0f else done.toFloat() / due.toFloat(),
            )
        }.sortedByDescending { it.streak } // 连续天数高的在前
        StatsUiState(
            weekRate = rate(weekDone, weekDue),
            weekDone = weekDone,
            weekDue = weekDue,
            monthRate = rate(monthDone, monthDue),
            monthDone = monthDone,
            monthDue = monthDue,
            overallStreak = CheckInCalculator.overallStreak(habits, records, today),
            rankings = rankings,
            isEmpty = habits.isEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    /**
     * <summary>
     * 计算 0~1 完成率。
     * </summary>
     */
    private fun rate(done: Int, due: Int): Float =
        if (due == 0) 0f else done.toFloat() / due.toFloat() // 避免除零
}
