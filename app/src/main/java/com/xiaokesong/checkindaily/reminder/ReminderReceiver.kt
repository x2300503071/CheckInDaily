package com.xiaokesong.checkindaily.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.xiaokesong.checkindaily.CheckInApp
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * <summary>
 * 接收到点提醒：若今日该任务未完成则发通知，并调度下一次。
 * </summary>
 */
class ReminderReceiver : BroadcastReceiver() {
    /**
     * <summary>
     * 处理提醒闹钟广播。
     * </summary>
     */
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_REMIND) return // 忽略其它
        val habitId = intent.getLongExtra(ReminderNotifier.EXTRA_HABIT_ID, -1L) // 任务 id
        if (habitId <= 0L) return
        val pending = goAsync() // 延长广播生命周期以访问数据库
        val app = context.applicationContext as CheckInApp // 取容器
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val habit = app.container.repository.getHabit(habitId) ?: return@launch // 任务可能已删
                val today = LocalDate.now() // 今天
                val dueToday = CheckInCalculator.isDue(habit, today) // 今天是否应打
                val checked = app.container.repository.isChecked(habitId, today) // 是否已打
                if (habit.reminderEnabled && !habit.archived && dueToday && !checked) {
                    app.container.reminderNotifier.notifyHabit(habitId, habit.name) // 未完成才通知
                }
                if (habit.reminderEnabled && !habit.archived) {
                    app.container.reminderScheduler.schedule(
                        habitId,
                        habit.reminderHour,
                        habit.reminderMinute,
                    ) // 排明天
                }
            } finally {
                pending.finish() // 结束异步广播
            }
        }
    }
}
