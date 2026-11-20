package com.xiaokesong.checkindaily.ui.navigation

/**
 * <summary>
 * 导航路由常量。
 * </summary>
 */
object Routes {
    const val HOME: String = "home" // 今日
    const val CALENDAR: String = "calendar" // 日历
    const val STATS: String = "stats" // 统计
    const val HABIT_EDIT: String = "habit_edit?habitId={habitId}" // 编辑
    const val HABIT_DETAIL: String = "habit_detail/{habitId}" // 详情

    /**
     * <summary>
     * 生成编辑页路由，新建传 -1。
     * </summary>
     */
    fun habitEdit(habitId: Long = -1L): String = "habit_edit?habitId=$habitId"

    /**
     * <summary>
     * 生成详情页路由。
     * </summary>
     */
    fun habitDetail(habitId: Long): String = "habit_detail/$habitId"
}
