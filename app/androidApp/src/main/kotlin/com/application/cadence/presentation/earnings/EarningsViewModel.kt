package com.application.cadence.presentation.earnings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.LessonStatus
import com.application.cadence.core.StudentRepository
import com.application.cadence.core.WorkRepository
import com.application.cadence.presentation.common.DateProvider
import com.application.cadence.presentation.common.monthBounds
import com.application.cadence.presentation.common.monthGenitive
import com.application.cadence.presentation.common.previousMonthOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate

data class EarningsRowUi(
    val studentId: Long,
    val name: String,
    val heldCount: Int,
    val workCount: Int,
    val earned: Int,
    val paid: Int,
    val debt: Int
)

data class EarningsUi(
    val periodLabel: String,
    val rows: List<EarningsRowUi>,
    val totalEarned: Int,
    val totalPaid: Int,
    val totalDebt: Int
)

class EarningsViewModel(
    private val ctx: Context,
    studentRepository: StudentRepository,
    lessonRepository: LessonRepository,
    workRepository: WorkRepository,
    dateProvider: DateProvider
) : ViewModel() {

    private val defaultBounds = previousMonthOf(dateProvider.mskToday.value).let { (y, m) -> monthBounds(y, m) }

    private val _from = MutableStateFlow(defaultBounds.first)
    private val _to = MutableStateFlow(defaultBounds.second)

    val from: StateFlow<LocalDate> = _from
    val to: StateFlow<LocalDate> = _to

    fun setFrom(date: LocalDate) {
        _from.value = date
    }

    fun setTo(date: LocalDate) {
        _to.value = date
    }

    fun setMonth(year: Int, month: Int) {
        val (from, to) = monthBounds(year, month)
        _from.value = from
        _to.value = to
    }

    val uiState: StateFlow<EarningsUi> = combine(
        studentRepository.observeAll(),
        lessonRepository.observeAll(),
        workRepository.observeAll(),
        _from,
        _to
    ) { students, lessons, allWorks, from, to ->
        val byStudent = lessons.groupBy { it.studentId }
        val worksByStudent = allWorks.filter { it.date >= from && it.date <= to }.groupBy { it.studentId }
        val rows = students.mapNotNull { student ->
            val held = byStudent[student.id].orEmpty()
                .filter { it.status == LessonStatus.HELD && it.date >= from && it.date <= to }
            val works = worksByStudent[student.id].orEmpty()
            if (held.isEmpty() && works.isEmpty()) return@mapNotNull null

            val earned = held.sumOf { (student.hourlyRate * it.durationMinutes) / 60 } + works.sumOf { it.amount }
            val paid = held.filter { it.paid }.sumOf { (student.hourlyRate * it.durationMinutes) / 60 } +
                works.filter { it.paid }.sumOf { it.amount }
            EarningsRowUi(
                studentId = student.id,
                name = student.name,
                heldCount = held.size,
                workCount = works.size,
                earned = earned,
                paid = paid,
                debt = earned - paid
            )
        }.sortedByDescending { it.earned }

        EarningsUi(
            periodLabel = periodLabel(from, to),
            rows = rows,
            totalEarned = rows.sumOf { it.earned },
            totalPaid = rows.sumOf { it.paid },
            totalDebt = rows.sumOf { it.debt }
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        EarningsUi("", emptyList(), 0, 0, 0)
    )

    private fun periodLabel(from: LocalDate, to: LocalDate): String {
        val fromStr = "${from.dayOfMonth} ${monthGenitive(ctx, from.monthNumber)}"
        val toStr = "${to.dayOfMonth} ${monthGenitive(ctx, to.monthNumber)} ${to.year}"
        return "$fromStr – $toStr"
    }
}

class EarningsViewModelFactory(
    private val ctx: Context,
    private val studentRepository: StudentRepository,
    private val lessonRepository: LessonRepository,
    private val workRepository: WorkRepository,
    private val dateProvider: DateProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return EarningsViewModel(ctx, studentRepository, lessonRepository, workRepository, dateProvider) as T
    }
}
