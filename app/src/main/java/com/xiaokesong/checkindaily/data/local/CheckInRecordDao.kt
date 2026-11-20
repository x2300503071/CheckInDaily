package com.xiaokesong.checkindaily.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * <summary>
 * 打卡记录的本地数据访问。
 * </summary>
 */
@Dao
interface CheckInRecordDao {
    /**
     * <summary>
     * 观察全部打卡记录。
     * </summary>
     */
    @Query("SELECT * FROM check_in_records")
    fun observeAll(): Flow<List<CheckInRecordEntity>>

    /**
     * <summary>
     * 观察某个任务的全部记录。
     * </summary>
     */
    @Query("SELECT * FROM check_in_records WHERE habitId = :habitId")
    fun observeByHabit(habitId: Long): Flow<List<CheckInRecordEntity>>

    /**
     * <summary>
     * 读取某任务某日记录。
     * </summary>
     */
    @Query("SELECT * FROM check_in_records WHERE habitId = :habitId AND localDate = :localDate LIMIT 1")
    suspend fun get(habitId: Long, localDate: String): CheckInRecordEntity?

    /**
     * <summary>
     * 插入或替换打卡记录。
     * </summary>
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: CheckInRecordEntity)

    /**
     * <summary>
     * 取消某日打卡。
     * </summary>
     */
    @Query("DELETE FROM check_in_records WHERE habitId = :habitId AND localDate = :localDate")
    suspend fun delete(habitId: Long, localDate: String)
}
