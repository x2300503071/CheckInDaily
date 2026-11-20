package com.xiaokesong.checkindaily.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.xiaokesong.checkindaily.ui.theme.UncheckedBorder

/**
 * <summary>
 * 大热区打卡圆钮：未完成空心圆，完成实心勾。
 * </summary>
 */
@Composable
fun CheckCircleButton(
    checked: Boolean, // 是否已打卡
    enabled: Boolean, // 是否可点
    onClick: () -> Unit, // 切换回调
    modifier: Modifier = Modifier, // 外部修饰
) {
    val fill by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent, // 填充
        label = "checkFill",
    )
    val borderColor = if (checked) Color.Transparent else UncheckedBorder // 未完成描边
    Box(
        modifier = modifier
            .size(40.dp) // 大点击区
            .clip(CircleShape)
            .drawBehind { drawCircle(fill) } // 实心底
            .border(2.dp, borderColor, CircleShape)
            .clickable(enabled = enabled, role = Role.Checkbox, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check, // 对勾
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary, // 白勾
            )
        }
    }
}
