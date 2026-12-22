package com.application.cadence.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY name")
    fun observeAll(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE archived = 0 ORDER BY name")
    fun observeActive(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE archived = 1 ORDER BY name")
    fun observeArchived(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :id")
    fun observeById(id: Long): Flow<StudentEntity?>

    @Query("UPDATE students SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)

    @Query("SELECT * FROM students") suspend fun getAll(): List<StudentEntity>
    @Query("DELETE FROM students") suspend fun deleteAll()

    @Insert suspend fun insert(s: StudentEntity): Long
    @Update suspend fun update(s: StudentEntity)
    @Delete suspend fun delete(s: StudentEntity)
    @Query("DELETE FROM students WHERE id = :id") suspend fun deleteById(id: Long)
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons WHERE date = :date ORDER BY time")
    fun observeByDate(date: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE date >= :from AND date <= :to ORDER BY date, time")
    fun observeInDateRange(from: String, to: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE studentId = :studentId ORDER BY date DESC")
    fun observeByStudent(studentId: Long): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE groupId = :groupId ORDER BY id")
    fun observeByGroup(groupId: Long): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE status = 'SCHEDULED' AND date <= :date ORDER BY date, time")
    fun observeScheduledUpTo(date: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE status = 'HELD' AND paid = 0 ORDER BY date")
    fun observeUnpaidHeld(): Flow<List<LessonEntity>>

    @Query("UPDATE lessons SET paid = 1 WHERE studentId = :studentId AND status = 'HELD' AND paid = 0")
    suspend fun markStudentDebtsPaid(studentId: Long)

    @Query("SELECT * FROM lessons")
    fun observeAll(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons")
    suspend fun getAll(): List<LessonEntity>

    @Query("SELECT * FROM lessons WHERE id = :id")
    fun observeById(id: Long): Flow<LessonEntity?>

    @Query("SELECT * FROM lessons WHERE id = :id")
    suspend fun getById(id: Long): LessonEntity?

    @Insert suspend fun insert(l: LessonEntity): Long
    @Update suspend fun update(l: LessonEntity)
    @Delete suspend fun delete(l: LessonEntity)
    @Query("DELETE FROM lessons WHERE id = :id") suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM lessons WHERE studentId = :studentId AND status = 'SCHEDULED' AND date >= :fromDate AND time = :time AND CAST(strftime('%w', date) AS INTEGER) = :sqliteDow")
    suspend fun countScheduledBySlot(studentId: Long, fromDate: String, time: String, sqliteDow: Int): Int

    @Query("DELETE FROM lessons WHERE studentId = :studentId AND status = 'SCHEDULED' AND date >= :fromDate AND time = :time AND CAST(strftime('%w', date) AS INTEGER) = :sqliteDow")
    suspend fun deleteScheduledBySlot(studentId: Long, fromDate: String, time: String, sqliteDow: Int)

    @Query("DELETE FROM lessons WHERE studentId = :studentId AND status = 'SCHEDULED' AND date >= :fromDate")
    suspend fun deleteScheduledByStudent(studentId: Long, fromDate: String)

    @Query("SELECT COUNT(*) FROM lessons WHERE studentId = :studentId AND status = 'SCHEDULED' AND date >= :fromDate")
    suspend fun countScheduledByStudent(studentId: Long, fromDate: String): Int

    @Query("SELECT COUNT(*) FROM lessons WHERE studentId = :studentId AND status = 'SCHEDULED' AND date >= :from AND date <= :to")
    suspend fun countScheduledInRange(studentId: Long, from: String, to: String): Int

    @Query("DELETE FROM lessons WHERE studentId = :studentId AND status = 'SCHEDULED' AND date >= :from AND date <= :to")
    suspend fun deleteScheduledInRange(studentId: Long, from: String, to: String)

    @Query("SELECT COUNT(*) FROM lessons WHERE status = 'SCHEDULED' AND date >= :from AND date <= :to")
    suspend fun countScheduledInRangeAll(from: String, to: String): Int

    @Query("DELETE FROM lessons WHERE status = 'SCHEDULED' AND date >= :from AND date <= :to")
    suspend fun deleteScheduledInRangeAll(from: String, to: String)
}

@Dao
interface BreakDao {
    @Query("SELECT * FROM breaks ORDER BY fromDate")
    fun observeAll(): Flow<List<BreakEntity>>

    @Query("SELECT * FROM breaks") suspend fun getAll(): List<BreakEntity>
    @Query("DELETE FROM breaks") suspend fun deleteAll()

    @Insert suspend fun insert(b: BreakEntity): Long
    @Query("DELETE FROM breaks WHERE id = :id") suspend fun deleteById(id: Long)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules WHERE studentId = :studentId")
    fun observeByStudent(studentId: Long): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules") suspend fun getAll(): List<ScheduleEntity>

    @Insert suspend fun insert(s: ScheduleEntity): Long
    @Update suspend fun update(s: ScheduleEntity)
    @Query("DELETE FROM schedules WHERE id = :id") suspend fun deleteById(id: Long)
    @Query("DELETE FROM schedules WHERE studentId = :studentId") suspend fun deleteByStudent(studentId: Long)
}

@Dao
interface WorkDao {
    @Query("SELECT * FROM works ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<WorkEntity>>

    @Query("SELECT * FROM works WHERE studentId = :studentId ORDER BY date DESC, id DESC")
    fun observeByStudent(studentId: Long): Flow<List<WorkEntity>>

    @Query("SELECT * FROM works") suspend fun getAll(): List<WorkEntity>

    @Insert suspend fun insert(w: WorkEntity): Long
    @Update suspend fun update(w: WorkEntity)
    @Query("DELETE FROM works WHERE id = :id") suspend fun deleteById(id: Long)

    @Query("UPDATE works SET paid = 1 WHERE studentId = :studentId AND paid = 0")
    suspend fun markStudentPaid(studentId: Long)
}

@Database(
    entities = [StudentEntity::class, LessonEntity::class, ScheduleEntity::class, WorkEntity::class, BreakEntity::class],
    version = 11
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun lessonDao(): LessonDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun workDao(): WorkDao
    abstract fun breakDao(): BreakDao
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `breaks` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`studentId` INTEGER, " +
                "`fromDate` TEXT NOT NULL, " +
                "`toDate` TEXT NOT NULL, " +
                "FOREIGN KEY(`studentId`) REFERENCES `students`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_breaks_studentId` ON `breaks` (`studentId`)")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `works` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`studentId` INTEGER NOT NULL, " +
                "`date` TEXT NOT NULL, " +
                "`description` TEXT NOT NULL, " +
                "`amount` INTEGER NOT NULL, " +
                "`paid` INTEGER NOT NULL, " +
                "FOREIGN KEY(`studentId`) REFERENCES `students`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_works_studentId` ON `works` (`studentId`)")
    }
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE lessons ADD COLUMN durationMinutes INTEGER NOT NULL DEFAULT 60")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN timezone TEXT NOT NULL DEFAULT 'Europe/Moscow'")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `schedules` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`studentId` INTEGER NOT NULL, " +
                "`dayOfWeek` TEXT NOT NULL, " +
                "`time` TEXT NOT NULL, " +
                "`durationMinutes` INTEGER NOT NULL, " +
                "`active` INTEGER NOT NULL, " +
                "FOREIGN KEY(`studentId`) REFERENCES `students`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_schedules_studentId` ON `schedules` (`studentId`)")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN hourlyRate INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN lessonDurationMinutes INTEGER NOT NULL DEFAULT 60")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE lessons ADD COLUMN groupId INTEGER")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS packages")
        db.execSQL(
            "CREATE TABLE lessons_new (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "studentId INTEGER NOT NULL, " +
                "date TEXT NOT NULL, " +
                "time TEXT NOT NULL, " +
                "durationMinutes INTEGER NOT NULL, " +
                "status TEXT NOT NULL, " +
                "lessonNumber INTEGER, " +
                "packageId INTEGER, " +
                "paid INTEGER NOT NULL, " +
                "groupId INTEGER, " +
                "FOREIGN KEY(studentId) REFERENCES students(id) ON DELETE CASCADE)"
        )
        db.execSQL("INSERT INTO lessons_new SELECT * FROM lessons")
        db.execSQL("DROP TABLE lessons")
        db.execSQL("ALTER TABLE lessons_new RENAME TO lessons")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_lessons_studentId ON lessons (studentId)")
    }
}