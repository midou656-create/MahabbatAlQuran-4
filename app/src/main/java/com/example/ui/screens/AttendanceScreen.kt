package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AttendanceStatus
import com.example.data.local.StudentEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.AmberLate
import com.example.ui.theme.AmberLateBg
import com.example.ui.theme.CrimsonAbsent
import com.example.ui.theme.CrimsonAbsentBg
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.SagePresent
import com.example.ui.theme.SagePresentBg
import com.example.ui.viewmodel.AppUiState
import com.example.util.DateUtils

@Composable
fun AttendanceScreen(
    uiState: AppUiState,
    onSaveAttendance: (studentId: Long, circleId: Long?, dateIso: String, status: AttendanceStatus, note: String) -> Unit,
    onMarkAllPresent: (circleId: Long?, dateIso: String) -> Unit,
    onOpenStudent: (Long) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Daily, 1 = Monthly Report
    var selectedDateIso by remember { mutableStateOf(DateUtils.todayIso()) }
    var selectedMonthIso by remember { mutableStateOf(DateUtils.currentMonthIso()) }
    var selectedCircleId by remember { mutableStateOf<Long?>(null) }
    var noteDialogStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val filteredStudents = remember(uiState.students, selectedCircleId) {
        uiState.students.filter { selectedCircleId == null || it.circleId == selectedCircleId }
    }

    val dayRecords = remember(uiState.attendances, selectedDateIso) {
        uiState.attendances.filter { it.dateIso == selectedDateIso }.associateBy { it.studentId }
    }

    val presentDay = filteredStudents.count { dayRecords[it.id]?.status == AttendanceStatus.PRESENT.name }
    val absentDay = filteredStudents.count { dayRecords[it.id]?.status == AttendanceStatus.ABSENT.name }
    val lateDay = filteredStudents.count { dayRecords[it.id]?.status == AttendanceStatus.LATE.name }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "الحضور والغياب",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "تحضير الطالبات اليومي ومتابعة تقارير الحضور الشهرية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Mode Tabs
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
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("التحضير اليومي") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("التقرير الشهري") })
                }
            }
        }

        // Circle Filter Chips
        if (uiState.circles.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCircleId == null,
                        onClick = { selectedCircleId = null },
                        label = { Text("جميع الحلقات") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    uiState.circles.forEach { circle ->
                        FilterChip(
                            selected = selectedCircleId == circle.id,
                            onClick = { selectedCircleId = circle.id },
                            label = { Text(circle.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // Date Selector Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedDateIso = DateUtils.shiftDays(selectedDateIso, -1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "اليوم السابق")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateUtils.formatArabicDate(selectedDateIso),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedDateIso == DateUtils.todayIso()) "اليوم" else selectedDateIso,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { selectedDateIso = DateUtils.shiftDays(selectedDateIso, 1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "اليوم التالي")
                        }
                    }
                }
            }

            // Summary Row + Mark All Present
            if (filteredStudents.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AttendanceSummaryBadge("حاضرة", presentDay, SagePresentBg, SagePresent, Modifier.weight(1f))
                        AttendanceSummaryBadge("غائبة", absentDay, CrimsonAbsentBg, CrimsonAbsent, Modifier.weight(1f))
                        AttendanceSummaryBadge("متأخرة", lateDay, AmberLateBg, AmberLate, Modifier.weight(1f))
                    }
                }
                item {
                    Button(
                        onClick = { onMarkAllPresent(selectedCircleId, selectedDateIso) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("mark_all_present_btn")
                    ) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("تحضير جميع الطالبات دفعة واحدة")
                    }
                }
            }

            if (filteredStudents.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.EventAvailable,
                        title = "لا توجد طالبات للتحضير",
                        subtitle = "أضيفي طالبات في قسم الطالبات أولاً لتسجيل الحضور والغياب اليومي."
                    )
                }
            } else {
                items(filteredStudents, key = { it.id }) { student ->
                    val current = dayRecords[student.id]
                    val currentStatus = current?.status?.let { AttendanceStatus.fromName(it) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudentAvatar(
                                    photoPath = student.photoPath,
                                    contentDescription = student.fullName,
                                    size = 44.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!current?.note.isNullOrBlank()) {
                                        Text(
                                            text = "ملاحظة: ${current?.note}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { noteDialogStudent = student },
                                    modifier = Modifier.testTag("att_note_${student.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.EditNote,
                                        contentDescription = "إضافة ملاحظة",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AttendanceStatus.entries.forEach { st ->
                                    val selected = currentStatus == st
                                    val (selBg, selFg) = when (st) {
                                        AttendanceStatus.PRESENT -> SagePresentBg to SagePresent
                                        AttendanceStatus.ABSENT -> CrimsonAbsentBg to CrimsonAbsent
                                        AttendanceStatus.LATE -> AmberLateBg to AmberLate
                                    }
                                    Surface(
                                        onClick = {
                                            onSaveAttendance(
                                                student.id,
                                                student.circleId,
                                                selectedDateIso,
                                                st,
                                                current?.note.orEmpty()
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) selBg else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            if (selected) 1.5.dp else 0.5.dp,
                                            if (selected) selFg else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier.weight(1f).testTag("att_${st.name}_${student.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = selFg,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = st.labelAr,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) selFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Monthly Report View
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedMonthIso = DateUtils.shiftMonths(selectedMonthIso, -1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "الشهر السابق")
                        }
                        Text(
                            text = DateUtils.formatArabicMonth(selectedMonthIso),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { selectedMonthIso = DateUtils.shiftMonths(selectedMonthIso, 1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "الشهر التالي")
                        }
                    }
                }
            }

            if (filteredStudents.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.EventAvailable,
                        title = "لا توجد بيانات حضور لهذا الشهر",
                        subtitle = "ابدئي بتسجيل الحضور اليومي لعرض النسب والتقارير الشهرية."
                    )
                }
            } else {
                items(filteredStudents, key = { "m_${it.id}" }) { student ->
                    val monthRecords = uiState.attendances.filter {
                        it.studentId == student.id && it.dateIso.startsWith(selectedMonthIso)
                    }
                    val p = monthRecords.count { it.status == AttendanceStatus.PRESENT.name }
                    val a = monthRecords.count { it.status == AttendanceStatus.ABSENT.name }
                    val l = monthRecords.count { it.status == AttendanceStatus.LATE.name }
                    val total = p + a + l
                    val pct = if (total == 0) 0 else ((p + l) * 100 / total)

                    Card(
                        onClick = { onOpenStudent(student.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StudentAvatar(student.photoPath, student.fullName, size = 46.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = student.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "حضور: $p • غياب: $a • تأخر: $l",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = if (pct >= 80) SagePresentBg else AmberLateBg
                            ) {
                                Text(
                                    text = if (total == 0) "—" else "$pct%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (pct >= 80) SagePresent else AmberLate,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    noteDialogStudent?.let { student ->
        val existing = dayRecords[student.id]
        var noteText by remember(student.id, selectedDateIso) { mutableStateOf(existing?.note.orEmpty()) }
        var status by remember(student.id, selectedDateIso) {
            mutableStateOf(AttendanceStatus.fromName(existing?.status ?: AttendanceStatus.PRESENT.name))
        }
        AlertDialog(
            onDismissRequest = { noteDialogStudent = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("ملاحظة حضور: ${student.fullName}", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AttendanceStatus.entries.forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st.labelAr) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("الملاحظة") },
                        placeholder = { Text("سبب الغياب أو التأخر...") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveAttendance(student.id, student.circleId, selectedDateIso, status, noteText)
                    noteDialogStudent = null
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogStudent = null }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun AttendanceSummaryBadge(
    label: String,
    count: Int,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleLarge, color = fg, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}
