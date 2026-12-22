package com.application.cadence.presentation.breaks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.application.cadence.core.BreakRepository
import com.application.cadence.core.LessonBreak
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.ScheduleRepository
import com.application.cadence.core.StudentRepository
import com.application.cadence.data.schedule.ScheduleGenerator
import com.application.cadence.presentation.common.MSK
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class BreaksUi(
    val studentName: String?,
    val breaks: List<LessonBreak>
)

/** studentId == null manages breaks for every student. */
class BreaksViewModel(
    private val studentId: Long?,
    private val studentRepository: StudentRepository,
    private val lessonRepository: LessonRepository,
    private val scheduleRepository: ScheduleRepository,
    private val breakRepository: BreakRepository
) : ViewModel() {

    private val nameFlow = if (studentId == null) flowOf(null) else studentRepository.observeById(studentId).map { it?.name ?: "" }

    val uiState: StateFlow<BreaksUi> = combine(nameFlow, breakRepository.observeAll()) { name, breaks ->
        val today = Clock.System.todayIn(MSK)
        BreaksUi(
            studentName = name,
            breaks = breaks
                .filter { it.toDate >= today }
                .filter { if (studentId == null) it.studentId == null else it.studentId == studentId || it.studentId == null }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BreaksUi(null, emptyList()))

    fun countLessons(from: LocalDate, to: LocalDate, onResult: (Int) -> Unit) {
        viewModelScope.launch { onResult(lessonRepository.countScheduledInRange(studentId, from, to)) }
    }

    // NonCancellable: leaving the screen right after tapping must not cut these multi-step writes in half.
    fun addBreak(from: LocalDate, to: LocalDate) {
        viewModelScope.launch(NonCancellable) {
            breakRepository.add(LessonBreak(0, studentId, from, to))
            lessonRepository.deleteScheduledInRange(studentId, from, to)
        }
    }

    fun deleteBreak(lessonBreak: LessonBreak) {
        viewModelScope.launch(NonCancellable) {
            breakRepository.delete(lessonBreak.id)
            val today = Clock.System.todayIn(MSK)
            if (lessonBreak.toDate < today) return@launch
            val affected = lessonBreak.studentId?.let { listOf(it) }
                ?: studentRepository.observeActive().first().map { it.id }
            ScheduleGenerator.regenerate(
                scheduleRepository,
                lessonRepository,
                breakRepository.observeAll().first(),
                affected,
                maxOf(lessonBreak.fromDate, today)
            )
        }
    }
}

class BreaksViewModelFactory(
    private val studentId: Long?,
    private val studentRepository: StudentRepository,
    private val lessonRepository: LessonRepository,
    private val scheduleRepository: ScheduleRepository,
    private val breakRepository: BreakRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BreaksViewModel(studentId, studentRepository, lessonRepository, scheduleRepository, breakRepository) as T
    }
}
