package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CircleDao {
    @Query("SELECT * FROM circles ORDER BY createdAt DESC")
    fun observeAllCircles(): Flow<List<CircleEntity>>

    @Query("SELECT * FROM circles ORDER BY createdAt DESC")
    suspend fun getAllCirclesOnce(): List<CircleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircle(circle: CircleEntity): Long

    @Update
    suspend fun updateCircle(circle: CircleEntity)

    @Delete
    suspend fun deleteCircle(circle: CircleEntity)

    @Query("DELETE FROM circles")
    suspend fun deleteAll()
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY fullName COLLATE NOCASE ASC")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY id ASC")
    suspend fun getAllStudentsOnce(): List<StudentEntity>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    fun observeStudentById(id: Long): Flow<StudentEntity?>

    @Query("SELECT * FROM students WHERE circleId = :circleId ORDER BY fullName COLLATE NOCASE ASC")
    fun observeStudentsByCircle(circleId: Long): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("DELETE FROM students")
    suspend fun deleteAll()
}

@Dao
interface MemorizationDao {
    @Query("SELECT * FROM memorization_records ORDER BY dateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<MemorizationEntity>>

    @Query("SELECT * FROM memorization_records ORDER BY id ASC")
    suspend fun getAllOnce(): List<MemorizationEntity>

    @Query("SELECT * FROM memorization_records WHERE studentId = :studentId ORDER BY dateIso DESC, createdAt DESC")
    fun observeByStudent(studentId: Long): Flow<List<MemorizationEntity>>

    @Query("SELECT * FROM memorization_records WHERE dateIso = :dateIso ORDER BY createdAt DESC")
    fun observeByDate(dateIso: String): Flow<List<MemorizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: MemorizationEntity): Long

    @Update
    suspend fun update(record: MemorizationEntity)

    @Delete
    suspend fun delete(record: MemorizationEntity)

    @Query("DELETE FROM memorization_records")
    suspend fun deleteAll()
}

@Dao
interface RevisionDao {
    @Query("SELECT * FROM revision_records ORDER BY dateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<RevisionEntity>>

    @Query("SELECT * FROM revision_records ORDER BY id ASC")
    suspend fun getAllOnce(): List<RevisionEntity>

    @Query("SELECT * FROM revision_records WHERE studentId = :studentId ORDER BY dateIso DESC, createdAt DESC")
    fun observeByStudent(studentId: Long): Flow<List<RevisionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RevisionEntity): Long

    @Update
    suspend fun update(record: RevisionEntity)

    @Delete
    suspend fun delete(record: RevisionEntity)

    @Query("DELETE FROM revision_records")
    suspend fun deleteAll()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY dateIso DESC, updatedAt DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records ORDER BY id ASC")
    suspend fun getAllOnce(): List<AttendanceEntity>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId ORDER BY dateIso DESC")
    fun observeByStudent(studentId: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE dateIso = :dateIso")
    fun observeByDate(dateIso: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: AttendanceEntity): Long

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAll()
}
