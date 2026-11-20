package com.xiaokesong.checkindaily.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * <summary>
 * 校验连续天数、应打判断与补卡窗口。
 * </summary>
 */
class CheckInCalculatorTest {
    /** 固定今天，避免测试跨日。 */ private val today: LocalDate = LocalDate.of(2026, 9, 9) // 周三

    /**
     * <summary>
     * 构造一个每天都打的测试任务。
     * </summary>
     */
    private fun habit(): Habit = Habit(
        id = 1L, // id
        name = "读书", // 名称
        iconKey = "book", // 图标
        colorArgb = 0xFF2F9B7A.toInt(), // 色
        weekdaysMask = CheckInCalculator.ALL_WEEKDAYS, // 每天
        reminderEnabled = false, // 无提醒
        reminderHour = 9, // 时
        reminderMinute = 0, // 分
        sortOrder = 0, // 序
        archived = false, // 未归档
        createdAt = LocalDate.of(2026, 8, 1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(), // 创建日
    )

    @Test
    fun canModify_withinThirtyDays() {
        assertTrue(CheckInCalculator.canModify(today.minusDays(30), today)) // 窗口边界
        assertFalse(CheckInCalculator.canModify(today.minusDays(31), today)) // 超窗
        assertFalse(CheckInCalculator.canModify(today.plusDays(1), today)) // 未来
    }

    @Test
    fun streak_skipsTodayIfUnchecked() {
        val checked = setOf(today.minusDays(1), today.minusDays(2)) // 昨前天已打
        val streak = CheckInCalculator.habitStreak(habit(), checked, today) // 今天未打
        assertEquals(2, streak)
    }

    @Test
    fun streak_includesTodayWhenChecked() {
        val checked = setOf(today, today.minusDays(1)) // 今昨已打
        val streak = CheckInCalculator.habitStreak(habit(), checked, today)
        assertEquals(2, streak)
    }
}
