package com.xiaokesong.checkindaily.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * <summary>
 * 打卡任务表实体。
 * </summary>
 */
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // 主键
    val name: String, // 任务名称
    val iconKey: String, // 图标 key
    val colorArgb: Int, // 主题色 ARGB
    val weekdaysMask: Int, // 星期掩码
    val reminderEnabled: Boolean, // 是否提醒
    val reminderHour: Int, // 提醒小时
    val reminderMinute: Int, // 提醒分钟
    val sortOrder: Int, // 排序
    val archived: Boolean, // 是否归档
    val createdAt: Long, // 创建时间
)
