package com.example.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.AttendanceEntity
import com.example.data.local.CircleEntity
import com.example.data.local.MahabbatDatabase
import com.example.data.local.MemorizationEntity
import com.example.data.local.RevisionEntity
import com.example.data.local.StudentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupResult(
    val success: Boolean,
    val messageAr: String
)

class BackupManager(
    private val context: Context,
    private val database: MahabbatDatabase
) {
    suspend fun exportToUri(uri: Uri): BackupResult = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject()
            root.put("app", "mahabbat_al_quran")
            root.put("schemaVersion", 1)
            root.put("exportedAt", System.currentTimeMillis())

            val circlesArr = JSONArray()
            database.circleDao().getAllCirclesOnce().forEach { c ->
                circlesArr.put(
                    JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("teacherName", c.teacherName)
                        put("level", c.level)
                        put("scheduleNote", c.scheduleNote)
                        put("createdAt", c.createdAt)
                    }
                )
            }
            root.put("circles", circlesArr)

            val studentsArr = JSONArray()
            database.studentDao().getAllStudentsOnce().forEach { s ->
                studentsArr.put(
                    JSONObject().apply {
                        put("id", s.id)
                        put("fullName", s.fullName)
                        put("photoPath", s.photoPath ?: JSONObject.NULL)
                        put("circleId", s.circleId ?: JSONObject.NULL)
                        put("enrollmentDate", s.enrollmentDate)
                        put("phone", s.phone)
                        put("notes", s.notes)
                        put("createdAt", s.createdAt)
                    }
                )
            }
            root.put("students", studentsArr)

            val memArr = JSONArray()
            database.memorizationDao().getAllOnce().forEach { m ->
                memArr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("studentId", m.studentId)
                        put("surahNumber", m.surahNumber)
                        put("surahName", m.surahName)
                        put("fromAyah", m.fromAyah)
                        put("toAyah", m.toAyah)
                        put("amountDescription", m.amountDescription)
                        put("evaluation", m.evaluation)
                        put("dateIso", m.dateIso)
                        put("teacherNotes", m.teacherNotes)
                        put("createdAt", m.createdAt)
                    }
                )
            }
            root.put("memorizationRecords", memArr)

            val revArr = JSONArray()
            database.revisionDao().getAllOnce().forEach { r ->
                revArr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("studentId", r.studentId)
                        put("surahNames", r.surahNames)
                        put("amountDescription", r.amountDescription)
                        put("masteryLevel", r.masteryLevel)
                        put("needsReRevision", r.needsReRevision)
                        put("dateIso", r.dateIso)
                        put("teacherNotes", r.teacherNotes)
                        put("createdAt", r.createdAt)
                    }
                )
            }
            root.put("revisionRecords", revArr)

            val attArr = JSONArray()
            database.attendanceDao().getAllOnce().forEach { a ->
                attArr.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("studentId", a.studentId)
                        put("circleId", a.circleId ?: JSONObject.NULL)
                        put("dateIso", a.dateIso)
                        put("status", a.status)
                        put("note", a.note)
                        put("updatedAt", a.updatedAt)
                    }
                )
            }
            root.put("attendanceRecords", attArr)

            val jsonBytes = root.toString(2).toByteArray(Charsets.UTF_8)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(jsonBytes)
                out.flush()
            } ?: return@withContext BackupResult(false, "تعذر فتح الملف المحدد للحفظ")

            BackupResult(
                true,
                "تم إنشاء النسخة الاحتياطية بنجاح (${circlesArr.length()} حلقة، ${studentsArr.length()} طالبة)"
            )
        }.getOrElse { e ->
            BackupResult(false, "حدث خطأ أثناء النسخ الاحتياطي: ${e.localizedMessage ?: "خطأ غير معروف"}")
        }
    }

    suspend fun importFromUri(uri: Uri): BackupResult = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            } ?: return@withContext BackupResult(false, "تعذر قراءة ملف النسخة الاحتياطية")

            val root = JSONObject(content)
            if (root.optString("app") != "mahabbat_al_quran") {
                return@withContext BackupResult(false, "هذا الملف لا يخص تطبيق محبة القرآن")
            }

            val circlesArr = root.optJSONArray("circles") ?: JSONArray()
            val studentsArr = root.optJSONArray("students") ?: JSONArray()
            val memArr = root.optJSONArray("memorizationRecords") ?: JSONArray()
            val revArr = root.optJSONArray("revisionRecords") ?: JSONArray()
            val attArr = root.optJSONArray("attendanceRecords") ?: JSONArray()

            database.withTransaction {
                database.attendanceDao().deleteAll()
                database.revisionDao().deleteAll()
                database.memorizationDao().deleteAll()
                database.studentDao().deleteAll()
                database.circleDao().deleteAll()

                for (i in 0 until circlesArr.length()) {
                    val o = circlesArr.getJSONObject(i)
                    database.circleDao().insertCircle(
                        CircleEntity(
                            id = o.getLong("id"),
                            name = o.getString("name"),
                            teacherName = o.optString("teacherName"),
                            level = o.optString("level"),
                            scheduleNote = o.optString("scheduleNote"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }

                for (i in 0 until studentsArr.length()) {
                    val o = studentsArr.getJSONObject(i)
                    val rawPhoto = if (o.isNull("photoPath")) null else o.optString("photoPath")
                    val validPhoto = rawPhoto?.takeIf { java.io.File(it).exists() }
                    database.studentDao().insertStudent(
                        StudentEntity(
                            id = o.getLong("id"),
                            fullName = o.getString("fullName"),
                            photoPath = validPhoto,
                            circleId = if (o.isNull("circleId")) null else o.optLong("circleId"),
                            enrollmentDate = o.optString("enrollmentDate"),
                            phone = o.optString("phone"),
                            notes = o.optString("notes"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }

                for (i in 0 until memArr.length()) {
                    val o = memArr.getJSONObject(i)
                    database.memorizationDao().insert(
                        MemorizationEntity(
                            id = o.getLong("id"),
                            studentId = o.getLong("studentId"),
                            surahNumber = o.optInt("surahNumber", 1),
                            surahName = o.optString("surahName"),
                            fromAyah = o.optInt("fromAyah", 1),
                            toAyah = o.optInt("toAyah", 1),
                            amountDescription = o.optString("amountDescription"),
                            evaluation = o.optString("evaluation"),
                            dateIso = o.optString("dateIso"),
                            teacherNotes = o.optString("teacherNotes"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }

                for (i in 0 until revArr.length()) {
                    val o = revArr.getJSONObject(i)
                    database.revisionDao().insert(
                        RevisionEntity(
                            id = o.getLong("id"),
                            studentId = o.getLong("studentId"),
                            surahNames = o.optString("surahNames"),
                            amountDescription = o.optString("amountDescription"),
                            masteryLevel = o.optString("masteryLevel"),
                            needsReRevision = o.optBoolean("needsReRevision", false),
                            dateIso = o.optString("dateIso"),
                            teacherNotes = o.optString("teacherNotes"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }

                for (i in 0 until attArr.length()) {
                    val o = attArr.getJSONObject(i)
                    database.attendanceDao().upsert(
                        AttendanceEntity(
                            id = o.getLong("id"),
                            studentId = o.getLong("studentId"),
                            circleId = if (o.isNull("circleId")) null else o.optLong("circleId"),
                            dateIso = o.optString("dateIso"),
                            status = o.optString("status"),
                            note = o.optString("note"),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            BackupResult(
                true,
                "تمت استعادة البيانات بنجاح (${circlesArr.length()} حلقة، ${studentsArr.length()} طالبة)"
            )
        }.getOrElse { e ->
            BackupResult(false, "فشلت استعادة الملف: ${e.localizedMessage ?: "تأكد من صلاحية النسخة"}")
        }
    }
}
