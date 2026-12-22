package com.application.cadence

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.application.cadence.core.BreakRepository
import com.application.cadence.core.LessonRepository
import com.application.cadence.core.ScheduleRepository
import com.application.cadence.core.StudentRepository
import com.application.cadence.core.WorkRepository
import com.application.cadence.data.backup.BackupManager
import com.application.cadence.data.local.AppDatabase
import com.application.cadence.presentation.common.DateProvider
import com.application.cadence.data.local.MIGRATION_1_2
import com.application.cadence.data.local.MIGRATION_2_3
import com.application.cadence.data.local.MIGRATION_3_4
import com.application.cadence.data.local.MIGRATION_4_5
import com.application.cadence.data.local.MIGRATION_5_6
import com.application.cadence.data.local.MIGRATION_6_7
import com.application.cadence.data.local.MIGRATION_7_8
import com.application.cadence.data.local.MIGRATION_8_9
import com.application.cadence.data.local.MIGRATION_9_10
import com.application.cadence.data.local.MIGRATION_10_11
import com.application.cadence.data.notifications.NotificationScheduler
import com.application.cadence.presentation.common.LocaleHelper
import com.application.cadence.data.repository.BreakRepositoryImpl
import com.application.cadence.data.repository.LessonRepositoryImpl
import com.application.cadence.data.repository.ScheduleRepositoryImpl
import com.application.cadence.data.repository.StudentRepositoryImpl
import com.application.cadence.data.repository.WorkRepositoryImpl
import com.application.cadence.data.schedule.ScheduleGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CadenceApplication : Application() {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "cadence.db")
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4,
                MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
                MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11
            )
            .build()
    }

    val studentRepository: StudentRepository by lazy { StudentRepositoryImpl(database.studentDao()) }
    val lessonRepository: LessonRepository by lazy { LessonRepositoryImpl(database.lessonDao()) }
    val scheduleRepository: ScheduleRepository by lazy { ScheduleRepositoryImpl(database.scheduleDao()) }
    val workRepository: WorkRepository by lazy { WorkRepositoryImpl(database.workDao()) }
    val breakRepository: BreakRepository by lazy { BreakRepositoryImpl(database.breakDao()) }
    val backupManager: BackupManager by lazy { BackupManager(database) }
    val dateProvider = DateProvider()

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        NotificationScheduler.ensureChannel(this)
        appScope.launch {
            lessonRepository.observeAll().collectLatest { lessons ->
                NotificationScheduler.sync(this@CadenceApplication, lessons)
            }
        }
        appScope.launch {
            val studentIds = studentRepository.observeActive().first().map { it.id }
            ScheduleGenerator.topUpAll(scheduleRepository, lessonRepository, breakRepository.observeAll().first(), studentIds)
        }
    }
}
