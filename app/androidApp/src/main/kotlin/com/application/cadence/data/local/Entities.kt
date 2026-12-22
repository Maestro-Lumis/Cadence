package com.application.cadence.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val course: String,
    val timezone: String,
    val hourlyRate: Int,
    val lessonDurationMinutes: Int = 60,
    val archived: Boolean = false,
    val createdAt: Long
)

@Serializable
@Entity(
    tableName = "schedules",
    foreignKeys = [ForeignKey(StudentEntity::class, ["id"], ["studentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("studentId")]
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val dayOfWeek: String,
    val time: String,
    val durationMinutes: Int,
    val active: Boolean
)

@Serializable
@Entity(
    tableName = "lessons",
    foreignKeys = [
        ForeignKey(StudentEntity::class, ["id"], ["studentId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("studentId")]
)
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val date: String,
    val time: String,
    val durationMinutes: Int,
    val status: String,
    val lessonNumber: Int?,
    val packageId: Long?,
    val paid: Boolean,
    val groupId: Long? = null
)

@Serializable
@Entity(
    tableName = "breaks",
    foreignKeys = [ForeignKey(StudentEntity::class, ["id"], ["studentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("studentId")]
)
data class BreakEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long?,
    val fromDate: String,
    val toDate: String
)

@Serializable
@Entity(
    tableName = "works",
    foreignKeys = [ForeignKey(StudentEntity::class, ["id"], ["studentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("studentId")]
)
data class WorkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val date: String,
    val description: String,
    val amount: Int,
    val paid: Boolean
)
