package com.xiaokesong.checkindaily.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * <summary>
 * 打卡记录表实体，同一任务同一天只能有一条。
 * </summary>
 */
@Entity(
    tableName = "check_in_records",
    indices = [
        Index(value = ["habitId", "localDate"], unique = true), // 防重复打卡
        Index(value = ["localDate"]), // 按日查询
    ],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class CheckInRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // 主键
    val habitId: Long, // 所属任务
    val localDate: String, // yyyy-MM-dd
    val checkedAt: Long, // 打卡时间毫秒
    val isMakeup: Boolean, // 是否补卡
    val note: String, // 备忘
)
