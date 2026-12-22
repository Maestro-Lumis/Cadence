package com.application.cadence.data.mapper

import com.application.cadence.core.Lesson
import com.application.cadence.core.LessonBreak
import com.application.cadence.core.LessonStatus
import com.application.cadence.core.Schedule
import com.application.cadence.core.Student
import com.application.cadence.core.Weekday
import com.application.cadence.core.Work
import com.application.cadence.data.local.BreakEntity
import com.application.cadence.data.local.LessonEntity
import com.application.cadence.data.local.ScheduleEntity
import com.application.cadence.data.local.StudentEntity
import com.application.cadence.data.local.WorkEntity
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun StudentEntity.toDomain() = Student(
    id = id,
    name = name,
    course = course,
    timezone = timezone,
    hourlyRate = hourlyRate,
    lessonDurationMinutes = lessonDurationMinutes,
    archived = archived,
    createdAt = Instant.fromEpochMilliseconds(createdAt).toLocalDateTime(TimeZone.currentSystemDefault())
)

fun Student.toEntity() = StudentEntity(
    id = id,
    name = name,
    course = course,
    timezone = timezone,
    hourlyRate = hourlyRate,
    lessonDurationMinutes = lessonDurationMinutes,
    archived = archived,
    createdAt = createdAt.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
)

fun LessonEntity.toDomain() = Lesson(
    id = id,
    studentId = studentId,
    date = LocalDate.parse(date),
    time = time,
    durationMinutes = durationMinutes,
    status = LessonStatus.valueOf(status),
    lessonNumber = lessonNumber,
    packageId = packageId,
    paid = paid,
    groupId = groupId
)

fun Lesson.toEntity() = LessonEntity(
    id = id,
    studentId = studentId,
    date = date.toString(),
    time = time,
    durationMinutes = durationMinutes,
    status = status.name,
    lessonNumber = lessonNumber,
    packageId = packageId,
    paid = paid,
    groupId = groupId
)

fun BreakEntity.toDomain() = LessonBreak(
    id = id,
    studentId = studentId,
    fromDate = LocalDate.parse(fromDate),
    toDate = LocalDate.parse(toDate)
)

fun LessonBreak.toEntity() = BreakEntity(
    id = id,
    studentId = studentId,
    fromDate = fromDate.toString(),
    toDate = toDate.toString()
)

fun WorkEntity.toDomain() = Work(
    id = id,
    studentId = studentId,
    date = LocalDate.parse(date),
    description = description,
    amount = amount,
    paid = paid
)

fun Work.toEntity() = WorkEntity(
    id = id,
    studentId = studentId,
    date = date.toString(),
    description = description,
    amount = amount,
    paid = paid
)

fun ScheduleEntity.toDomain() = Schedule(
    id = id,
    studentId = studentId,
    dayOfWeek = Weekday.valueOf(dayOfWeek),
    time = time,
    durationMinutes = durationMinutes,
    active = active
)

fun Schedule.toEntity() = ScheduleEntity(
    id = id,
    studentId = studentId,
    dayOfWeek = dayOfWeek.name,
    time = time,
    durationMinutes = durationMinutes,
    active = active
)