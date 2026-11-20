package com.xiaokesong.checkindaily.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import com.xiaokesong.checkindaily.domain.HabitDayItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * <summary>
 * 日历页 UI 状态。
 * </summary>
 */
data class CalendarUiState(
    val yearMonth: YearMonth = YearMonth.now(), // 当前展示月
    val selectedDate: LocalDate = LocalDate.now(), // 选中日
    val today: LocalDate = LocalDate.now(), // 今天
    val canModify: Boolean = true, // 选中日是否可打卡/补卡
    val dayRatios: Map<LocalDate, Float> = emptyMap(), // 完成度
    val makeupDays: Set<LocalDate> = emptySet(), // 含补卡的日期
    val items: List<HabitDayItem> = emptyList(), // 选中日清单
    val completedCount: Int = 0, // 选中日完成数
    val totalCount: Int = 0, // 选中日应打数
)

/**
 * <summary>
 * 月历回看与 30 天内补卡。
 * </summary>
 */
class CalendarViewModel(
    private val repository: HabitRepository, // 数据仓库
) : ViewModel() {
    /** 当前月。 */ private val yearMonth = MutableStateFlow(YearMonth.now()) // 月份
    /** 选中日。 */ private val selectedDate = MutableStateFlow(LocalDate.now()) // 日期

    /** 日历页状态。 */ val uiState: StateFlow<CalendarUiState> = combine(
        yearMonth,
        selectedDate,
        repository.observeActiveHabits(),
        repository.observeAllRecords(),
    ) { ym, selected, habits, records ->
        val today = LocalDate.now() // 今天
        val ratios = mutableMapOf<LocalDate, Float>() // 完成度表
        val makeupDays = mutableSetOf<LocalDate>() // 补卡日
        val last = ym.atEndOfMonth() // 月末
        var day = ym.atDay(1) // 遍历
        while (!day.isAfter(last)) {
            val ratio = CheckInCalculator.dayRatio(habits, records, day) // 当日比例
            if (ratio != null) ratios[day] = ratio
            if (records.any { it.date == day && it.isMakeup }) makeupDays.add(day)
            day = day.plusDays(1)
        }
        val due = CheckInCalculator.dueHabits(habits, selected) // 选中日到期
        val items = due.map { habit ->
            val record = records.find { it.habitId == habit.id && it.date == selected }
            val checkedDates = records.filter { it.habitId == habit.id }.map { it.date }.toSet()
            HabitDayItem(
                habit = habit,
                checked = record != null,
                streak = CheckInCalculator.habitStreak(habit, checkedDates, today),
                isMakeup = record?.isMakeup == true,
            )
        }
        CalendarUiState(
            yearMonth = ym,
            selectedDate = selected,
            today = today,
            canModify = CheckInCalculator.canModify(selected, today),
            dayRatios = ratios,
            makeupDays = makeupDays,
            items = items,
            completedCount = items.count { it.checked },
            totalCount = items.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    /**
     * <summary>
     * 切换到上一月。
     * </summary>
     */
    fun previousMonth() {
        yearMonth.update { it.minusMonths(1) } // 减一月
        alignSelectionToMonth()
    }

    /**
     * <summary>
     * 切换到下一月。
     * </summary>
     */
    fun nextMonth() {
        yearMonth.update { it.plusMonths(1) } // 加一月
        alignSelectionToMonth()
    }

    /**
     * <summary>
     * 选中某一天。
     * </summary>
     */
    fun select(date: LocalDate) {
        selectedDate.value = date // 更新日期
        yearMonth.value = YearMonth.from(date) // 同步月份
    }

    /**
     * <summary>
     * 切换选中日某任务的打卡（含补卡）。
     * </summary>
     */
    fun toggle(habitId: Long) {
        viewModelScope.launch {
            val date = selectedDate.value // 目标日
            repository.toggleCheckIn(habitId, date, LocalDate.now())
        }
    }

    /**
     * <summary>
     * 翻月后若选中日不在当月，则改到该月 1 号。
     * </summary>
     */
    private fun alignSelectionToMonth() {
        val ym = yearMonth.value // 当前月
        val selected = selectedDate.value // 当前选中
        if (YearMonth.from(selected) != ym) {
            selectedDate.value = ym.atDay(1) // 回到月初
        }
    }
}
