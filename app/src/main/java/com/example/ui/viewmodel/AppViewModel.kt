package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupResult
import com.example.data.backup.PdfReportData
import com.example.data.backup.PdfReportGenerator
import com.example.data.local.AttendanceEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.CircleEntity
import com.example.data.local.MemorizationEntity
import com.example.data.local.RevisionEntity
import com.example.data.local.StudentEntity
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.SecuritySettings
import com.example.data.repository.QuranRepository
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardStats(
    val circleCount: Int = 0,
    val studentCount: Int = 0,
    val presentToday: Int = 0,
    val absentToday: Int = 0,
    val lateToday: Int = 0,
    val memorizationsToday: Int = 0,
    val revisionsNeedingReview: Int = 0,
    val todayDateIso: String = DateUtils.todayIso()
)

data class AppUiState(
    val circles: List<CircleEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val memorizations: List<MemorizationEntity> = emptyList(),
    val revisions: List<RevisionEntity> = emptyList(),
    val attendances: List<AttendanceEntity> = emptyList(),
    val stats: DashboardStats = DashboardStats(),
    val security: SecuritySettings = SecuritySettings(),
    val isUnlocked: Boolean = true,
    val isLoaded: Boolean = false
)

class AppViewModel(
    private val repository: QuranRepository,
    private val preferences: AppPreferences,
    private val backupManager: BackupManager
) : ViewModel() {

    private val _sessionUnlocked = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val uiState: StateFlow<AppUiState> = combine(
        repository.circles,
        repository.students,
        repository.memorizations,
        repository.revisions,
        repository.attendances
    ) { circles, students, mems, revs, atts ->
        Tuple5(circles, students, mems, revs, atts)
    }.combine(
        combine(preferences.securitySettings, _sessionUnlocked) { sec, unlocked -> sec to unlocked }
    ) { data, (sec, unlocked) ->
        val today = DateUtils.todayIso()
        val todayAtt = data.attendances.filter { it.dateIso == today }
        val stats = DashboardStats(
            circleCount = data.circles.size,
            studentCount = data.students.size,
            presentToday = todayAtt.count { it.status == AttendanceStatus.PRESENT.name },
            absentToday = todayAtt.count { it.status == AttendanceStatus.ABSENT.name },
            lateToday = todayAtt.count { it.status == AttendanceStatus.LATE.name },
            memorizationsToday = data.memorizations.count { it.dateIso == today },
            revisionsNeedingReview = data.revisions.count { it.needsReRevision },
            todayDateIso = today
        )
        AppUiState(
            circles = data.circles,
            students = data.students,
            memorizations = data.memorizations,
            revisions = data.revisions,
            attendances = data.attendances,
            stats = stats,
            security = sec,
            isUnlocked = !sec.isPinEnabled || !sec.hasPinSet || unlocked,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    // ---- Circles ----
    fun saveCircle(id: Long = 0, name: String, teacherName: String, level: String, scheduleNote: String) {
        viewModelScope.launch {
            if (id == 0L) {
                repository.insertCircle(
                    CircleEntity(
                        name = name.trim(),
                        teacherName = teacherName.trim(),
                        level = level.trim(),
                        scheduleNote = scheduleNote.trim()
                    )
                )
                _statusMessage.value = "تمت إضافة الحلقة بنجاح"
            } else {
                val existing = uiState.value.circles.firstOrNull { it.id == id } ?: return@launch
                repository.updateCircle(
                    existing.copy(
                        name = name.trim(),
                        teacherName = teacherName.trim(),
                        level = level.trim(),
                        scheduleNote = scheduleNote.trim()
                    )
                )
                _statusMessage.value = "تم تحديث بيانات الحلقة"
            }
        }
    }

    fun deleteCircle(circle: CircleEntity) {
        viewModelScope.launch {
            repository.deleteCircle(circle)
            _statusMessage.value = "تم حذف الحلقة"
        }
    }

    // ---- Students ----
    fun saveStudent(
        id: Long = 0,
        fullName: String,
        circleId: Long?,
        enrollmentDate: String,
        phone: String,
        notes: String,
        pickedPhotoUri: Uri?,
        existingPhotoPath: String?,
        onSaved: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val savedPhotoPath = if (pickedPhotoUri != null) {
                repository.saveStudentPhotoLocally(pickedPhotoUri) ?: existingPhotoPath
            } else {
                existingPhotoPath
            }
            if (id == 0L) {
                repository.insertStudent(
                    StudentEntity(
                        fullName = fullName.trim(),
                        photoPath = savedPhotoPath,
                        circleId = circleId,
                        enrollmentDate = enrollmentDate.ifBlank { DateUtils.todayIso() },
                        phone = phone.trim(),
                        notes = notes.trim()
                    )
                )
                _statusMessage.value = "تمت إضافة الطالبة بنجاح"
            } else {
                val existing = uiState.value.students.firstOrNull { it.id == id } ?: return@launch
                repository.updateStudent(
                    existing.copy(
                        fullName = fullName.trim(),
                        photoPath = savedPhotoPath,
                        circleId = circleId,
                        enrollmentDate = enrollmentDate.ifBlank { existing.enrollmentDate },
                        phone = phone.trim(),
                        notes = notes.trim()
                    )
                )
                _statusMessage.value = "تم تحديث بيانات الطالبة"
            }
            onSaved?.invoke()
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            _statusMessage.value = "تم حذف ملف الطالبة"
        }
    }

    // ---- Memorization ----
    fun saveMemorization(record: MemorizationEntity) {
        viewModelScope.launch {
            if (record.id == 0L) {
                repository.insertMemorization(record)
                _statusMessage.value = "تم تسجيل الحفظ بنجاح"
            } else {
                repository.updateMemorization(record)
                _statusMessage.value = "تم تعديل سجل الحفظ"
            }
        }
    }

    fun deleteMemorization(record: MemorizationEntity) {
        viewModelScope.launch {
            repository.deleteMemorization(record)
            _statusMessage.value = "تم حذف سجل الحفظ"
        }
    }

    // ---- Revision ----
    fun saveRevision(record: RevisionEntity) {
        viewModelScope.launch {
            if (record.id == 0L) {
                repository.insertRevision(record)
                _statusMessage.value = "تم تسجيل المراجعة بنجاح"
            } else {
                repository.updateRevision(record)
                _statusMessage.value = "تم تعديل سجل المراجعة"
            }
        }
    }

    fun toggleNeedsReRevision(record: RevisionEntity) {
        viewModelScope.launch {
            repository.updateRevision(record.copy(needsReRevision = !record.needsReRevision))
        }
    }

    fun deleteRevision(record: RevisionEntity) {
        viewModelScope.launch {
            repository.deleteRevision(record)
            _statusMessage.value = "تم حذف سجل المراجعة"
        }
    }

    // ---- Attendance ----
    fun saveAttendance(
        studentId: Long,
        circleId: Long?,
        dateIso: String,
        status: AttendanceStatus,
        note: String
    ) {
        viewModelScope.launch {
            val existing = uiState.value.attendances.firstOrNull {
                it.studentId == studentId && it.dateIso == dateIso
            }
            repository.upsertAttendance(
                AttendanceEntity(
                    id = existing?.id ?: 0,
                    studentId = studentId,
                    circleId = circleId,
                    dateIso = dateIso,
                    status = status.name,
                    note = note.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun markAllPresentForCircle(circleId: Long?, dateIso: String) {
        viewModelScope.launch {
            val targets = uiState.value.students.filter {
                circleId == null || it.circleId == circleId
            }
            targets.forEach { student ->
                val existing = uiState.value.attendances.firstOrNull {
                    it.studentId == student.id && it.dateIso == dateIso
                }
                repository.upsertAttendance(
                    AttendanceEntity(
                        id = existing?.id ?: 0,
                        studentId = student.id,
                        circleId = student.circleId,
                        dateIso = dateIso,
                        status = AttendanceStatus.PRESENT.name,
                        note = existing?.note.orEmpty(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            _statusMessage.value = "تم تحضير جميع الطالبات (${targets.size})"
        }
    }

    // ---- Security / PIN ----
    fun saveTeacherName(name: String) {
        viewModelScope.launch {
            preferences.saveTeacherName(name)
            _statusMessage.value = "تم حفظ الاسم"
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            preferences.setPin(pin)
            _sessionUnlocked.value = true
            _statusMessage.value = "تم تفعيل رمز PIN بنجاح"
        }
    }

    fun disablePin() {
        viewModelScope.launch {
            preferences.clearPin()
            _sessionUnlocked.value = true
            _statusMessage.value = "تم تعطيل رمز PIN"
        }
    }

    fun lockNow() {
        _sessionUnlocked.value = false
    }

    fun verifyPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = preferences.verifyPin(pin)
            if (ok) {
                _sessionUnlocked.value = true
            }
            onResult(ok)
        }
    }

    // ---- Backup & PDF ----
    fun exportBackup(uri: Uri, onComplete: (BackupResult) -> Unit) {
        viewModelScope.launch {
            val res = backupManager.exportToUri(uri)
            _statusMessage.value = res.messageAr
            onComplete(res)
        }
    }

    fun importBackup(uri: Uri, onComplete: (BackupResult) -> Unit) {
        viewModelScope.launch {
            val res = backupManager.importFromUri(uri)
            _statusMessage.value = res.messageAr
            onComplete(res)
        }
    }

    fun exportPdf(context: Context, data: PdfReportData) {
        viewModelScope.launch {
            val res = PdfReportGenerator.generateAndShare(context, data)
            if (res.isSuccess) {
                _statusMessage.value = "تم إنشاء ملف PDF بنجاح"
            } else {
                _statusMessage.value = "تعذر تصدير PDF: ${res.exceptionOrNull()?.localizedMessage ?: ""}"
            }
        }
    }

    private data class Tuple5<A, B, C, D, E>(
        val circles: A,
        val students: B,
        val memorizations: C,
        val revisions: D,
        val attendances: E
    )

    companion object {
        fun factory(
            repository: QuranRepository,
            preferences: AppPreferences,
            backupManager: BackupManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AppViewModel(repository, preferences, backupManager) as T
            }
        }
    }
}
