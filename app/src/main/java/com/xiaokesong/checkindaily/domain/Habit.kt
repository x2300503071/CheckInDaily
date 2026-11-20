package com.xiaokesong.checkindaily.domain

import java.time.LocalDate
import java.time.ZoneId

/**
 * <summary>
 * 打卡任务领域模型。
 * </summary>
 */
data class Habit(
    val id: Long, // 主键
    val name: String, // 任务名称
    val iconKey: String, // 图标 key，对应 drawable 占位
    val colorArgb: Int, // 圆形色底
    val weekdaysMask: Int, // 周一到周日位掩码，bit0=周一
    val reminderEnabled: Boolean, // 是否开启本地提醒
    val reminderHour: Int, // 提醒小时 0-23
    val reminderMinute: Int, // 提醒分钟 0-59
    val sortOrder: Int, // 列表排序，越小越靠前
    val archived: Boolean, // 软删除标记
    val createdAt: Long, // 创建时间毫秒
) {
    /** 创建日期（系统时区）。 */ val createdDate: LocalDate
        get() = java.time.Instant.ofEpochMilli(createdAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDate() // 任务生效起始日
}

/**
 * <summary>
 * 单次打卡记录领域模型。
 * </summary>
 */
data class CheckInRecord(
    val id: Long, // 主键
    val habitId: Long, // 所属任务
    val date: LocalDate, // 打卡对应的本地日期
    val checkedAt: Long, // 实际打卡时间毫秒
    val isMakeup: Boolean, // 是否补卡
    val note: String, // 可选备忘
)

/**
 * <summary>
 * 首页/日历共用的任务行状态。
 * </summary>
 */
data class HabitDayItem(
    val habit: Habit, // 任务
    val checked: Boolean, // 当日是否已打卡
    val streak: Int, // 当前连续天数
    val isMakeup: Boolean, // 当日记录是否为补卡
)
