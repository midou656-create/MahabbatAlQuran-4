package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CircleEntity
import com.example.data.local.StudentEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StudentAvatar
import com.example.ui.viewmodel.AppUiState
import com.example.util.DateUtils

@Composable
fun StudentsScreen(
    uiState: AppUiState,
    onSaveStudent: (
        id: Long,
        fullName: String,
        circleId: Long?,
        enrollmentDate: String,
        phone: String,
        notes: String,
        pickedPhotoUri: Uri?,
        existingPhotoPath: String?
    ) -> Unit,
    onOpenStudent: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCircleFilter by remember { mutableStateOf<Long?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val circlesById = uiState.circles.associateBy { it.id }
    val filteredStudents = remember(uiState.students, searchQuery, selectedCircleFilter) {
        uiState.students.filter { student ->
            val matchesCircle = selectedCircleFilter == null || student.circleId == selectedCircleFilter
            val matchesQuery = searchQuery.isBlank() || student.fullName.contains(searchQuery.trim(), ignoreCase = true)
            matchesCircle && matchesQuery
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "إضافة طالبة جديدة")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "إدارة الطالبات",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "إجمالي الطالبات: ${uiState.students.size} طالبة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحثي عن طالبة بالاسم...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("student_search_input")
                )
            }

            // Circle filter chips
            if (uiState.circles.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCircleFilter == null,
                            onClick = { selectedCircleFilter = null },
                            label = { Text("الكل (${uiState.students.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        uiState.circles.forEach { circle ->
                            val count = uiState.students.count { it.circleId == circle.id }
                            FilterChip(
                                selected = selectedCircleFilter == circle.id,
                                onClick = { selectedCircleFilter = circle.id },
                                label = { Text("${circle.name} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }

            if (filteredStudents.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.PersonAdd,
                        title = if (uiState.students.isEmpty()) "لا توجد طالبات مسجلات بعد" else "لا توجد نتائج مطابقة",
                        subtitle = if (uiState.students.isEmpty()) {
                            "أضيفي بيانات الطالبات لمتابعة الحفظ والمراجعة وسجل الحضور لكل طالبة."
                        } else {
                            "جربي البحث باسم آخر أو اختاري حلقة أخرى."
                        },
                        buttonLabel = if (uiState.students.isEmpty()) "إضافة طالبة جديدة" else null,
                        onButtonClick = if (uiState.students.isEmpty()) { { showAddDialog = true } } else null,
                        buttonTestTag = "empty_add_student_btn"
                    )
                }
            } else {
                items(filteredStudents, key = { it.id }) { student ->
                    val circleName = student.circleId?.let { circlesById[it]?.name } ?: "بدون حلقة"
                    val memCount = uiState.memorizations.count { it.studentId == student.id }
                    val revCount = uiState.revisions.count { it.studentId == student.id }

                    Card(
                        onClick = { onOpenStudent(student.id) },
                        modifier = Modifier.fillMaxWidth().testTag("student_card_${student.id}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StudentAvatar(
                                photoPath = student.photoPath,
                                contentDescription = student.fullName,
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = student.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$circleName • سجّلت: ${student.enrollmentDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "حفظ: $memCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "مراجعة: $revCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronLeft,
                                contentDescription = "فتح ملف الطالبة",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        StudentFormDialog(
            initial = null,
            circles = uiState.circles,
            onDismiss = { showAddDialog = false },
            onSave = { name, circleId, date, phone, notes, photoUri ->
                onSaveStudent(0L, name, circleId, date, phone, notes, photoUri, null)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormDialog(
    initial: StudentEntity?,
    circles: List<CircleEntity>,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        circleId: Long?,
        enrollmentDate: String,
        phone: String,
        notes: String,
        pickedPhotoUri: Uri?
    ) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var selectedCircleId by remember { mutableStateOf(initial?.circleId ?: circles.firstOrNull()?.id) }
    var enrollmentDate by remember { mutableStateOf(initial?.enrollmentDate ?: DateUtils.todayIso()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var circleExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri
    }

    val selectedCircleName = circles.firstOrNull { it.id == selectedCircleId }?.name ?: "بدون حلقة"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "إضافة طالبة جديدة" else "تعديل بيانات الطالبة",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar picker (zero-permission Photo Picker)
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clickable {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (pickedPhotoUri != null) {
                        AsyncImage(
                            model = pickedPhotoUri,
                            contentDescription = "صورة الطالبة المختارة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(84.dp).clip(CircleShape)
                        )
                    } else {
                        StudentAvatar(
                            photoPath = initial?.photoPath,
                            contentDescription = "اختيار صورة شخصية",
                            size = 84.dp
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "تغيير الصورة",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "اضغطي لاختيار صورة (تُحفظ محلياً فقط)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        error = null
                    },
                    label = { Text("الاسم الكامل *") },
                    singleLine = true,
                    isError = error != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("student_name_input")
                )

                ExposedDropdownMenuBox(
                    expanded = circleExpanded,
                    onExpandedChange = { circleExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCircleName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("الحلقة القرآنية") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = circleExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = circleExpanded,
                        onDismissRequest = { circleExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("بدون حلقة") },
                            onClick = {
                                selectedCircleId = null
                                circleExpanded = false
                            }
                        )
                        circles.forEach { circle ->
                            DropdownMenuItem(
                                text = { Text(circle.name) },
                                onClick = {
                                    selectedCircleId = circle.id
                                    circleExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = enrollmentDate,
                    onValueChange = { enrollmentDate = it },
                    label = { Text("تاريخ التسجيل (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف (اختياري)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات خاصة (اختياري)") },
                    minLines = 2,
                    maxLines = 4,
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
                    if (fullName.isBlank()) {
                        error = "يرجى إدخال اسم الطالبة"
                    } else {
                        onSave(fullName, selectedCircleId, enrollmentDate.ifBlank { DateUtils.todayIso() }, phone, notes, pickedPhotoUri)
                    }
                },
                modifier = Modifier.testTag("save_student_btn")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
