package com.xiaokesong.checkindaily.domain

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.xiaokesong.checkindaily.R

/**
 * <summary>
 * 打卡项目内置图标。后续可用同名 PNG 替换 drawable 资源，无需改业务 key。
 * </summary>
 */
enum class HabitIcon(
    val key: String, // 持久化用的图标 key
    val label: String, // 编辑页展示名称
    @param:DrawableRes val drawableRes: Int, // 占位矢量图资源
) {
    BOOK("book", "读书", R.drawable.ic_habit_book), // 读书
    FOREST("forest", "蚂蚁森林", R.drawable.ic_habit_forest), // 收能量
    CODE("code", "力扣算法", R.drawable.ic_habit_code), // 刷题
    SPORT("sport", "运动", R.drawable.ic_habit_sport), // 运动
    WATER("water", "喝水", R.drawable.ic_habit_water), // 喝水
    SLEEP("sleep", "早睡", R.drawable.ic_habit_sleep), // 早睡
    CUSTOM("custom", "自定义", R.drawable.ic_habit_custom); // 默认

    companion object {
        /**
         * <summary>
         * 按 key 查找图标，未知 key 回退到自定义。
         * </summary>
         */
        fun fromKey(key: String): HabitIcon =
            entries.firstOrNull { it.key == key } ?: CUSTOM // 找不到则用默认星标
    }
}

/**
 * <summary>
 * 编辑页可选的任务主题色。
 * </summary>
 */
object HabitColors {
    /** 可选色板。 */ val presets: List<Color> = listOf(
        Color(0xFF2F9B7A), // 主绿
        Color(0xFF4C8DFF), // 蓝
        Color(0xFFF5A524), // 橙
        Color(0xFF7B6CFF), // 紫
        Color(0xFF2BB3C0), // 青
        Color(0xFFF07167), // 珊瑚
        Color(0xFF5C6BC0), // 靛蓝
    )

    /**
     * <summary>
     * 取色板中的颜色，越界时回退主绿。
     * </summary>
     */
    fun at(index: Int): Color = presets.getOrElse(index) { presets.first() } // 安全取色
}
