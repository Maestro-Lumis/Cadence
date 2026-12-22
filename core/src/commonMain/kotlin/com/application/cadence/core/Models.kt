package com.application.cadence.core

import kotlinx.serialization.Serializable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Serializable
data class Student(
    val id: Long,
    val name: String,
    val course: String,
    val timezone: String,
    val hourlyRate: Int,
    val lessonDurationMinutes: Int = 60,
    val archived: Boolean = false,
    val createdAt: LocalDateTime
)

@Serializable
enum class Weekday { MON, TUE, WED, THU, FRI, SAT, SUN }

@Serializable
data class Schedule(
    val id: Long,
    val studentId: Long,
    val dayOfWeek: Weekday,
    val time: String,
    val durationMinutes: Int,
    val active: Boolean
)

@Serializable
enum class LessonStatus { SCHEDULED, HELD, CANCELLED, RESCHEDULED }

@Serializable
data class Lesson(
    val id: Long,
    val studentId: Long,
    val date: LocalDate,
    val time: String,
    val durationMinutes: Int,
    val status: LessonStatus,
    val lessonNumber: Int? = null,
    val packageId: Long? = null,
    val paid: Boolean = false,
    val groupId: Long? = null
)

/** studentId == null means the break applies to every student. */
@Serializable
data class LessonBreak(
    val id: Long,
    val studentId: Long?,
    val fromDate: LocalDate,
    val toDate: LocalDate
) {
    fun covers(studentId: Long, date: LocalDate): Boolean =
        (this.studentId == null || this.studentId == studentId) && date >= fromDate && date <= toDate
}

@Serializable
data class Work(
    val id: Long,
    val studentId: Long,
    val date: LocalDate,
    val description: String,
    val amount: Int,
    val paid: Boolean = false
)