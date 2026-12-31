package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AttendanceEntity
import com.example.data.local.CircleEntity
import com.example.data.local.MahabbatDatabase
import com.example.data.local.MemorizationEntity
import com.example.data.local.RevisionEntity
import com.example.data.local.StudentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class QuranRepository(
    private val context: Context,
    val database: MahabbatDatabase
) {
    private val circleDao = database.circleDao()
    private val studentDao = database.studentDao()
    private val memorizationDao = database.memorizationDao()
    private val revisionDao = database.revisionDao()
    private val attendanceDao = database.attendanceDao()

    val circles: Flow<List<CircleEntity>> = circleDao.observeAllCircles()
    val students: Flow<List<StudentEntity>> = studentDao.observeAllStudents()
    val memorizations: Flow<List<MemorizationEntity>> = memorizationDao.observeAll()
    val revisions: Flow<List<RevisionEntity>> = revisionDao.observeAll()
    val attendances: Flow<List<AttendanceEntity>> = attendanceDao.observeAll()

    suspend fun insertCircle(circle: CircleEntity): Long = circleDao.insertCircle(circle)
    suspend fun updateCircle(circle: CircleEntity) = circleDao.updateCircle(circle)
    suspend fun deleteCircle(circle: CircleEntity) = circleDao.deleteCircle(circle)

    suspend fun insertStudent(student: StudentEntity): Long = studentDao.insertStudent(student)
    suspend fun updateStudent(student: StudentEntity) = studentDao.updateStudent(student)
    suspend fun deleteStudent(student: StudentEntity) {
        student.photoPath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching { File(path).takeIf { it.exists() }?.delete() }
            }
        }
        studentDao.deleteStudent(student)
    }

    suspend fun saveStudentPhotoLocally(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "avatars").apply { mkdirs() }
            val dest = File(dir, "student_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            dest.absolutePath
        }.getOrNull()
    }

    suspend fun insertMemorization(record: MemorizationEntity): Long = memorizationDao.insert(record)
    suspend fun updateMemorization(record: MemorizationEntity) = memorizationDao.update(record)
    suspend fun deleteMemorization(record: MemorizationEntity) = memorizationDao.delete(record)

    suspend fun insertRevision(record: RevisionEntity): Long = revisionDao.insert(record)
    suspend fun updateRevision(record: RevisionEntity) = revisionDao.update(record)
    suspend fun deleteRevision(record: RevisionEntity) = revisionDao.delete(record)

    suspend fun upsertAttendance(record: AttendanceEntity): Long = attendanceDao.upsert(record)
    suspend fun deleteAttendanceById(id: Long) = attendanceDao.deleteById(id)
}
