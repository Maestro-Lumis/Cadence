package com.application.cadence.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object TodayRoute

@Serializable
object CalendarRoute

@Serializable
object StudentsRoute

@Serializable
object ProfileRoute

@Serializable
object SettingsRoute

@Serializable
object DebtsRoute

@Serializable
object EarningsRoute

@Serializable
object BackupRoute

@Serializable
object AddStudentRoute

@Serializable
data class AddLessonRoute(val date: String? = null)

@Serializable
data class EditLessonRoute(val lessonId: Long)

@Serializable
data class GroupLessonRoute(val groupId: Long)

@Serializable
data class StudentProfileRoute(val studentId: Long)

@Serializable
data class ScheduleRoute(val studentId: Long)

@Serializable
data class ReportRoute(val studentId: Long)

@Serializable
data class EditStudentRoute(val studentId: Long)

/** studentId == 0 shows breaks that apply to every student. */
@Serializable
data class BreaksRoute(val studentId: Long)