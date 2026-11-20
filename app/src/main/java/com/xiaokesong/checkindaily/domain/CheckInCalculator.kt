package com.xiaokesong.checkindaily.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * <summary>
 * 打卡进度、连续天数与补卡窗口的纯计算逻辑。
 * </summary>
 */
object CheckInCalculator {
    /** 周一到周日全选。 */ const val ALL_WEEKDAYS: Int = 0b1111111 // 7 位全 1
    /** 允许补卡的最长回溯天数（含今天）。 */ const val MAKEUP_WINDOW_DAYS: Long = 30L // 30 天窗口

    /**
     * <summary>
     * 返回日期对应的星期位，周一为最低位。
     * </summary>
     */
    fun bitFor(date: LocalDate): Int = 1 shl (date.dayOfWeek.value - 1) // ISO 周一=1

    /**
     * <summary>
     * 判断任务在指定日期是否需要打卡（已创建且命中星期掩码）。
     * </summary>
     */
    fun isDue(habit: Habit, date: LocalDate): Boolean {
        if (habit.archived) return false // 已归档不出现在清单
        if (date.isBefore(habit.createdDate)) return false // 创建前不计入
        return (habit.weekdaysMask and bitFor(date)) != 0 // 命中所选星期
    }

    /**
     * <summary>
     * 是否允许修改该日打卡：不能是未来，且在 30 天窗口内。
     * </summary>
     */
    fun canModify(date: LocalDate, today: LocalDate): Boolean {
        if (date.isAfter(today)) return false // 不允许提前打未来
        return ChronoUnit.DAYS.between(date, today) <= MAKEUP_WINDOW_DAYS // 含今天往前 30 天
    }

    /**
     * <summary>
     * 计算某任务当前连续打卡天数。今天未打则从昨天往前计。
     * </summary>
     */
    fun habitStreak(
        habit: Habit,
        checkedDates: Set<LocalDate>,
        today: LocalDate,
    ): Int {
        var cursor: LocalDate = today // 回溯游标
        if (isDue(habit, today) && today !in checkedDates) {
            cursor = today.minusDays(1) // 今天未完成时不中断已有连续
        }
        var count = 0 // 连续天数
        var guard = 0 // 防止死循环
        while (guard < 4000) {
            guard++
            if (cursor.isBefore(habit.createdDate)) break // 创建前结束
            if (isDue(habit, cursor)) {
                if (cursor in checkedDates) {
                    count++ // 该应打日已完成
                } else {
                    break // 中断
                }
            }
            cursor = cursor.minusDays(1) // 继续前一天
        }
        return count
    }

    /**
     * <summary>
     * 计算全员连续完美打卡天数：当天所有到期任务都完成才算一天。
     * </summary>
     */
    fun overallStreak(
        habits: List<Habit>,
        records: List<CheckInRecord>,
        today: LocalDate,
    ): Int {
        val checked: Set<Pair<Long, LocalDate>> = records.map { it.habitId to it.date }.toSet() // 打卡集合
        var cursor: LocalDate = today // 回溯游标
        if (!isDayComplete(habits, checked, today) && dueHabits(habits, today).isNotEmpty()) {
            cursor = today.minusDays(1) // 今天未完美时保留历史连续
        }
        var count = 0 // 连续天数
        var guard = 0 // 防止死循环
        while (guard < 4000) {
            guard++
            val due = dueHabits(habits, cursor) // 当日到期任务
            if (due.isNotEmpty()) {
                if (due.all { (it.id to cursor) in checked }) {
                    count++ // 当日全部完成
                } else {
                    break
                }
            }
            cursor = cursor.minusDays(1)
        }
        return count
    }

    /**
     * <summary>
     * 区间内完成率：完成次数 / 应打次数。
     * </summary>
     */
    fun completionRate(
        habits: List<Habit>,
        records: List<CheckInRecord>,
        start: LocalDate,
        end: LocalDate,
        today: LocalDate,
    ): Pair<Int, Int> {
        val checked: Set<Pair<Long, LocalDate>> = records.map { it.habitId to it.date }.toSet() // 打卡集合
        var dueCount = 0 // 应打次数
        var doneCount = 0 // 完成次数
        var date: LocalDate = start // 遍历日期
        while (!date.isAfter(end) && !date.isAfter(today)) {
            for (habit in habits) {
                if (isDue(habit, date)) {
                    dueCount++
                    if ((habit.id to date) in checked) doneCount++
                }
            }
            date = date.plusDays(1)
        }
        return doneCount to dueCount
    }

    /**
     * <summary>
     * 某日完成比例，无到期任务时返回 null。
     * </summary>
     */
    fun dayRatio(
        habits: List<Habit>,
        records: List<CheckInRecord>,
        date: LocalDate,
    ): Float? {
        val due = dueHabits(habits, date) // 当日到期
        if (due.isEmpty()) return null // 无任务
        val done = due.count { habit -> records.any { it.habitId == habit.id && it.date == date } } // 完成数
        return done.toFloat() / due.size.toFloat()
    }

    /**
     * <summary>
     * 生成某月热力所需的已打卡、补卡、应打日期集合。
     * </summary>
     */
    fun monthHeatmap(
        habit: Habit,
        records: List<CheckInRecord>,
        yearMonth: YearMonth,
    ): Triple<Set<LocalDate>, Set<LocalDate>, Set<LocalDate>> {
        val monthRecords = records.filter {
            it.habitId == habit.id && YearMonth.from(it.date) == yearMonth
        } // 当月该任务记录
        val checked = monthRecords.map { it.date }.toSet() // 已打卡日期
        val makeup = monthRecords.filter { it.isMakeup }.map { it.date }.toSet() // 补卡日期
        val scheduled = mutableSetOf<LocalDate>() // 应打日期
        var day = yearMonth.atDay(1) // 月初
        val last = yearMonth.atEndOfMonth() // 月末
        while (!day.isAfter(last)) {
            if (isDue(habit, day)) scheduled.add(day)
            day = day.plusDays(1)
        }
        return Triple(checked, makeup, scheduled)
    }

    /**
     * <summary>
     * 返回指定日期到期的任务。
     * </summary>
     */
    fun dueHabits(habits: List<Habit>, date: LocalDate): List<Habit> =
        habits.filter { isDue(it, date) } // 过滤到期项

    /**
     * <summary>
     * 当日是否全部完成。无到期任务视为未完成（不计入完美日）。
     * </summary>
     */
    private fun isDayComplete(
        habits: List<Habit>,
        checked: Set<Pair<Long, LocalDate>>,
        date: LocalDate,
    ): Boolean {
        val due = dueHabits(habits, date) // 到期列表
        if (due.isEmpty()) return false
        return due.all { (it.id to date) in checked }
    }
}
