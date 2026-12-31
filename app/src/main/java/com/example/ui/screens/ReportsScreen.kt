package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.backup.PdfReportData
import com.example.data.backup.PdfReportSection
import com.example.data.local.AttendanceStatus
import com.example.data.local.EvaluationLevel
import com.example.ui.components.AttendancePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EvaluationBadge
import com.example.ui.theme.AmberLate
import com.example.ui.theme.AmberLateBg
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorder
import com.example.ui.viewmodel.AppUiState
import com.example.util.DateUtils

private enum class ReportPeriod(val labelAr: String) {
    DAILY("يومي"),
    WEEKLY("أسبوعي"),
    MONTHLY("شهري")
}

private enum class ReportType(val labelAr: String) {
    MEMORIZATION("الحفظ"),
    REVISION("المراجعة"),
    ATTENDANCE("الحضور والغياب")
}

@Composable
fun ReportsScreen(
    uiState: AppUiState,
    onExportPdf: (Context, PdfReportData) -> Unit,
    onOpenStudent: (Long) -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(ReportType.MEMORIZATION) }
    var selectedPeriod by remember { mutableStateOf(ReportPeriod.MONTHLY) }
    var searchQuery by remember { mutableStateOf("") }

    val today = DateUtils.todayIso()
    val weekStart = DateUtils.weekStartIso(today)
    val monthPrefix = DateUtils.currentMonthIso()
    val studentsById = uiState.students.associateBy { it.id }

    fun matchesPeriod(dateIso: String): Boolean = when (selectedPeriod) {
        ReportPeriod.DAILY -> dateIso == today
        ReportPeriod.WEEKLY -> dateIso >= weekStart && dateIso <= today
        ReportPeriod.MONTHLY -> dateIso.startsWith(monthPrefix)
    }

    fun matchesQuery(studentId: Long): Boolean {
        if (searchQuery.isBlank()) return true
        val name = studentsById[studentId]?.fullName.orEmpty()
        return name.contains(searchQuery.trim(), ignoreCase = true)
    }

    val memList = remember(uiState.memorizations, selectedPeriod, searchQuery, uiState.students) {
        uiState.memorizations.filter { matchesPeriod(it.dateIso) && matchesQuery(it.studentId) }
    }
    val revList = remember(uiState.revisions, selectedPeriod, searchQuery, uiState.students) {
        uiState.revisions.filter { matchesPeriod(it.dateIso) && matchesQuery(it.studentId) }
    }
    val attList = remember(uiState.attendances, selectedPeriod, searchQuery, uiState.students) {
        uiState.attendances.filter { matchesPeriod(it.dateIso) && matchesQuery(it.studentId) }
    }

    val needsReviewCount = revList.count { it.needsReRevision }
    val presentCount = attList.count { it.status == AttendanceStatus.PRESENT.name }
    val absentCount = attList.count { it.status == AttendanceStatus.ABSENT.name }
    val lateCount = attList.count { it.status == AttendanceStatus.LATE.name }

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
                    text = "التقارير والإحصائيات",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "تقارير يومية وأسبوعية وشهرية قابلة للتصدير بصيغة PDF",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Report Type Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Period Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text("تقرير ${period.labelAr}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Student Name Filter
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("تصفية حسب اسم الطالبة...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("reports_search_input")
            )
        }

        // Export PDF Button
        item {
            Button(
                onClick = {
                    val reportData = when (selectedType) {
                        ReportType.MEMORIZATION -> PdfReportData(
                            fileName = "hifz_${selectedPeriod.name.lowercase()}_$today",
                            title = "تقرير الحفظ ${selectedPeriod.labelAr}",
                            subtitle = "تاريخ الإصدار: ${DateUtils.formatArabicDate(today)} • إجمالي السجلات: ${memList.size}",
                            summaryItems = listOf(
                                "إجمالي السجلات" to memList.size.toString(),
                                "ممتاز" to memList.count { it.evaluation == EvaluationLevel.EXCELLENT.name }.toString(),
                                "جيد جداً" to memList.count { it.evaluation == EvaluationLevel.VERY_GOOD.name }.toString(),
                                "يحتاج مراجعة" to memList.count { it.evaluation == EvaluationLevel.NEEDS_REVIEW.name }.toString()
                            ),
                            sections = listOf(
                                PdfReportSection(
                                    heading = "تفاصيل الحفظ",
                                    rows = memList.map { m ->
                                        val sName = studentsById[m.studentId]?.fullName ?: "طالبة"
                                        "$sName | سورة ${m.surahName} (${m.fromAyah}-${m.toAyah}) | ${DateUtils.formatArabicDate(m.dateIso)} | ${EvaluationLevel.fromName(m.evaluation).labelAr}"
                                    }
                                )
                            )
                        )
                        ReportType.REVISION -> PdfReportData(
                            fileName = "revision_${selectedPeriod.name.lowercase()}_$today",
                            title = "تقرير المراجعة ${selectedPeriod.labelAr}",
                            subtitle = "تاريخ الإصدار: ${DateUtils.formatArabicDate(today)} • إجمالي السجلات: ${revList.size}",
                            summaryItems = listOf(
                                "إجمالي السجلات" to revList.size.toString(),
                                "ممتاز" to revList.count { it.masteryLevel == EvaluationLevel.EXCELLENT.name }.toString(),
                                "تحتاج إعادة" to needsReviewCount.toString()
                            ),
                            sections = listOf(
                                PdfReportSection(
                                    heading = "تفاصيل المراجعة",
                                    rows = revList.map { r ->
                                        val sName = studentsById[r.studentId]?.fullName ?: "طالبة"
                                        "$sName | ${r.surahNames} | ${DateUtils.formatArabicDate(r.dateIso)} | ${EvaluationLevel.fromName(r.masteryLevel).labelAr}" +
                                            if (r.needsReRevision) " [تحتاج إعادة]" else ""
                                    }
                                )
                            )
                        )
                        ReportType.ATTENDANCE -> PdfReportData(
                            fileName = "attendance_${selectedPeriod.name.lowercase()}_$today",
                            title = "تقرير الحضور والغياب ${selectedPeriod.labelAr}",
                            subtitle = "تاريخ الإصدار: ${DateUtils.formatArabicDate(today)} • إجمالي السجلات: ${attList.size}",
                            summaryItems = listOf(
                                "حاضرات" to presentCount.toString(),
                                "غائبات" to absentCount.toString(),
                                "متأخرات" to lateCount.toString()
                            ),
                            sections = listOf(
                                PdfReportSection(
                                    heading = "تفاصيل الحضور والغياب",
                                    rows = attList.map { a ->
                                        val sName = studentsById[a.studentId]?.fullName ?: "طالبة"
                                        "$sName | ${DateUtils.formatArabicDate(a.dateIso)} | ${AttendanceStatus.fromName(a.status).labelAr}" +
                                            if (a.note.isNotBlank()) " — ${a.note}" else ""
                                    }
                                )
                            )
                        )
                    }
                    onExportPdf(context, reportData)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("export_pdf_btn")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("تصدير التقرير إلى PDF ومشاركته")
            }
        }

        // KPI Summary Strip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    when (selectedType) {
                        ReportType.MEMORIZATION -> {
                            ReportKpi("السجلات", memList.size.toString())
                            ReportKpi("ممتاز", memList.count { it.evaluation == EvaluationLevel.EXCELLENT.name }.toString())
                            ReportKpi("يحتاج مراجعة", memList.count { it.evaluation == EvaluationLevel.NEEDS_REVIEW.name }.toString())
                        }
                        ReportType.REVISION -> {
                            ReportKpi("السجلات", revList.size.toString())
                            ReportKpi("ممتاز", revList.count { it.masteryLevel == EvaluationLevel.EXCELLENT.name }.toString())
                            ReportKpi("تحتاج إعادة", needsReviewCount.toString())
                        }
                        ReportType.ATTENDANCE -> {
                            ReportKpi("حاضرة", presentCount.toString())
                            ReportKpi("غائبة", absentCount.toString())
                            ReportKpi("متأخرة", lateCount.toString())
                        }
                    }
                }
            }
        }

        // Rows
        when (selectedType) {
            ReportType.MEMORIZATION -> {
                if (memList.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.BarChart,
                            title = "لا توجد سجلات حفظ في هذه الفترة",
                            subtitle = "جربي تغيير الفترة الزمنية أو إضافة تسميع جديد من ملف الطالبة."
                        )
                    }
                } else {
                    items(memList, key = { "rm_${it.id}" }) { m ->
                        val name = studentsById[m.studentId]?.fullName ?: "طالبة"
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenStudent(m.studentId) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "سورة ${m.surahName} (${m.fromAyah} - ${m.toAyah}) • ${DateUtils.formatArabicShort(m.dateIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (m.amountDescription.isNotBlank()) {
                                        Text(m.amountDescription, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                    }
                                }
                                EvaluationBadge(m.evaluation)
                            }
                        }
                    }
                }
            }
            ReportType.REVISION -> {
                if (revList.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.BarChart,
                            title = "لا توجد سجلات مراجعة في هذه الفترة",
                            subtitle = "جربي تغيير الفترة أو تسجيل مراجعة من ملف الطالبة."
                        )
                    }
                } else {
                    items(revList, key = { "rr_${it.id}" }) { r ->
                        val name = studentsById[r.studentId]?.fullName ?: "طالبة"
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenStudent(r.studentId) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (r.needsReRevision) AmberLate.copy(0.4f) else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${r.surahNames} • ${DateUtils.formatArabicShort(r.dateIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (r.needsReRevision) {
                                        Surface(shape = RoundedCornerShape(50.dp), color = AmberLateBg) {
                                            Text(
                                                "تحتاج إعادة مراجعة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberLate,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                EvaluationBadge(r.masteryLevel)
                            }
                        }
                    }
                }
            }
            ReportType.ATTENDANCE -> {
                if (attList.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.BarChart,
                            title = "لا توجد سجلات حضور في هذه الفترة",
                            subtitle = "سجّلي الحضور اليومي لعرض التقارير المفصلة هنا."
                        )
                    }
                } else {
                    items(attList, key = { "ra_${it.id}" }) { a ->
                        val name = studentsById[a.studentId]?.fullName ?: "طالبة"
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenStudent(a.studentId) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        DateUtils.formatArabicDate(a.dateIso) + if (a.note.isNotBlank()) " • ${a.note}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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

@Composable
private fun ReportKpi(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
