package com.xiaokesong.checkindaily.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * <summary>
 * 应用唯一的 Room 数据库。
 * </summary>
 */
@Database(
    entities = [HabitEntity::class, CheckInRecordEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class CheckInDatabase : RoomDatabase() {
    /**
     * <summary>
     * 任务 DAO。
     * </summary>
     */
    abstract fun habitDao(): HabitDao

    /**
     * <summary>
     * 打卡记录 DAO。
     * </summary>
     */
    abstract fun recordDao(): CheckInRecordDao

    companion object {
        /**
         * <summary>
         * 构建本地数据库实例。
         * </summary>
         */
        fun create(context: Context): CheckInDatabase =
            Room.databaseBuilder(
                context.applicationContext, // 使用 Application 避免泄漏
                CheckInDatabase::class.java,
                "checkin.db", // 库文件名
            )
                .fallbackToDestructiveMigration(true)
                .build()
    }
}
