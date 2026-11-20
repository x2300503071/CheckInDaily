package com.xiaokesong.checkindaily.data.repo

import com.xiaokesong.checkindaily.data.local.CheckInRecordDao
import com.xiaokesong.checkindaily.data.local.CheckInRecordEntity
import com.xiaokesong.checkindaily.data.local.HabitDao
import com.xiaokesong.checkindaily.data.local.HabitEntity
import com.xiaokesong.checkindaily.domain.CheckInCalculator
import com.xiaokesong.checkindaily.domain.CheckInRecord
import com.xiaokesong.checkindaily.domain.DateFormats
import com.xiaokesong.checkindaily.domain.Habit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * <summary>
 * 打卡数据仓库：封装 Room 并做领域模型映射。
 * </summary>
 */
class HabitRepository(
    private val habitDao: HabitDao, // 任务表
    private val recordDao: CheckInRecordDao, // 记录表
) {
    /**
     * <summary>
     * 观察未归档任务。
     * </summary>
     */
    fun observeActiveHabits(): Flow<List<Habit>> =
        habitDao.observeActive().map { list -> list.map { it.toDomain() } } // 转领域模型

    /**
     * <summary>
     * 观察全部打卡记录。
     * </summary>
     */
    fun observeAllRecords(): Flow<List<CheckInRecord>> =
        recordDao.observeAll().map { list -> list.map { it.toDomain() } } // 转领域模型

    /**
     * <summary>
     * 观察单个任务。
     * </summary>
     */
    fun observeHabit(id: Long): Flow<Habit?> =
        habitDao.observeById(id).map { it?.toDomain() } // 可空任务

    /**
     * <summary>
     * 观察某个任务的打卡记录。
     * </summary>
     */
    fun observeRecordsByHabit(habitId: Long): Flow<List<CheckInRecord>> =
        recordDao.observeByHabit(habitId).map { list -> list.map { it.toDomain() } } // 该任务记录

    /**
     * <summary>
     * 读取未归档任务快照，供提醒调度使用。
     * </summary>
     */
    suspend fun getActiveHabits(): List<Habit> =
        habitDao.getActive().map { it.toDomain() } // 同步快照

    /**
     * <summary>
     * 按 id 读取任务。
     * </summary>
     */
    suspend fun getHabit(id: Long): Habit? = habitDao.getById(id)?.toDomain() // 单条查询

    /**
     * <summary>
     * 查询某任务某日是否已打卡。
     * </summary>
     */
    suspend fun isChecked(habitId: Long, date: LocalDate): Boolean =
        recordDao.get(habitId, DateFormats.toStorage(date)) != null // 有记录即已打

    /**
     * <summary>
     * 新建任务，返回新 id。
     * </summary>
     */
    suspend fun createHabit(habit: Habit): Long {
        val active = habitDao.getActive() // 现有任务
        val nextOrder = (active.maxOfOrNull { it.sortOrder } ?: -1) + 1 // 追加到末尾
        return habitDao.insert(
            habit.copy(id = 0, sortOrder = nextOrder, archived = false).toEntity(),
        )
    }

    /**
     * <summary>
     * 更新任务内容（保留 id / 排序 / 归档 / 创建时间）。
     * </summary>
     */
    suspend fun updateHabit(habit: Habit) {
        val existing = habitDao.getById(habit.id) ?: return // 不存在则忽略
        habitDao.update(
            habit.copy(
                sortOrder = existing.sortOrder,
                archived = existing.archived,
                createdAt = existing.createdAt,
            ).toEntity(),
        )
    }

    /**
     * <summary>
     * 归档（软删除）任务。
     * </summary>
     */
    suspend fun archiveHabit(id: Long) {
        habitDao.archive(id) // 仅标记归档
    }

    /**
     * <summary>
     * 交换两个任务的排序值，用于今日清单上的上移/下移。
     * </summary>
     */
    suspend fun swapSortOrder(firstId: Long, secondId: Long) {
        val list = habitDao.getActive() // 当前顺序
        val first = list.firstOrNull { it.id == firstId } ?: return // 第一项
        val second = list.firstOrNull { it.id == secondId } ?: return // 第二项
        habitDao.updateSortOrder(first.id, second.sortOrder) // 互换
        habitDao.updateSortOrder(second.id, first.sortOrder)
        if (first.sortOrder == second.sortOrder) {
            val reordered = list.toMutableList() // 排序值冲突时重排
            val i = reordered.indexOfFirst { it.id == firstId }
            val j = reordered.indexOfFirst { it.id == secondId }
            if (i >= 0 && j >= 0) {
                val tmp = reordered[i] // 临时
                reordered[i] = reordered[j]
                reordered[j] = tmp
                reordered.forEachIndexed { index, entity ->
                    habitDao.updateSortOrder(entity.id, index) // 重排
                }
            }
        }
    }

    /**
     * <summary>
     * 切换某日打卡：已打则取消，未打则写入。补卡由日期是否早于今天决定。
     * </summary>
     */
    suspend fun toggleCheckIn(habitId: Long, date: LocalDate, today: LocalDate) {
        if (!CheckInCalculator.canModify(date, today)) return // 超出窗口
        val key = DateFormats.toStorage(date) // 存储键
        val existing = recordDao.get(habitId, key) // 已有记录
        if (existing != null) {
            recordDao.delete(habitId, key) // 取消打卡
            return
        }
        recordDao.upsert(
            CheckInRecordEntity(
                habitId = habitId, // 任务
                localDate = key, // 日期
                checkedAt = System.currentTimeMillis(), // 操作时间
                isMakeup = date.isBefore(today), // 过去日视为补卡
                note = "", // 第一版不填备忘
            ),
        )
    }

    /**
     * <summary>
     * HabitEntity 转为领域模型。
     * </summary>
     */
    private fun HabitEntity.toDomain(): Habit = Habit(
        id = id, // 主键
        name = name, // 名称
        iconKey = iconKey, // 图标
        colorArgb = colorArgb, // 颜色
        weekdaysMask = weekdaysMask, // 星期
        reminderEnabled = reminderEnabled, // 提醒开关
        reminderHour = reminderHour, // 时
        reminderMinute = reminderMinute, // 分
        sortOrder = sortOrder, // 排序
        archived = archived, // 归档
        createdAt = createdAt, // 创建时间
    )

    /**
     * <summary>
     * Habit 转为存储实体。
     * </summary>
     */
    private fun Habit.toEntity(): HabitEntity = HabitEntity(
        id = id, // 主键，0 表示自增
        name = name, // 名称
        iconKey = iconKey, // 图标
        colorArgb = colorArgb, // 颜色
        weekdaysMask = weekdaysMask, // 星期
        reminderEnabled = reminderEnabled, // 提醒
        reminderHour = reminderHour, // 时
        reminderMinute = reminderMinute, // 分
        sortOrder = sortOrder, // 排序
        archived = archived, // 归档
        createdAt = createdAt, // 创建时间
    )

    /**
     * <summary>
     * 记录实体转为领域模型。
     * </summary>
     */
    private fun CheckInRecordEntity.toDomain(): CheckInRecord = CheckInRecord(
        id = id, // 主键
        habitId = habitId, // 任务
        date = DateFormats.fromStorage(localDate), // 日期
        checkedAt = checkedAt, // 打卡时间
        isMakeup = isMakeup, // 补卡
        note = note, // 备忘
    )
}
