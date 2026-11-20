package com.xiaokesong.checkindaily.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * <summary>
 * 本地日期与展示文案的格式化工具。
 * </summary>
 */
object DateFormats {
    /** 数据库存储使用的 ISO 日期格式。 */ val iso: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE // yyyy-MM-dd
    /** 中文区域。 */ private val zh: Locale = Locale.CHINA // 用于星期与月份文案

    /**
     * <summary>
     * 将 LocalDate 转为 yyyy-MM-dd 字符串。
     * </summary>
     */
    fun toStorage(date: LocalDate): String = date.format(iso) // 存储用日期文本

    /**
     * <summary>
     * 将 yyyy-MM-dd 解析为 LocalDate。
     * </summary>
     */
    fun fromStorage(value: String): LocalDate = LocalDate.parse(value, iso) // 解析后的日期

    /**
     * <summary>
     * 首页顶部日期，例如「9月9日 星期三」。
     * </summary>
     */
    fun homeHeader(date: LocalDate): String {
        val monthDay = "${date.monthValue}月${date.dayOfMonth}日" // 月日
        val week = date.dayOfWeek.getDisplayName(TextStyle.FULL, zh) // 星期几
        return "$monthDay  $week"
    }

    /**
     * <summary>
     * 日历标题，例如「2026年9月」。
     * </summary>
     */
    fun yearMonthTitle(year: Int, month: Int): String = "${year}年${month}月" // 年月标题
}
