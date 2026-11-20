package com.xiaokesong.checkindaily.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.xiaokesong.checkindaily.CheckInApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * <summary>
 * 开机完成后重新挂上所有任务提醒。
 * </summary>
 */
class BootReceiver : BroadcastReceiver() {
    /**
     * <summary>
     * 处理开机广播并全量重调度。
     * </summary>
     */
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return // 无 action 忽略
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_LOCKED_BOOT_COMPLETED) {
            return // 只关心开机
        }
        val pending = goAsync() // 异步访问数据库
        val app = context.applicationContext as CheckInApp // 容器
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.reminderScheduler.rescheduleAll(app.container.repository) // 重调度
            } finally {
                pending.finish() // 结束
            }
        }
    }
}
