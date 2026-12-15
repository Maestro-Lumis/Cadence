package com.application.cadence.presentation.studentprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.application.cadence.core.Lesson
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.LessonStatus
import com.application.cadence.core.ScheduleRepository
import com.application.cadence.core.StudentRepository
import com.application.cadence.core.Work
import com.application.cadence.core.WorkRepository
import com.application.cadence.presentation.common.MSK
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class StudentProfileUi(
    val studentName: String,
    val course: String,
    val timezone: String,
    val archived: Boolean,
    val totalLessons: Int,
    val heldLessons: Int,
    val unpaidLessons: Int,
    val unpaidWorks: Int,
    val unpaidTotal: Int,
    val history: List<Lesson>,
    val works: List<Work>
)

class StudentProfileViewModel(
    private val studentId: Long,
    private val studentRepository: StudentRepository,
    private val lessonRepository: LessonRepository,
    private val scheduleRepository: ScheduleRepository,
    private val workRepository: WorkRepository
) : ViewModel() {

    val uiState: StateFlow<StudentProfileUi?> = combine(
        studentRepository.observeById(studentId),
        lessonRepository.observeByStudent(studentId),
        workRepository.observeByStudent(studentId)
    ) { student, lessons, works ->
        student?.let {
            val unpaid = lessons.filter { l -> l.status == LessonStatus.HELD && !l.paid }
            val unpaidWorks = works.filter { w -> !w.paid }
            StudentProfileUi(
                studentName = it.name,
                course = it.course,
                timezone = it.timezone,
                archived = it.archived,
                totalLessons = lessons.size,
                heldLessons = lessons.count { l -> l.status == LessonStatus.HELD },
                unpaidLessons = unpaid.size,
                unpaidWorks = unpaidWorks.size,
                unpaidTotal = unpaid.sumOf { l -> (it.hourlyRate * l.durationMinutes) / 60 } + unpaidWorks.sumOf { w -> w.amount },
                history = lessons.sortedByDescending { l -> l.date },
                works = works
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveWork(existing: Work?, date: LocalDate, description: String, amount: Int, paid: Boolean) {
        viewModelScope.launch {
            if (existing == null) {
                workRepository.add(Work(0, studentId, date, description, amount, paid))
            } else {
                workRepository.update(existing.copy(date = date, description = description, amount = amount, paid = paid))
            }
        }
    }

    fun deleteWork(workId: Long) {
        viewModelScope.launch { workRepository.delete(workId) }
    }

    fun markWorkPaid(work: Work) {
        viewModelScope.launch { workRepository.update(work.copy(paid = true)) }
    }

    fun markPaid(lessonId: Long) {
        viewModelScope.launch {
            val lesson = lessonRepository.getById(lessonId) ?: return@launch
            lessonRepository.update(lesson.copy(paid = true))
        }
    }

    fun markAllPaid() {
        viewModelScope.launch {
            lessonRepository.markStudentDebtsPaid(studentId)
            workRepository.markStudentPaid(studentId)
        }
    }

    fun archive(onDone: () -> Unit) {
        viewModelScope.launch {
            val today = Clock.System.todayIn(MSK)
            lessonRepository.deleteScheduledByStudent(studentId, today)
            scheduleRepository.deleteByStudent(studentId)
            studentRepository.setArchived(studentId, true)
            onDone()
        }
    }

    fun unarchive(onDone: () -> Unit) {
        viewModelScope.launch {
            studentRepository.setArchived(studentId, false)
            onDone()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            studentRepository.delete(studentId)
            onDeleted()
        }
    }
}

class StudentProfileViewModelFactory(
    private val studentId: Long,
    private val lessonRepository: LessonRepository,
    private val studentRepository: StudentRepository,
    private val scheduleRepository: ScheduleRepository,
    private val workRepository: WorkRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StudentProfileViewModel(studentId, studentRepository, lessonRepository, scheduleRepository, workRepository) as T
    }
}
