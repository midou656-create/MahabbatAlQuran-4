package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.bottomNavItems
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.CirclesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DedicationScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.MahabbatAlQuranTheme
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels {
        val app = application as MahabbatAlQuranApp
        AppViewModel.factory(
            repository = app.container.repository,
            preferences = app.container.preferences,
            backupManager = app.container.backupManager
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MahabbatAlQuranTheme {
                MahabbatAlQuranRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MahabbatAlQuranRoot(viewModel: AppViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }

    Crossfade(targetState = Triple(showSplash, uiState.isLoaded, uiState.isUnlocked), label = "app_stage") { (splash, loaded, unlocked) ->
        when {
            splash -> SplashScreen(onFinished = { showSplash = false })
            loaded && !unlocked -> PinLockScreen(
                onVerifyPin = { pin, onResult -> viewModel.verifyPin(pin, onResult) }
            )
            else -> MainAppScaffold(
                viewModel = viewModel,
                uiState = uiState,
                statusMessage = statusMessage
            )
        }
    }
}

@Composable
private fun MainAppScaffold(
    viewModel: AppViewModel,
    uiState: com.example.ui.viewmodel.AppUiState,
    statusMessage: String?
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage)
            viewModel.clearStatusMessage()
        }
    }

    val topLevelRoutes = remember { bottomNavItems.map { it.route }.toSet() }
    val showNavigationChrome = currentRoute in topLevelRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showNavigationChrome && !isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 2.dp
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationChrome && isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.DASHBOARD
                    ) {
                        composable(AppRoutes.DASHBOARD) {
                            DashboardScreen(
                                uiState = uiState,
                                onNavigateCircles = { navigateTopLevel(AppRoutes.CIRCLES) },
                                onNavigateStudents = { navigateTopLevel(AppRoutes.STUDENTS) },
                                onNavigateAttendance = { navigateTopLevel(AppRoutes.ATTENDANCE) },
                                onNavigateReports = { navigateTopLevel(AppRoutes.REPORTS) },
                                onNavigateSettings = { navController.navigate(AppRoutes.SETTINGS) },
                                onNavigateDedication = { navController.navigate(AppRoutes.DEDICATION) },
                                onOpenStudent = { id -> navController.navigate(AppRoutes.studentDetail(id)) }
                            )
                        }
                        composable(AppRoutes.CIRCLES) {
                            CirclesScreen(
                                uiState = uiState,
                                onSaveCircle = viewModel::saveCircle,
                                onDeleteCircle = viewModel::deleteCircle,
                                onOpenStudent = { id -> navController.navigate(AppRoutes.studentDetail(id)) }
                            )
                        }
                        composable(AppRoutes.STUDENTS) {
                            StudentsScreen(
                                uiState = uiState,
                                onSaveStudent = { id, name, circleId, date, phone, notes, uri, existing ->
                                    viewModel.saveStudent(id, name, circleId, date, phone, notes, uri, existing)
                                },
                                onOpenStudent = { id -> navController.navigate(AppRoutes.studentDetail(id)) }
                            )
                        }
                        composable(
                            route = AppRoutes.STUDENT_DETAIL,
                            arguments = listOf(navArgument("studentId") { type = NavType.LongType })
                        ) { entry ->
                            val studentId = entry.arguments?.getLong("studentId") ?: 0L
                            StudentDetailScreen(
                                studentId = studentId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onUpdateStudent = { id, name, circleId, date, phone, notes, uri, existing ->
                                    viewModel.saveStudent(id, name, circleId, date, phone, notes, uri, existing)
                                },
                                onDeleteStudent = viewModel::deleteStudent,
                                onSaveMemorization = viewModel::saveMemorization,
                                onDeleteMemorization = viewModel::deleteMemorization,
                                onSaveRevision = viewModel::saveRevision,
                                onToggleReRevision = viewModel::toggleNeedsReRevision,
                                onDeleteRevision = viewModel::deleteRevision,
                                onExportPdf = viewModel::exportPdf
                            )
                        }
                        composable(AppRoutes.ATTENDANCE) {
                            AttendanceScreen(
                                uiState = uiState,
                                onSaveAttendance = viewModel::saveAttendance,
                                onMarkAllPresent = viewModel::markAllPresentForCircle,
                                onOpenStudent = { id -> navController.navigate(AppRoutes.studentDetail(id)) }
                            )
                        }
                        composable(AppRoutes.REPORTS) {
                            ReportsScreen(
                                uiState = uiState,
                                onExportPdf = viewModel::exportPdf,
                                onOpenStudent = { id -> navController.navigate(AppRoutes.studentDetail(id)) }
                            )
                        }
                        composable(AppRoutes.SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSaveTeacherName = viewModel::saveTeacherName,
                                onSetPin = viewModel::setPin,
                                onDisablePin = viewModel::disablePin,
                                onLockNow = viewModel::lockNow,
                                onExportBackup = { uri -> viewModel.exportBackup(uri) {} },
                                onImportBackup = { uri -> viewModel.importBackup(uri) {} },
                                onOpenDedication = { navController.navigate(AppRoutes.DEDICATION) }
                            )
                        }
                        composable(AppRoutes.DEDICATION) {
                            DedicationScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
