package com.application.cadence.data.repository

import com.application.cadence.data.local.BreakDao
import com.application.cadence.data.local.LessonDao
import com.application.cadence.data.local.ScheduleDao
import com.application.cadence.data.local.StudentDao
import com.application.cadence.data.local.WorkDao
import com.application.cadence.data.mapper.toDomain
import com.application.cadence.data.mapper.toEntity
import com.application.cadence.core.BreakRepository
import com.application.cadence.core.Lesson
import com.application.cadence.core.LessonBreak
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.Schedule
import com.application.cadence.core.ScheduleRepository
import com.application.cadence.core.Student
import com.application.cadence.core.StudentRepository
import com.application.cadence.core.Weekday
import com.application.cadence.core.Work
import com.application.cadence.core.WorkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlin.collections.map

class StudentRepositoryImpl(private val dao: StudentDao) : StudentRepository {
    override fun observeAll(): Flow<List<Student>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeActive(): Flow<List<Student>> =
        dao.observeActive().map { list -> list.map { it.toDomain() } }

    override fun observeArchived(): Flow<List<Student>> =
        dao.observeArchived().map { list -> list.map { it.toDomain() } }

    override fun observeById(studentId: Long): Flow<Student?> =
        dao.observeById(studentId).map { it?.toDomain() }

    override suspend fun setArchived(studentId: Long, archived: Boolean) =
        dao.setArchived(studentId, archived)

    override suspend fun add(student: Student) = dao.insert(student.toEntity())
    override suspend fun update(student: Student) = dao.update(student.toEntity())
    override suspend fun delete(studentId: Long) = dao.deleteById(studentId)
}

class LessonRepositoryImpl(private val dao: LessonDao) : LessonRepository {
    override fun observeByDate(date: LocalDate): Flow<List<Lesson>> =
        dao.observeByDate(date.toString()).map { list -> list.map { it.toDomain() } }

    override fun observeInDateRange(from: LocalDate, to: LocalDate): Flow<List<Lesson>> =
        dao.observeInDateRange(from.toString(), to.toString()).map { list -> list.map { it.toDomain() } }

    override fun observeByStudent(studentId: Long): Flow<List<Lesson>> =
        dao.observeByStudent(studentId).map { list -> list.map { it.toDomain() } }

    override fun observeByGroup(groupId: Long): Flow<List<Lesson>> =
        dao.observeByGroup(groupId).map { list -> list.map { it.toDomain() } }

    override fun observeScheduledUpTo(date: LocalDate): Flow<List<Lesson>> =
        dao.observeScheduledUpTo(date.toString()).map { list -> list.map { it.toDomain() } }

    override fun observeUnpaidHeld(): Flow<List<Lesson>> =
        dao.observeUnpaidHeld().map { list -> list.map { it.toDomain() } }

    override fun observeById(lessonId: Long): Flow<Lesson?> =
        dao.observeById(lessonId).map { it?.toDomain() }

    override suspend fun getById(lessonId: Long): Lesson? =
        dao.getById(lessonId)?.toDomain()

    override fun observeAll(): Flow<List<Lesson>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun markStudentDebtsPaid(studentId: Long) =
        dao.markStudentDebtsPaid(studentId)

    override suspend fun add(lesson: Lesson) = dao.insert(lesson.toEntity())
    override suspend fun update(lesson: Lesson) = dao.update(lesson.toEntity())
    override suspend fun delete(lessonId: Long) = dao.deleteById(lessonId)

    override suspend fun countScheduledBySlot(studentId: Long, fromDate: LocalDate, time: String, dayOfWeek: Weekday): Int =
        dao.countScheduledBySlot(studentId, fromDate.toString(), time, (dayOfWeek.ordinal + 1) % 7)

    override suspend fun deleteScheduledBySlot(studentId: Long, fromDate: LocalDate, time: String, dayOfWeek: Weekday) =
        dao.deleteScheduledBySlot(studentId, fromDate.toString(), time, (dayOfWeek.ordinal + 1) % 7)

    override suspend fun countScheduledByStudent(studentId: Long, fromDate: LocalDate): Int =
        dao.countScheduledByStudent(studentId, fromDate.toString())

    override suspend fun deleteScheduledByStudent(studentId: Long, fromDate: LocalDate) =
        dao.deleteScheduledByStudent(studentId, fromDate.toString())

    override suspend fun countScheduledInRange(studentId: Long?, from: LocalDate, to: LocalDate): Int =
        if (studentId == null) dao.countScheduledInRangeAll(from.toString(), to.toString())
        else dao.countScheduledInRange(studentId, from.toString(), to.toString())

    override suspend fun deleteScheduledInRange(studentId: Long?, from: LocalDate, to: LocalDate) =
        if (studentId == null) dao.deleteScheduledInRangeAll(from.toString(), to.toString())
        else dao.deleteScheduledInRange(studentId, from.toString(), to.toString())
}

class BreakRepositoryImpl(private val dao: BreakDao) : BreakRepository {
    override fun observeAll(): Flow<List<LessonBreak>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun add(lessonBreak: LessonBreak) = dao.insert(lessonBreak.toEntity())
    override suspend fun delete(breakId: Long) = dao.deleteById(breakId)
}

class ScheduleRepositoryImpl(private val dao: ScheduleDao) : ScheduleRepository {
    override fun observeByStudent(studentId: Long): Flow<List<Schedule>> =
        dao.observeByStudent(studentId).map { list -> list.map { it.toDomain() } }

    override suspend fun add(schedule: Schedule) = dao.insert(schedule.toEntity())
    override suspend fun update(schedule: Schedule) = dao.update(schedule.toEntity())
    override suspend fun delete(scheduleId: Long) = dao.deleteById(scheduleId)
    override suspend fun deleteByStudent(studentId: Long) = dao.deleteByStudent(studentId)
}

class WorkRepositoryImpl(private val dao: WorkDao) : WorkRepository {
    override fun observeAll(): Flow<List<Work>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByStudent(studentId: Long): Flow<List<Work>> =
        dao.observeByStudent(studentId).map { list -> list.map { it.toDomain() } }

    override suspend fun add(work: Work) = dao.insert(work.toEntity())
    override suspend fun update(work: Work) = dao.update(work.toEntity())
    override suspend fun delete(workId: Long) = dao.deleteById(workId)
    override suspend fun markStudentPaid(studentId: Long) = dao.markStudentPaid(studentId)
}