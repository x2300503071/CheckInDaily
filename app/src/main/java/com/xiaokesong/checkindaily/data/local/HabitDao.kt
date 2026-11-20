package com.xiaokesong.checkindaily.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * <summary>
 * 打卡任务的本地数据访问。
 * </summary>
 */
@Dao
interface HabitDao {
    /**
     * <summary>
     * 观察未归档任务，按排序升序。
     * </summary>
     */
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActive(): Flow<List<HabitEntity>>

    /**
     * <summary>
     * 观察单个任务。
     * </summary>
     */
    @Query("SELECT * FROM habits WHERE id = :id")
    fun observeById(id: Long): Flow<HabitEntity?>

    /**
     * <summary>
     * 读取未归档任务快照。
     * </summary>
     */
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY sortOrder ASC, id ASC")
    suspend fun getActive(): List<HabitEntity>

    /**
     * <summary>
     * 按主键读取任务。
     * </summary>
     */
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: Long): HabitEntity?

    /**
     * <summary>
     * 插入任务并返回新 id。
     * </summary>
     */
    @Insert
    suspend fun insert(habit: HabitEntity): Long

    /**
     * <summary>
     * 更新整条任务。
     * </summary>
     */
    @Update
    suspend fun update(habit: HabitEntity)

    /**
     * <summary>
     * 软删除任务。
     * </summary>
     */
    @Query("UPDATE habits SET archived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    /**
     * <summary>
     * 更新单个任务的排序值。
     * </summary>
     */
    @Query("UPDATE habits SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)
}
