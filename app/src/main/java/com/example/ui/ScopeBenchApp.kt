package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Videocam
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ScopeBenchAppContainer
import com.example.ui.screens.AnnotationStudioScreen
import com.example.ui.screens.BenchHomeScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LogDetailScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.ViewerScreen
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DiagnosticCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PrecisionAmber
import com.example.viewmodel.BenchViewModel
import com.example.viewmodel.GuideViewModel
import com.example.viewmodel.LogsViewModel
import com.example.viewmodel.ViewerViewModel
import kotlinx.coroutines.launch

object ScopeRoutes {
    const val BENCH = "bench"
    const val VIEWER = "viewer"
    const val GUIDE = "guide"
    const val LOGS = "logs"
    const val LOG_DETAIL = "log_detail/{logId}"
    const val ANNOTATE = "annotate/{photoId}"

    fun logDetail(logId: Long) = "log_detail/$logId"
    fun annotate(photoId: Long) = "annotate/$photoId"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(ScopeRoutes.BENCH, "Bench", Icons.Filled.Home, Icons.Outlined.Home, "nav_bench"),
    TopDestination(ScopeRoutes.VIEWER, "Viewer", Icons.Filled.Videocam, Icons.Outlined.Videocam, "nav_viewer"),
    TopDestination(ScopeRoutes.GUIDE, "Guide", Icons.Filled.Build, Icons.Outlined.Build, "nav_guide"),
    TopDestination(ScopeRoutes.LOGS, "Logs", Icons.Filled.Description, Icons.Outlined.Description, "nav_logs")
)

