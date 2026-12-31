package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class EvaluationLevel(val labelAr: String, val score: Int) {
    EXCELLENT("ممتاز", 4),
    VERY_GOOD("جيد جداً", 3),
    GOOD("جيد", 2),
    NEEDS_REVIEW("يحتاج مراجعة", 1);

    companion object {
        fun fromName(name: String): EvaluationLevel =
            entries.firstOrNull { it.name == name } ?: GOOD
    }
}

enum class AttendanceStatus(val labelAr: String) {
    PRESENT("حاضرة"),
    ABSENT("غائبة"),
    LATE("متأخرة");

    companion object {
        fun fromName(name: String): AttendanceStatus =
            entries.firstOrNull { it.name == name } ?: PRESENT
    }
}

@Entity(tableName = "circles")
data class CircleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val teacherName: String,
    val level: String,
    val scheduleNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = CircleEntity::class,
            parentColumns = ["id"],
            childColumns = ["circleId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("circleId")]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val photoPath: String? = null,
    val circleId: Long? = null,
    val enrollmentDate: String,
    val phone: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "memorization_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("dateIso")]
)
data class MemorizationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val surahNumber: Int,
    val surahName: String,
    val fromAyah: Int,
    val toAyah: Int,
    val amountDescription: String,
    val evaluation: String,
    val dateIso: String,
    val teacherNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "revision_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("dateIso")]
)
data class RevisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val surahNames: String,
    val amountDescription: String,
    val masteryLevel: String,
    val needsReRevision: Boolean = false,
    val dateIso: String,
    val teacherNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CircleEntity::class,
            parentColumns = ["id"],
            childColumns = ["circleId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("studentId"),
        Index("circleId"),
        Index(value = ["studentId", "dateIso"], unique = true)
    ]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val circleId: Long? = null,
    val dateIso: String,
    val status: String,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
