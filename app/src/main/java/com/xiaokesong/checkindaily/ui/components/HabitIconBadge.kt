package com.xiaokesong.checkindaily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xiaokesong.checkindaily.domain.HabitIcon

/**
 * <summary>
 * 圆形色底 + 白色占位 icon，后续替换 drawable 即可换肤。
 * </summary>
 */
@Composable
fun HabitIconBadge(
    iconKey: String, // 图标 key
    colorArgb: Int, // 背景色
    modifier: Modifier = Modifier, // 外部修饰
    size: Dp = 44.dp, // 直径
) {
    val icon = HabitIcon.fromKey(iconKey) // 解析图标
    Box(
        modifier = modifier
            .size(size) // 圆形尺寸
            .clip(CircleShape)
            .background(Color(colorArgb)), // 色底
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon.drawableRes), // 占位矢量
            contentDescription = icon.label, // 无障碍
            tint = Color.White, // 白图标
            modifier = Modifier.size(size * 0.5f), // 内缩
        )
    }
}
