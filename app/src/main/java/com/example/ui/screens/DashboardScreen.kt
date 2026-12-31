package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EvaluationBadge
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberLate
import com.example.ui.theme.AmberLateBg
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAbsent
import com.example.ui.theme.CrimsonAbsentBg
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.SagePresent
import com.example.ui.theme.SagePresentBg
import com.example.ui.viewmodel.AppUiState
import com.example.util.DateUtils

@Composable
fun DashboardScreen(
    uiState: AppUiState,
    onNavigateCircles: () -> Unit,
    onNavigateStudents: () -> Unit,
    onNavigateAttendance: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateDedication: () -> Unit,
    onOpenStudent: (Long) -> Unit
) {
    val todayMems = uiState.memorizations.filter { it.dateIso == uiState.stats.todayDateIso }
    val studentsById = uiState.students.associateBy { it.id }
    val teacherGreeting = uiState.security.teacherDisplayName.ifBlank { "معلمتي الفاضلة" }
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_dashboard_banner) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "محبة القرآن",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = DateUtils.formatArabicDate(uiState.stats.todayDateIso) + " • محلي دون إنترنت",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateDedication,
                        modifier = Modifier.testTag("dashboard_dedication_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "صفحة الإهداء",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onNavigateSettings,
                        modifier = Modifier.testTag("dashboard_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "الإعدادات والخصوصية",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Hero Banner Card with generated artwork
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, GoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_dashboard_banner,
                        contentDescription = "زخرفة محبة القرآن",
                        placeholder = previewBanner,
                        error = previewBanner,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gentle gradient scrim on right (RTL start) for crisp Arabic readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color.Transparent,
                                    0.42f to MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                    1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.68f)
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "السلام عليكم ورحمة الله",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "أهلاً بكِ يا $teacherGreeting",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "بارك الله في وقتكِ وجهودكِ في تعليم كتاب الله الكريم.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // KPI Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStatCard(
                        title = "عدد الحلقات",
                        value = uiState.stats.circleCount.toString(),
                        icon = Icons.Filled.Groups,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateCircles,
                        modifier = Modifier.weight(1f).testTag("stat_circles")
                    )
                    DashboardStatCard(
                        title = "إجمالي الطالبات",
                        value = uiState.stats.studentCount.toString(),
                        icon = Icons.Filled.Person,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onNavigateStudents,
                        modifier = Modifier.weight(1f).testTag("stat_students")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStatCard(
                        title = "الحاضرات اليوم",
                        value = uiState.stats.presentToday.toString(),
                        icon = Icons.Filled.CheckCircle,
                        iconBg = SagePresentBg,
                        iconTint = SagePresent,
                        onClick = onNavigateAttendance,
                        modifier = Modifier.weight(1f).testTag("stat_present")
                    )
                    DashboardStatCard(
                        title = "الغائبات اليوم",
                        value = uiState.stats.absentToday.toString(),
                        icon = Icons.Filled.PersonOff,
                        iconBg = CrimsonAbsentBg,
                        iconTint = CrimsonAbsent,
                        onClick = onNavigateAttendance,
                        modifier = Modifier.weight(1f).testTag("stat_absent")
                    )
                }
            }
        }

        // Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "الوصول السريع")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "الحلقات",
                        icon = Icons.Filled.Groups,
                        onClick = onNavigateCircles,
                        modifier = Modifier.weight(1f).testTag("quick_circles")
                    )
                    QuickActionTile(
                        label = "الطالبات",
                        icon = Icons.Filled.AddCircleOutline,
                        onClick = onNavigateStudents,
                        modifier = Modifier.weight(1f).testTag("quick_students")
                    )
                    QuickActionTile(
                        label = "الحضور",
                        icon = Icons.Filled.EventAvailable,
                        onClick = onNavigateAttendance,
                        modifier = Modifier.weight(1f).testTag("quick_attendance")
                    )
                    QuickActionTile(
                        label = "التقارير",
                        icon = Icons.Filled.BarChart,
                        onClick = onNavigateReports,
                        modifier = Modifier.weight(1f).testTag("quick_reports")
                    )
                }
            }
        }

        // Revision alert pill if any
        if (uiState.stats.revisionsNeedingReview > 0) {
            item {
                Surface(
                    onClick = onNavigateReports,
                    shape = RoundedCornerShape(16.dp),
                    color = AmberLateBg,
                    border = BorderStroke(1.dp, AmberLate.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = AmberLate
                        )
                        Text(
                            text = "لديكِ ${uiState.stats.revisionsNeedingReview} سجل مراجعة يحتاج إلى إعادة مراجعة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberLate,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Daily Memorization Summary
        item {
            SectionHeader(
                title = "ملخص الحفظ اليومي (${todayMems.size})",
                actionLabel = "التقارير",
                onActionClick = onNavigateReports
            )
        }

        if (todayMems.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.MenuBook,
                    title = "لا يوجد تسميع مسجّل اليوم بعد",
                    subtitle = "ابدئي بإضافة حلقة وطالباتكِ لتوثيق الحفظ والمراجعة اليومية بكل يسر.",
                    buttonLabel = if (uiState.circles.isEmpty()) "إدارة الحلقات" else "عرض الطالبات",
                    onButtonClick = {
                        if (uiState.circles.isEmpty()) onNavigateCircles() else onNavigateStudents()
                    },
                    buttonTestTag = "dashboard_empty_cta"
                )
            }
        } else {
            items(todayMems.take(6), key = { it.id }) { record ->
                val student = studentsById[record.studentId]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStudent(record.studentId) },
                    shape = RoundedCornerShape(18.dp),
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = student?.fullName ?: "طالبة",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "سورة ${record.surahName} • من الآية ${record.fromAyah} إلى ${record.toAyah}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (record.amountDescription.isNotBlank()) {
                                Text(
                                    text = "المقدار: ${record.amountDescription}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                        EvaluationBadge(record.evaluation)
                    }
                }
            }
        }

        // Dedication Entry Banner
        item {
            Spacer(Modifier.height(4.dp))
            OrnamentalDivider()
            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = onNavigateDedication,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, GoldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_dedication_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "إهداء خاص",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "رسالة محبة وتقدير لمعلمة كتاب الله الكريم",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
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
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(23.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
