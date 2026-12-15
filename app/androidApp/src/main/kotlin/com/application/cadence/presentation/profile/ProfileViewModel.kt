package com.application.cadence.presentation.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.LessonStatus
import com.application.cadence.core.StudentRepository
import com.application.cadence.core.WorkRepository
import com.application.cadence.presentation.common.DateProvider
import com.application.cadence.presentation.common.monthNominative
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProfileUi(
    val studentCount: Int,
    val debtTotal: Int,
    val debtorCount: Int,
    val earningsMonthLabel: String,
    val earningsMonthTotal: Int
)

class ProfileViewModel(
    private val ctx: Context,
    studentRepository: StudentRepository,
    lessonRepository: LessonRepository,
    workRepository: WorkRepository,
    dateProvider: DateProvider
) : ViewModel() {

    val uiState: StateFlow<ProfileUi> = combine(
        studentRepository.observeAll(),
        lessonRepository.observeAll(),
        workRepository.observeAll(),
        dateProvider.mskToday
    ) { students, lessons, works, mskToday ->
        val byId = students.associateBy { it.id }

        val unpaid = lessons.filter { it.status == LessonStatus.HELD && !it.paid }
        val unpaidWorks = works.filter { !it.paid && it.studentId in byId }
        val debtTotal = unpaid.sumOf { l -> byId[l.studentId]?.let { (it.hourlyRate * l.durationMinutes) / 60 } ?: 0 } +
            unpaidWorks.sumOf { it.amount }
        val debtorCount = (unpaid.map { it.studentId } + unpaidWorks.map { it.studentId }).distinct().size

        val monthHeld = lessons.filter {
            it.status == LessonStatus.HELD &&
                it.date.year == mskToday.year &&
                it.date.monthNumber == mskToday.monthNumber
        }
        val monthWorks = works.filter {
            it.studentId in byId && it.date.year == mskToday.year && it.date.monthNumber == mskToday.monthNumber
        }
        val earned = monthHeld.sumOf { l -> byId[l.studentId]?.let { (it.hourlyRate * l.durationMinutes) / 60 } ?: 0 } +
            monthWorks.sumOf { it.amount }

        ProfileUi(
            studentCount = students.size,
            debtTotal = debtTotal,
            debtorCount = debtorCount,
            earningsMonthLabel = monthNominative(ctx, mskToday.monthNumber),
            earningsMonthTotal = earned
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUi(0, 0, 0, "", 0))
}

class ProfileViewModelFactory(
    private val ctx: Context,
    private val studentRepository: StudentRepository,
    private val lessonRepository: LessonRepository,
    private val workRepository: WorkRepository,
    private val dateProvider: DateProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(ctx, studentRepository, lessonRepository, workRepository, dateProvider) as T
    }
}
