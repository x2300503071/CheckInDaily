package com.xiaokesong.checkindaily

import android.app.Application
import com.xiaokesong.checkindaily.data.local.CheckInDatabase
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.reminder.ReminderNotifier
import com.xiaokesong.checkindaily.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * <summary>
 * 手动组装的应用依赖容器。
 * </summary>
 */
class AppContainer(
    context: Application, // Application 上下文
) {
    /** 本地数据库。 */ val database: CheckInDatabase = CheckInDatabase.create(context) // Room 单例
    /** 打卡仓库。 */ val repository: HabitRepository =
        HabitRepository(database.habitDao(), database.recordDao()) // 数据入口
    /** 通知渠道与发送。 */ val reminderNotifier: ReminderNotifier = ReminderNotifier(context) // 通知
    /** 闹钟调度。 */ val reminderScheduler: ReminderScheduler =
        ReminderScheduler(context, reminderNotifier) // 提醒
}

/**
 * <summary>
 * 应用入口，持有依赖并在启动时重调度提醒。
 * </summary>
 */
class CheckInApp : Application() {
    /** 应用级协程。 */ private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO) // 长生命周期
    /** 依赖容器。 */ lateinit var container: AppContainer // onCreate 后可用
        private set

    /**
     * <summary>
     * 初始化数据库、通知渠道，并重调度全部提醒。
     * </summary>
     */
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this) // 组装依赖
        container.reminderNotifier.ensureChannel() // 创建通知渠道
        appScope.launch {
            container.reminderScheduler.rescheduleAll(container.repository) // 冷启动补齐闹钟
        }
    }
}
