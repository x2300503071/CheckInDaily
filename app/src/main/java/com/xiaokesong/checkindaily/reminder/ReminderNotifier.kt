package com.xiaokesong.checkindaily.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.xiaokesong.checkindaily.MainActivity
import com.xiaokesong.checkindaily.R

/**
 * <summary>
 * 负责创建通知渠道并发送「任务未完成」提醒。
 * </summary>
 */
class ReminderNotifier(
    private val context: Context, // 上下文
) {
    /**
     * <summary>
     * 确保提醒通知渠道存在。
     * </summary>
     */
    fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return // 旧系统无渠道
        val manager = context.getSystemService(NotificationManager::class.java) // 通知服务
        val channel = NotificationChannel(
            CHANNEL_ID, // 渠道 id
            context.getString(R.string.reminder_channel_name), // 渠道名
            NotificationManager.IMPORTANCE_DEFAULT, // 默认重要性
        )
        channel.description = context.getString(R.string.reminder_channel_desc) // 说明
        manager.createNotificationChannel(channel)
    }

    /**
     * <summary>
     * 发送单条任务提醒通知。
     * </summary>
     */
    fun notifyHabit(habitId: Long, habitName: String) {
        ensureChannel()
        val launch = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP // 打开今日页
            putExtra(EXTRA_HABIT_ID, habitId) // 附带任务 id
        }
        val pending = PendingIntent.getActivity(
            context,
            habitId.toInt(), // 请求码
            launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE, // 不可变
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_small) // 状态栏小图标
            .setContentTitle(context.getString(R.string.reminder_title)) // 标题
            .setContentText(context.getString(R.string.reminder_text, habitName)) // 内容
            .setAutoCancel(true) // 点击后消失
            .setContentIntent(pending) // 点击打开应用
            .build()
        try {
            NotificationManagerCompat.from(context).notify(habitId.toInt(), notification) // 发送
        } catch (_: SecurityException) {
            // 未授予通知权限时忽略
        }
    }

    companion object {
        /** 通知渠道 id。 */ const val CHANNEL_ID: String = "checkin_reminders" // 渠道
        /** Intent extra：任务 id。 */ const val EXTRA_HABIT_ID: String = "habitId" // extra key
    }
}
