package com.xiaokesong.checkindaily.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.xiaokesong.checkindaily.AppContainer

/**
 * <summary>
 * 向 Compose 树提供应用依赖容器。
 * </summary>
 */
val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("未提供 AppContainer") // 必须在 Activity 中注入
}
