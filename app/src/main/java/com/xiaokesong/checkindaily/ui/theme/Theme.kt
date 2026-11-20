package com.xiaokesong.checkindaily.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 浅色固定品牌色，关闭系统动态取色以免变成紫色。 */ private val LightColors = lightColorScheme(
    primary = BrandGreen, // 主色
    onPrimary = Color.White, // 主色上的字
    primaryContainer = Color(0xFFD8F3E9), // 浅容器
    onPrimaryContainer = BrandGreenDark, // 容器字
    secondary = BrandGreenDark, // 次色
    onSecondary = Color.White,
    background = AppBackground, // 页背景
    onBackground = TextPrimary,
    surface = CardWhite, // 卡片
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEEF1F4),
    onSurfaceVariant = TextSecondary,
    outline = UncheckedBorder,
    error = Color(0xFFD64545),
    tertiary = MakeupAmber,
    onTertiary = Color.White,
)

/** 深色方案，仍使用绿色品牌。 */ private val DarkColors = darkColorScheme(
    primary = BrandGreenLight,
    onPrimary = Color(0xFF00382B),
    primaryContainer = BrandGreenDark,
    onPrimaryContainer = Color(0xFFD8F3E9),
    secondary = BrandGreenLight,
    onSecondary = Color(0xFF00382B),
    background = DarkBackground,
    onBackground = Color(0xFFF2F4F3),
    surface = DarkCard,
    onSurface = Color(0xFFF2F4F3),
    surfaceVariant = Color(0xFF2A2E2C),
    onSurfaceVariant = Color(0xFFB3B8B5),
    outline = Color(0xFF3E4441),
    error = Color(0xFFFF8A80),
    tertiary = Color(0xFFFFCC66),
    onTertiary = Color(0xFF3D2E00),
)

/** 卡片大圆角。 */ private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), // 小标签
    small = RoundedCornerShape(12.dp), // 芯片
    medium = RoundedCornerShape(16.dp), // 卡片
    large = RoundedCornerShape(20.dp), // 弹层
)

/**
 * <summary>
 * 应用主题：简约扁平、固定绿色，不跟随壁纸取色。
 * </summary>
 */
@Composable
fun CheckInTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // 是否深色
    content: @Composable () -> Unit, // 页面内容
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors // 按系统深浅切换
    MaterialTheme(
        colorScheme = colorScheme, // 色板
        typography = Typography, // 字体
        shapes = AppShapes, // 圆角
        content = content, // 内容
    )
}
