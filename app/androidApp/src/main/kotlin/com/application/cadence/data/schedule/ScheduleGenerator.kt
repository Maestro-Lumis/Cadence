package com.application.cadence.data.schedule

import com.application.cadence.core.Lesson
import com.application.cadence.core.LessonBreak
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.LessonStatus
import com.application.cadence.core.ScheduleRepository
import com.application.cadence.core.Weekday
import com.application.cadence.presentation.common.MSK
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

object ScheduleGenerator {

    private const val HORIZON_WEEKS = 35

    data class Result(val created: Int, val skipped: Int)

    suspend fun generateForSlot(
        lessonRepository: LessonRepository,
        studentId: Long,
        day: Weekday,
        time: String,
        durationMinutes: Int,
        breaks: List<LessonBreak>,
        fromDate: LocalDate = Clock.System.todayIn(MSK)
    ): Result {
        val parsedTime = runCatching { LocalTime.parse(time) }.getOrNull()
            ?: return Result(0, 0)

        val horizon = fromDate.plus(HORIZON_WEEKS * 7, DateTimeUnit.DAY)
        val existing = lessonRepository.observeInDateRange(fromDate, horizon).first()

        var created = 0
        var skipped = 0
        val toInsert = mutableListOf<Lesson>()

        var date = fromDate
        while (date <= horizon) {
            val weekday = Weekday.entries[date.dayOfWeek.isoDayNumber - 1]
            if (weekday == day && breaks.none { it.covers(studentId, date) }) {
                val dup = existing.any { it.studentId == studentId && it.date == date && it.time == time }
                if (dup) {
                    skipped++
                } else {
                    val lesson = Lesson(
                        id = 0,
                        studentId = studentId,
                        date = date,
                        time = time,
                        durationMinutes = durationMinutes,
                        status = LessonStatus.SCHEDULED
                    )
                    toInsert.add(lesson)
                    created++
                }
            }
            date = date.plus(1, DateTimeUnit.DAY)
        }

        toInsert.forEach { lessonRepository.add(it) }
        return Result(created, skipped)
    }

    suspend fun topUpAll(
        scheduleRepository: ScheduleRepository,
        lessonRepository: LessonRepository,
        breaks: List<LessonBreak>,
        studentIds: List<Long>
    ) {
        // Today is already covered when a slot is added; regenerating it would resurrect
        // a lesson at a slot's new time after the slot was edited today.
        val tomorrow = Clock.System.todayIn(MSK).plus(1, DateTimeUnit.DAY)
        regenerate(scheduleRepository, lessonRepository, breaks, studentIds, tomorrow)
    }

    suspend fun regenerate(
        scheduleRepository: ScheduleRepository,
        lessonRepository: LessonRepository,
        breaks: List<LessonBreak>,
        studentIds: List<Long>,
        fromDate: LocalDate
    ) {
        for (studentId in studentIds) {
            val slots = scheduleRepository.observeByStudent(studentId).first()
            for (slot in slots.filter { it.active }) {
                generateForSlot(lessonRepository, studentId, slot.dayOfWeek, slot.time, slot.durationMinutes, breaks, fromDate)
            }
        }
    }
}
