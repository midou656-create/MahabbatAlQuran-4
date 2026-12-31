package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.backup.PdfReportData
import com.example.data.backup.PdfReportSection
import com.example.data.local.AttendanceStatus
import com.example.data.local.EvaluationLevel
import com.example.data.local.MemorizationEntity
import com.example.data.local.QuranSurahs
import com.example.data.local.RevisionEntity
import com.example.data.local.StudentEntity
import com.example.ui.components.AttendancePill
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EvaluationBadge
import com.example.ui.components.StudentAvatar
import com.example.ui.components.SurahPickerSheet
import com.example.ui.theme.AmberLate
import com.example.ui.theme.AmberLateBg
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorder
import com.example.ui.viewmodel.AppUiState
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
    studentId: Long,
    uiState: AppUiState,
    onBack: () -> Unit,
    onUpdateStudent: (
        id: Long,
        fullName: String,
        circleId: Long?,
        enrollmentDate: String,
        phone: String,
        notes: String,
        pickedPhotoUri: Uri?,
        existingPhotoPath: String?
    ) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onSaveMemorization: (MemorizationEntity) -> Unit,
    onDeleteMemorization: (MemorizationEntity) -> Unit,
    onSaveRevision: (RevisionEntity) -> Unit,
    onToggleReRevision: (RevisionEntity) -> Unit,
    onDeleteRevision: (RevisionEntity) -> Unit,
    onExportPdf: (android.content.Context, PdfReportData) -> Unit
) {
    val context = LocalContext.current
    val student = uiState.students.firstOrNull { it.id == studentId }
    if (student == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("ملف الطالبة") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع")
                        }
                    }
                )
            }
        ) { p ->
            EmptyStateCard(
                icon = Icons.Filled.MenuBook,
                title = "الطالبة غير موجودة",
                subtitle = "ربما تم حذف ملف الطالبة.",
                buttonLabel = "عودة",
                onButtonClick = onBack,
                modifier = Modifier.padding(p).padding(20.dp)
            )
        }
        return
    }

    val circleName = student.circleId?.let { id -> uiState.circles.firstOrNull { it.id == id }?.name } ?: "بدون حلقة"
    val memRecords = uiState.memorizations.filter { it.studentId == studentId }
    val revRecords = uiState.revisions.filter { it.studentId == studentId }
    val attRecords = uiState.attendances.filter { it.studentId == studentId }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditStudent by remember { mutableStateOf(false) }
    var showDeleteStudent by remember { mutableStateOf(false) }
    var showMemDialog by remember { mutableStateOf(false) }
    var editingMem by remember { mutableStateOf<MemorizationEntity?>(null) }
    var showRevDialog by remember { mutableStateOf(false) }
    var editingRev by remember { mutableStateOf<RevisionEntity?>(null) }

    val presentCount = attRecords.count { it.status == AttendanceStatus.PRESENT.name }
    val absentCount = attRecords.count { it.status == AttendanceStatus.ABSENT.name }
    val lateCount = attRecords.count { it.status == AttendanceStatus.LATE.name }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            onExportPdf(
                                context,
                                PdfReportData(
                                    fileName = "student_report_${student.id}_${DateUtils.todayIso()}",
                                    title = "تقرير الطالبة: ${student.fullName}",
                                    subtitle = "الحلقة: $circleName • تاريخ التقرير: ${DateUtils.formatArabicDate(DateUtils.todayIso())}",
                                    summaryItems = listOf(
                                        "سجلات الحفظ" to memRecords.size.toString(),
                                        "سجلات المراجعة" to revRecords.size.toString(),
                                        "أيام الحضور" to presentCount.toString(),
                                        "أيام الغياب" to absentCount.toString()
                                    ),
                                    sections = listOf(
                                        PdfReportSection(
                                            heading = "سجل حفظ القرآن الكريم",
                                            rows = memRecords.map { m ->
                                                "${DateUtils.formatArabicDate(m.dateIso)} | سورة ${m.surahName} (${m.fromAyah} - ${m.toAyah}) | ${m.amountDescription.ifBlank { "-" }} | التقييم: ${EvaluationLevel.fromName(m.evaluation).labelAr}" +
                                                    if (m.teacherNotes.isNotBlank()) " — ملاحظة: ${m.teacherNotes}" else ""
                                            }
                                        ),
                                        PdfReportSection(
                                            heading = "سجل المراجعة",
                                            rows = revRecords.map { r ->
                                                "${DateUtils.formatArabicDate(r.dateIso)} | ${r.surahNames} | المقدار: ${r.amountDescription.ifBlank { "-" }} | الإتقان: ${EvaluationLevel.fromName(r.masteryLevel).labelAr}" +
                                                    if (r.needsReRevision) " [تحتاج إعادة مراجعة]" else ""
                                            }
                                        ),
                                        PdfReportSection(
                                            heading = "سجل الحضور والغياب",
                                            rows = attRecords.map { a ->
                                                "${DateUtils.formatArabicDate(a.dateIso)} | الحالة: ${AttendanceStatus.fromName(a.status).labelAr}" +
                                                    if (a.note.isNotBlank()) " — ${a.note}" else ""
                                            }
                                        )
                                    )
                                )
                            )
                        },
                        modifier = Modifier.testTag("export_student_pdf_btn")
                    ) {
                        Icon(
                            Icons.Filled.PictureAsPdf,
                            contentDescription = "تصدير تقرير PDF",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { showEditStudent = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل بيانات الطالبة", tint = ChampagneGold)
                    }
                    IconButton(onClick = { showDeleteStudent = true }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف الطالبة", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingMem = null
                            showMemDialog = true
                        } else {
                            editingRev = null
                            showRevDialog = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.testTag(if (selectedTab == 0) "add_mem_fab" else "add_rev_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = if (selectedTab == 0) "إضافة حفظ" else "إضافة مراجعة")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Student Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            StudentAvatar(
                                photoPath = student.photoPath,
                                contentDescription = student.fullName,
                                size = 72.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = student.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "الحلقة: $circleName",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "تاريخ التسجيل: ${student.enrollmentDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (student.phone.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = ChampagneGold)
                                        Text(
                                            text = student.phone,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        if (student.notes.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "ملاحظات: ${student.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniStat("الحفظ", memRecords.size.toString())
                            MiniStat("المراجعة", revRecords.size.toString())
                            MiniStat("الحضور", presentCount.toString())
                            MiniStat("الغياب", absentCount.toString())
                            MiniStat("التأخر", lateCount.toString())
                        }
                    }
                }
            }

            // Tabs
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("الحفظ (${memRecords.size})") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("المراجعة (${revRecords.size})") }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("الحضور (${attRecords.size})") }
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (memRecords.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.MenuBook,
                                title = "لا توجد سجلات حفظ بعد",
                                subtitle = "أضيفي أول سجل حفظ يومي مع اسم السورة ونطاق الآيات والتقييم.",
                                buttonLabel = "تسجيل حفظ جديد",
                                onButtonClick = {
                                    editingMem = null
                                    showMemDialog = true
                                }
                            )
                        }
                    } else {
                        items(memRecords, key = { it.id }) { m ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "سورة ${m.surahName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        EvaluationBadge(m.evaluation)
                                    }
                                    Text(
                                        text = "من الآية ${m.fromAyah} إلى الآية ${m.toAyah} • ${DateUtils.formatArabicDate(m.dateIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (m.amountDescription.isNotBlank()) {
                                        Text(
                                            text = "مقدار الحفظ: ${m.amountDescription}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChampagneGold
                                        )
                                    }
                                    if (m.teacherNotes.isNotBlank()) {
                                        Text(
                                            text = "ملاحظة المعلمة: ${m.teacherNotes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = {
                                            editingMem = m
                                            showMemDialog = true
                                        }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = ChampagneGold, modifier = Modifier.size(19.dp))
                                        }
                                        IconButton(onClick = { onDeleteMemorization(m) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (revRecords.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Replay,
                                title = "لا توجد سجلات مراجعة بعد",
                                subtitle = "سجّلي السور التي تمت مراجعتها ومستوى إتقانها ومتابعة ما يحتاج إعادة.",
                                buttonLabel = "تسجيل مراجعة جديدة",
                                onButtonClick = {
                                    editingRev = null
                                    showRevDialog = true
                                }
                            )
                        }
                    } else {
                        items(revRecords, key = { it.id }) { r ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    1.dp,
                                    if (r.needsReRevision) AmberLate.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = r.surahNames,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        EvaluationBadge(r.masteryLevel)
                                    }
                                    Text(
                                        text = "${DateUtils.formatArabicDate(r.dateIso)} • المقدار: ${r.amountDescription.ifBlank { "غير محدد" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (r.needsReRevision) {
                                        Surface(
                                            shape = RoundedCornerShape(50.dp),
                                            color = AmberLateBg
                                        ) {
                                            Text(
                                                text = "تحتاج إلى إعادة مراجعة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberLate,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (r.teacherNotes.isNotBlank()) {
                                        Text(
                                            text = "ملاحظة: ${r.teacherNotes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(onClick = { onToggleReRevision(r) }) {
                                            Text(
                                                text = if (r.needsReRevision) "إلغاء وسم الإعادة" else "وسم لإعادة المراجعة",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                editingRev = r
                                                showRevDialog = true
                                            }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = ChampagneGold, modifier = Modifier.size(19.dp))
                                            }
                                            IconButton(onClick = { onDeleteRevision(r) }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (attRecords.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.EventAvailable,
                                title = "لا يوجد سجل حضور بعد",
                                subtitle = "استخدمي تبويب الحضور لتسجيل حضور وغياب وتأخر الطالبة يومياً."
                            )
                        }
                    } else {
                        items(attRecords, key = { it.id }) { a ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = DateUtils.formatArabicDate(a.dateIso),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (a.note.isNotBlank()) {
                                            Text(
                                                text = a.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    AttendancePill(a.status)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditStudent) {
        StudentFormDialog(
            initial = student,
            circles = uiState.circles,
            onDismiss = { showEditStudent = false },
            onSave = { name, circleId, date, phone, notes, photoUri ->
                onUpdateStudent(student.id, name, circleId, date, phone, notes, photoUri, student.photoPath)
                showEditStudent = false
            }
        )
    }

    if (showDeleteStudent) {
        ConfirmDeleteDialog(
            title = "حذف ملف الطالبة",
            message = "هل أنتِ متأكدة من حذف ملف «${student.fullName}» وجميع سجلات الحفظ والمراجعة والحضور الخاصة بها؟",
            onConfirm = {
                showDeleteStudent = false
                onDeleteStudent(student)
                onBack()
            },
            onDismiss = { showDeleteStudent = false }
        )
    }

    if (showMemDialog) {
        MemorizationDialog(
            studentId = student.id,
            initial = editingMem,
            onDismiss = { showMemDialog = false },
            onSave = {
                onSaveMemorization(it)
                showMemDialog = false
            }
        )
    }

    if (showRevDialog) {
        RevisionDialog(
            studentId = student.id,
            initial = editingRev,
            onDismiss = { showRevDialog = false },
            onSave = {
                onSaveRevision(it)
                showRevDialog = false
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MemorizationDialog(
    studentId: Long,
    initial: MemorizationEntity?,
    onDismiss: () -> Unit,
    onSave: (MemorizationEntity) -> Unit
) {
    var selectedSurah by remember {
        mutableStateOf(QuranSurahs.findByNumber(initial?.surahNumber ?: 78) ?: QuranSurahs.all.first())
    }
    var showSurahPicker by remember { mutableStateOf(false) }
    var fromAyah by remember { mutableStateOf(initial?.fromAyah?.toString() ?: "1") }
    var toAyah by remember { mutableStateOf(initial?.toAyah?.toString() ?: "10") }
    var amount by remember { mutableStateOf(initial?.amountDescription.orEmpty()) }
    var evaluation by remember { mutableStateOf(EvaluationLevel.fromName(initial?.evaluation ?: EvaluationLevel.EXCELLENT.name)) }
    var dateIso by remember { mutableStateOf(initial?.dateIso ?: DateUtils.todayIso()) }
    var notes by remember { mutableStateOf(initial?.teacherNotes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "تسجيل حفظ يومي" else "تعديل سجل الحفظ",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showSurahPicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("سورة ${selectedSurah.nameAr} (${selectedSurah.ayahCount} آية) • اضغطي للتغيير")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fromAyah,
                        onValueChange = { fromAyah = it.filter(Char::isDigit); error = null },
                        label = { Text("من الآية") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toAyah,
                        onValueChange = { toAyah = it.filter(Char::isDigit); error = null },
                        label = { Text("إلى الآية") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("مقدار الحفظ") },
                    placeholder = { Text("نصف صفحة / وجه كامل / ١٠ آيات") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("التقييم:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EvaluationLevel.entries.take(2).forEach { level ->
                        FilterChip(
                            selected = evaluation == level,
                            onClick = { evaluation = level },
                            label = { Text(level.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EvaluationLevel.entries.drop(2).forEach { level ->
                        FilterChip(
                            selected = evaluation == level,
                            onClick = { evaluation = level },
                            label = { Text(level.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text("تاريخ التسميع (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات المعلمة") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val f = fromAyah.toIntOrNull()
                    val t = toAyah.toIntOrNull()
                    when {
                        f == null || t == null -> error = "يرجى إدخال أرقام الآيات بشكل صحيح"
                        f < 1 || t > selectedSurah.ayahCount -> error = "آيات سورة ${selectedSurah.nameAr} بين 1 و ${selectedSurah.ayahCount}"
                        f > t -> error = "يجب أن تكون آية البداية أقل من أو تساوي آية النهاية"
                        else -> onSave(
                            MemorizationEntity(
                                id = initial?.id ?: 0L,
                                studentId = studentId,
                                surahNumber = selectedSurah.number,
                                surahName = selectedSurah.nameAr,
                                fromAyah = f,
                                toAyah = t,
                                amountDescription = amount.trim(),
                                evaluation = evaluation.name,
                                dateIso = dateIso.ifBlank { DateUtils.todayIso() },
                                teacherNotes = notes.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_mem_btn")
            ) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )

    if (showSurahPicker) {
        SurahPickerSheet(
            onSelect = {
                selectedSurah = it
                fromAyah = "1"
                toAyah = it.ayahCount.coerceAtMost(10).toString()
                showSurahPicker = false
            },
            onDismiss = { showSurahPicker = false }
        )
    }
}

@Composable
private fun RevisionDialog(
    studentId: Long,
    initial: RevisionEntity?,
    onDismiss: () -> Unit,
    onSave: (RevisionEntity) -> Unit
) {
    var surahNames by remember { mutableStateOf(initial?.surahNames.orEmpty()) }
    var showSurahPicker by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf(initial?.amountDescription.orEmpty()) }
    var mastery by remember { mutableStateOf(EvaluationLevel.fromName(initial?.masteryLevel ?: EvaluationLevel.VERY_GOOD.name)) }
    var needsReRevision by remember { mutableStateOf(initial?.needsReRevision ?: false) }
    var dateIso by remember { mutableStateOf(initial?.dateIso ?: DateUtils.todayIso()) }
    var notes by remember { mutableStateOf(initial?.teacherNotes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "تسجيل مراجعة" else "تعديل سجل المراجعة",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = surahNames,
                    onValueChange = { surahNames = it; error = null },
                    label = { Text("السور التي تمت مراجعتها *") },
                    placeholder = { Text("مثال: النبأ، النازعات، عبس") },
                    isError = error != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { showSurahPicker = true }) {
                    Text("+ اختيار وإضافة سورة من القائمة")
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("مقدار المراجعة") },
                    placeholder = { Text("جزء كامل / نصف جزء / ٥ صفحات") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("مستوى الإتقان:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EvaluationLevel.entries.take(2).forEach { level ->
                        FilterChip(
                            selected = mastery == level,
                            onClick = { mastery = level },
                            label = { Text(level.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EvaluationLevel.entries.drop(2).forEach { level ->
                        FilterChip(
                            selected = mastery == level,
                            onClick = { mastery = level },
                            label = { Text(level.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { needsReRevision = !needsReRevision },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = needsReRevision,
                        onCheckedChange = { needsReRevision = it }
                    )
                    Text("تحتاج هذه السور إلى إعادة مراجعة", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text("تاريخ المراجعة (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات المعلمة") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (surahNames.isBlank()) {
                        error = "يرجى إدخال اسم السورة أو السور"
                    } else {
                        onSave(
                            RevisionEntity(
                                id = initial?.id ?: 0L,
                                studentId = studentId,
                                surahNames = surahNames.trim(),
                                amountDescription = amount.trim(),
                                masteryLevel = mastery.name,
                                needsReRevision = needsReRevision,
                                dateIso = dateIso.ifBlank { DateUtils.todayIso() },
                                teacherNotes = notes.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_rev_btn")
            ) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )

    if (showSurahPicker) {
        SurahPickerSheet(
            title = "أضيفي سورة للمراجعة",
            onSelect = { surah ->
                surahNames = if (surahNames.isBlank()) surah.nameAr else "$surahNames، ${surah.nameAr}"
                error = null
                showSurahPicker = false
            },
            onDismiss = { showSurahPicker = false }
        )
    }
}