@Composable
fun ScopeBenchApp(
    container: ScopeBenchAppContainer
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val benchViewModel: BenchViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                BenchViewModel(
                    container.usbHostMonitor,
                    container.benchPreferences,
                    container.repairLogRepository,
                    container.checklistRepository
                )
            }
        }
    )
    val guideViewModel: GuideViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                GuideViewModel(
                    container.checklistRepository,
                    container.benchPreferences
                )
            }
        }
    )
    val viewerViewModel: ViewerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                ViewerViewModel(
                    container.usbHostMonitor,
                    container.benchPreferences,
                    container.repairLogRepository,
                    container.photoStorageManager
                )
            }
        }
    )
    val logsViewModel: LogsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                LogsViewModel(
                    container.repairLogRepository,
                    container.photoStorageManager,
                    container.benchPreferences
                )
            }
        }
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in topDestinations.map { it.route }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(ScopeRoutes.BENCH) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BenchObsidian)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BenchObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelChrome && !useRail) {
                    NavigationBar(
                        containerColor = CarbonSlate,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DiagnosticCyan,
                                    selectedTextColor = DiagnosticCyan,
                                    indicatorColor = CyanContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                    .consumeWindowInsets(innerPadding)
            ) {
                if (showTopLevelChrome && useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = CarbonSlate,
                        header = {
                            Spacer(Modifier.padding(top = 8.dp))
                            Text(
                                text = "SB",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrecisionAmber
                            )
                        }
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                modifier = Modifier.testTag("${dest.testTag}_rail"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DiagnosticCyan,
                                    selectedTextColor = DiagnosticCyan,
                                    indicatorColor = CyanContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(HairlineBorder)
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = ScopeRoutes.BENCH,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    composable(ScopeRoutes.BENCH) {
                        val state by benchViewModel.uiState.collectAsStateWithLifecycle()
                        BenchHomeScreen(
                            state = state,
                            onRefreshUsb = benchViewModel::refreshUsb,
                            onRequestUsbPermission = benchViewModel::requestUsbPermission,
                            onSelectDefaultScope = benchViewModel::setDefaultScope,
                            onNavigateToViewer = { navigateTop(ScopeRoutes.VIEWER) },
                            onNavigateToGuide = { tab ->
                                guideViewModel.selectTab(tab)
                                navigateTop(ScopeRoutes.GUIDE)
                            },
                            onNavigateToLogs = { navigateTop(ScopeRoutes.LOGS) },
                            onOpenLogDetail = { logId ->
                                navController.navigate(ScopeRoutes.logDetail(logId))
                            }
                        )
                    }

                    composable(ScopeRoutes.VIEWER) {
                        val state by viewerViewModel.uiState.collectAsStateWithLifecycle()
                        ViewerScreen(
                            state = state,
                            onRefreshHardware = viewerViewModel::refreshHardware,
                            onRequestUsbPermission = viewerViewModel::requestUsbPermission,
                            onRequestPrimaryUvcPermission = viewerViewModel::requestPrimaryUvcPermission,
                            onSelectSourceMode = viewerViewModel::selectSourceMode,
                            onSelectUvcPreset = viewerViewModel::selectUvcPreset,
                            onRetryUvcStream = viewerViewModel::retryUvcStream,
                            onUvcStreamStateChanged = viewerViewModel::updateUvcStreamState,
                            onSetFrozenFrame = viewerViewModel::setFrozenFrame,
                            onSetZoom = viewerViewModel::setZoom,
                            onRotate90 = viewerViewModel::rotate90,
                            onToggleFlipH = viewerViewModel::toggleFlipHorizontal,
                            onToggleFlipV = viewerViewModel::toggleFlipVertical,
                            onToggleCrosshair = viewerViewModel::toggleCrosshair,
                            onSetCrosshairColor = viewerViewModel::setCrosshairColor,
                            onSetCrosshairThickness = viewerViewModel::setCrosshairThickness,
                            onToggleGrid = viewerViewModel::toggleGrid,
                            onSetResolutionPreset = viewerViewModel::setResolutionPreset,
                            onSetShowUsbSheet = viewerViewModel::setShowUsbSheet,
                            onSetShowHudPanel = viewerViewModel::setShowHudPanel,
                            onCaptureBitmap = viewerViewModel::saveCapturedBitmap,
                            onImportPhotoUri = viewerViewModel::importPhotoFromPicker,
                            onOpenAnnotate = { photoId ->
                                navController.navigate(ScopeRoutes.annotate(photoId))
                            },
                            onClearBanner = viewerViewModel::clearBanner
                        )
                    }

                    composable(ScopeRoutes.GUIDE) {
                        val state by guideViewModel.uiState.collectAsStateWithLifecycle()
                        GuideScreen(
                            state = state,
                            onSelectTab = guideViewModel::selectTab,
                            onSelectDevice = guideViewModel::selectDevice,
                            onSelectScope = guideViewModel::selectScope,
                            onSelectGoal = guideViewModel::selectGoal,
                            onSaveDefaultSetup = {
                                guideViewModel.saveSetupAsDefault()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Saved as your default bench setup")
                                }
                            },
                            onToggleStep = guideViewModel::toggleStep,
                            onResetGroup = guideViewModel::resetChecklistGroup,
                            onSelectLens = guideViewModel::selectLens,
                            onUpdateDistance = guideViewModel::updateWorkingDistance,
                            onSelectLatency = guideViewModel::selectLatencyProfile,
                            onToggleTvGameMode = guideViewModel::toggleTvGameMode,
                            onOpenViewer = { navigateTop(ScopeRoutes.VIEWER) }
                        )
                    }

                    composable(ScopeRoutes.LOGS) {
                        val state by logsViewModel.uiState.collectAsStateWithLifecycle()
                        LogsScreen(
                            state = state,
                            onSearchChange = logsViewModel::setSearchQuery,
                            onToggleStatusFilter = logsViewModel::setStatusFilter,
                            onToggleDefectFilter = logsViewModel::setDefectFilter,
                            onCreateLog = { ticket, customer, phone, scope, conn, lens, defects, notes ->
                                logsViewModel.createLog(
                                    ticketCode = ticket,
                                    customerName = customer,
                                    phoneModel = phone,
                                    microscopeModel = scope,
                                    connectionMode = conn,
                                    lensUsed = lens,
                                    defectTags = defects,
                                    notes = notes
                                ) { createdId ->
                                    navController.navigate(ScopeRoutes.logDetail(createdId))
                                }
                            },
                            onOpenLog = { logId ->
                                navController.navigate(ScopeRoutes.logDetail(logId))
                            }
                        )
                    }

                    composable(
                        route = ScopeRoutes.LOG_DETAIL,
                        arguments = listOf(navArgument("logId") { type = NavType.LongType })
                    ) { entry ->
                        val logId = entry.arguments?.getLong("logId") ?: 0L
                        val log by logsViewModel.observeLog(logId).collectAsStateWithLifecycle(initialValue = null)
                        val photos by logsViewModel.observePhotosForLog(logId).collectAsStateWithLifecycle(initialValue = emptyList())

                        LogDetailScreen(
                            log = log,
                            photos = photos,
                            storageManager = container.photoStorageManager,
                            onBack = { navController.popBackStack() },
                            onUpdateLog = { updated ->
                                logsViewModel.updateLog(updated)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Repair log updated")
                                }
                            },
                            onDeleteLog = {
                                logsViewModel.deleteLog(logId) {
                                    navController.popBackStack()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Repair log deleted")
                                    }
                                }
                            },
                            onImportPhoto = { uri ->
                                logsViewModel.importPhotoIntoLog(logId, uri) { ok ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (ok) "Photo imported" else "Could not import photo"
                                        )
                                    }
                                }
                            },
                            onOpenViewerForLog = { id ->
                                viewerViewModel.selectActiveLog(id)
                                navigateTop(ScopeRoutes.VIEWER)
                            },
                            onOpenPhotoAnnotator = { photoId ->
                                navController.navigate(ScopeRoutes.annotate(photoId))
                            },
                            onDeletePhoto = logsViewModel::deletePhoto
                        )
                    }

                    composable(
                        route = ScopeRoutes.ANNOTATE,
                        arguments = listOf(navArgument("photoId") { type = NavType.LongType })
                    ) { entry ->
                        val photoId = entry.arguments?.getLong("photoId") ?: 0L
                        val photo by logsViewModel.observePhoto(photoId).collectAsStateWithLifecycle(initialValue = null)

                        AnnotationStudioScreen(
                            photo = photo,
                            onBack = { navController.popBackStack() },
                            onSave = { annotations, caption ->
                                val currentPhoto = photo ?: return@AnnotationStudioScreen
                                logsViewModel.saveAnnotations(currentPhoto, annotations, caption) {
                                    navController.popBackStack()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Annotated board photo saved")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
