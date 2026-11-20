package com.xiaokesong.checkindaily.domain

import androidx.compose.ui.graphics.toArgb

/**
 * <summary>
 * 新建任务时的快捷模板，不会自动写入数据库。
 * </summary>
 */
data class HabitTemplate(
    val name: String, // 模板名称
    val iconKey: String, // 对应 HabitIcon.key
    val colorArgb: Int, // 默认主题色
)

/**
 * <summary>
 * 提供内置打卡模板列表。
 * </summary>
 */
object HabitTemplates {
    /**
     * <summary>
     * 返回常用每日任务模板，前三项对应用户提到的必做事项。
     * </summary>
     */
    fun all(): List<HabitTemplate> = listOf(
        HabitTemplate("读书", HabitIcon.BOOK.key, HabitColors.presets[0].toArgb()), // 读书
        HabitTemplate("蚂蚁森林收能量", HabitIcon.FOREST.key, HabitColors.presets[1].toArgb()), // 收能量
        HabitTemplate("力扣每日算法", HabitIcon.CODE.key, HabitColors.presets[6].toArgb()), // 刷题
        HabitTemplate("运动", HabitIcon.SPORT.key, HabitColors.presets[2].toArgb()), // 运动
        HabitTemplate("喝水", HabitIcon.WATER.key, HabitColors.presets[4].toArgb()), // 喝水
        HabitTemplate("早睡", HabitIcon.SLEEP.key, HabitColors.presets[5].toArgb()), // 早睡
    )
}
