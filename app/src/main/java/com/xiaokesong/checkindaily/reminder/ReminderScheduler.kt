package com.xiaokesong.checkindaily.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.xiaokesong.checkindaily.data.repo.HabitRepository
import com.xiaokesong.checkindaily.domain.Habit
import java.util.Calendar

/**
 * <summary>
 * 使用 AlarmManager 为每个开启提醒的任务设置下一次闹钟。
 * </summary>
 */
class ReminderScheduler(
    private val context: Context, // 上下文
    private val notifier: ReminderNotifier, // 渠道初始化
) {
    /** 闹钟服务。 */ private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager // 系统闹钟

    /**
     * <summary>
     * 按任务配置调度或取消提醒。
     * </summary>
     */
    fun sync(habit: Habit) {
        if (habit.archived || !habit.reminderEnabled) {
            cancel(habit.id) // 关闭则取消
            return
        }
        schedule(habit.id, habit.reminderHour, habit.reminderMinute) // 开启则设置
    }

    /**
     * <summary>
     * 为指定任务设置下一次提醒时间。
     * </summary>
     */
    fun schedule(habitId: Long, hour: Int, minute: Int) {
        notifier.ensureChannel()
        val triggerAt = nextTriggerMillis(hour, minute) // 下次触发时间
        val pending = pendingIntent(habitId) // 广播
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, // 唤醒
                    triggerAt,
                    pending,
                )
                return
            }
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending) // 降级非精确
            return
        }
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending) // API 24-30
    }

    /**
     * <summary>
     * 取消任务提醒。
     * </summary>
     */
    fun cancel(habitId: Long) {
        alarmManager.cancel(pendingIntent(habitId)) // 取消对应 PendingIntent
    }

    /**
     * <summary>
     * 根据仓库中的任务全量重调度，供开机与冷启动使用。
     * </summary>
     */
    suspend fun rescheduleAll(repository: HabitRepository) {
        val habits = repository.getActiveHabits() // 当前任务
        habits.forEach { habit -> sync(habit) } // 逐个同步
    }

    /**
     * <summary>
     * 计算今天或明天的触发时间戳。
     * </summary>
     */
    private fun nextTriggerMillis(hour: Int, minute: Int): Long {
        val calendar = Calendar.getInstance() // 本地日历
        calendar.set(Calendar.SECOND, 0) // 清秒
        calendar.set(Calendar.MILLISECOND, 0) // 清毫秒
        calendar.set(Calendar.HOUR_OF_DAY, hour) // 时
        calendar.set(Calendar.MINUTE, minute) // 分
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DATE, 1) // 已过则改明天
        }
        return calendar.timeInMillis
    }

    /**
     * <summary>
     * 构建与任务 id 绑定的广播 PendingIntent。
     * </summary>
     */
    private fun pendingIntent(habitId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMIND // 自定义 action
            putExtra(ReminderNotifier.EXTRA_HABIT_ID, habitId) // 任务 id
        }
        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(), // requestCode
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE, // 不可变
        )
    }

    companion object {
        /** 提醒广播 action。 */ const val ACTION_REMIND: String = "com.xiaokesong.checkindaily.action.REMIND" // 自定义
    }
}
