package com.xiaokesong.checkindaily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaokesong.checkindaily.R
import java.time.LocalDate
import java.time.YearMonth

/**
 * <summary>
 * 周一为一周起始的月历，用圆底深浅表示当日完成度。
 * </summary>
 */
@Composable
fun MonthCalendar(
    yearMonth: YearMonth, // 当前月
    selectedDate: LocalDate, // 选中日
    today: LocalDate, // 今天
    dayRatios: Map<LocalDate, Float>, // 完成比例，缺省表示无任务
    makeupDays: Set<LocalDate>, // 含补卡的日期
    onSelect: (LocalDate) -> Unit, // 选日
    modifier: Modifier = Modifier, // 外部修饰
) {
    val weekLabels = stringArrayResource(R.array.weekdays_short) // 一二三四五六日
    val firstDay = yearMonth.atDay(1) // 月初
    val offset = firstDay.dayOfWeek.value - 1 // 周一=0 的空白格
    val daysInMonth = yearMonth.lengthOfMonth() // 当月天数
    val cellCount = offset + daysInMonth // 格子总数
    val rows = (cellCount + 6) / 7 // 行数
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            weekLabels.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val index = row * 7 + col // 线性下标
                    val dayNum = index - offset + 1 // 日号
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (dayNum in 1..daysInMonth) {
                            val date = yearMonth.atDay(dayNum) // 该格日期
                            val ratio = dayRatios[date] // 完成度
                            val selected = date == selectedDate // 是否选中
                            val isFuture = date.isAfter(today) // 未来
                            val fill = when {
                                selected -> MaterialTheme.colorScheme.primary
                                ratio == null || isFuture -> Color.Transparent
                                ratio <= 0f -> Color.Transparent
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f + 0.72f * ratio)
                            }
                            val textColor = when {
                                selected -> MaterialTheme.colorScheme.onPrimary
                                date == today -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(fill)
                                        .clickable { onSelect(date) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = textColor,
                                        fontSize = 14.sp,
                                        fontWeight = if (date == today || selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                                if (date in makeupDays && !selected) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.tertiary),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
