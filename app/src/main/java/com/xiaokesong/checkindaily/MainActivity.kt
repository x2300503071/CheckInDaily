package com.xiaokesong.checkindaily

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.xiaokesong.checkindaily.ui.LocalAppContainer
import com.xiaokesong.checkindaily.ui.navigation.CheckInNav
import com.xiaokesong.checkindaily.ui.theme.CheckInTheme

/**
 * <summary>
 * 单 Activity 入口，注入依赖并挂载导航。
 * </summary>
 */
class MainActivity : ComponentActivity() {
    /**
     * <summary>
     * 创建界面并提供 AppContainer。
     * </summary>
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // 边到边
        val app = application as CheckInApp // 取容器
        setContent {
            CompositionLocalProvider(LocalAppContainer provides app.container) {
                CheckInTheme {
                    CheckInNav()
                }
            }
        }
    }
}
