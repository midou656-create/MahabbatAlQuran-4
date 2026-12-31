package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val CIRCLES = "circles"
    const val STUDENTS = "students"
    const val STUDENT_DETAIL = "student_detail/{studentId}"
    const val ATTENDANCE = "attendance"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val DEDICATION = "dedication"

    fun studentDetail(studentId: Long) = "student_detail/$studentId"
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = AppRoutes.DASHBOARD,
        label = "الرئيسية",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_dashboard"
    ),
    BottomNavItem(
        route = AppRoutes.CIRCLES,
        label = "الحلقات",
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_circles"
    ),
    BottomNavItem(
        route = AppRoutes.STUDENTS,
        label = "الطالبات",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_students"
    ),
    BottomNavItem(
        route = AppRoutes.ATTENDANCE,
        label = "الحضور",
        selectedIcon = Icons.Filled.EventAvailable,
        unselectedIcon = Icons.Outlined.EventAvailable,
        testTag = "nav_attendance"
    ),
    BottomNavItem(
        route = AppRoutes.REPORTS,
        label = "التقارير",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_reports"
    )
)
