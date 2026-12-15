package com.application.cadence.presentation.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.StudentRepository
import com.application.cadence.core.WorkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DebtRowUi(
    val studentId: Long,
    val name: String,
    val course: String,
    val unpaidCount: Int,
    val unpaidWorks: Int,
    val oldestDate: String
)

class DebtsViewModel(
    private val lessonRepository: LessonRepository,
    private val workRepository: WorkRepository,
    studentRepository: StudentRepository
) : ViewModel() {

    fun markPaid(studentId: Long) {
        viewModelScope.launch {
            lessonRepository.markStudentDebtsPaid(studentId)
            workRepository.markStudentPaid(studentId)
        }
    }

    val uiState: StateFlow<List<DebtRowUi>> = combine(
        lessonRepository.observeUnpaidHeld(),
        workRepository.observeAll(),
        studentRepository.observeAll()
    ) { lessons, works, students ->
        val lessonsByStudent = lessons.groupBy { it.studentId }
        val worksByStudent = works.filter { !it.paid }.groupBy { it.studentId }
        (lessonsByStudent.keys + worksByStudent.keys).mapNotNull { studentId ->
            val student = students.find { it.id == studentId } ?: return@mapNotNull null
            val studentLessons = lessonsByStudent[studentId].orEmpty()
            val studentWorks = worksByStudent[studentId].orEmpty()
            DebtRowUi(
                studentId = studentId,
                name = student.name,
                course = student.course,
                unpaidCount = studentLessons.size,
                unpaidWorks = studentWorks.size,
                oldestDate = (studentLessons.map { it.date } + studentWorks.map { it.date }).min().toString()
            )
        }.sortedBy { it.oldestDate }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

class DebtsViewModelFactory(
    private val lessonRepository: LessonRepository,
    private val workRepository: WorkRepository,
    private val studentRepository: StudentRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DebtsViewModel(lessonRepository, workRepository, studentRepository) as T
    }
}
