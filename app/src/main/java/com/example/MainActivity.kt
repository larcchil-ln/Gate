package com.example

import android.app.Application
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.GateDatabase
import com.example.data.GateRepository
import com.example.model.WorkOrder
import com.example.ui.screens.AddProgressReportDialog
import com.example.ui.screens.AdminRegistrationScreen
import com.example.ui.screens.CreateEditOrderDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.GateLoginScreen
import com.example.ui.screens.GateOnboardingScreen
import com.example.ui.screens.GateSplashScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PayrollScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.GateTheme
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.util.GateLocalSettingsManager
import com.example.util.GateThemeMode
import com.example.util.LocalAdminProfile
import com.example.util.ThemePreferenceManager
import com.example.viewmodel.GateViewModel

const val ROUTE_HOME = "home"
const val ROUTE_ORDERS = "orders"
const val ROUTE_STOCK = "stock"
const val ROUTE_PAYROLL = "payroll"
const val ROUTE_FINANCE = "finance"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_ORDER_DETAIL = "order_detail/{orderId}"

private data class GateNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    GateNavDestination(ROUTE_HOME, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    GateNavDestination(ROUTE_ORDERS, "Order", Icons.Rounded.Build, Icons.Outlined.Build),
    GateNavDestination(ROUTE_STOCK, "Stok", Icons.Rounded.Inventory2, Icons.Outlined.Inventory2),
    GateNavDestination(ROUTE_PAYROLL, "Upah", Icons.Rounded.Payments, Icons.Outlined.Payments),
    GateNavDestination(ROUTE_FINANCE, "Keuangan", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crashFile = java.io.File(filesDir, "last_crash.txt")
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                crashFile.writeText(android.util.Log.getStackTraceString(throwable))
            } catch (_: Throwable) {
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
        val themePrefs = ThemePreferenceManager(this)
        val settingsManager = GateLocalSettingsManager(this)
        setContent {
            var crashReport by remember {
                mutableStateOf(
                    try {
                        if (crashFile.exists()) crashFile.readText().take(2500) else null
                    } catch (_: Throwable) {
                        null
                    }
                )
            }
            crashReport?.let { report ->
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Laporan error terakhir") },
                    text = {
                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())
                        ) {
                            androidx.compose.foundation.text.selection.SelectionContainer {
                                Text(report, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = {
                            try { crashFile.delete() } catch (_: Throwable) {}
                            crashReport = null
                        }) { Text("Tutup") }
                    }
                )
            }
            var themeModeName by rememberSaveable { mutableStateOf(themePrefs.getThemeMode().name) }
            val themeMode = remember(themeModeName) {
                GateThemeMode.entries.firstOrNull { it.name == themeModeName } ?: GateThemeMode.LIGHT
            }
            val systemDark = isSystemInDarkTheme()
            val isOledDark = when (themeMode) {
                GateThemeMode.LIGHT -> false
                GateThemeMode.DARK -> true
                GateThemeMode.SYSTEM -> systemDark
            }

            var adminProfile by remember { mutableStateOf(settingsManager.getAdminProfile()) }
            var wallpaperRev by remember { mutableStateOf(settingsManager.getWallpaperRevision()) }
            val customWallpaperBitmap = remember(wallpaperRev) {
                settingsManager.loadHomeWallpaperBitmap()
            }
            var onboardingCompleted by rememberSaveable {
                mutableStateOf(settingsManager.isOnboardingCompleted())
            }
            var adminRegistered by rememberSaveable {
                mutableStateOf(settingsManager.isAdminRegistered())
            }
            var appLockEnabled by rememberSaveable { mutableStateOf(settingsManager.isAppLockEnabled()) }
            var biometricEnabled by rememberSaveable { mutableStateOf(settingsManager.isBiometricEnabled()) }
            var isSessionAuthenticated by rememberSaveable { mutableStateOf(false) }
            var pendingWelcomeMessage by rememberSaveable { mutableStateOf<String?>(null) }
            var showSplash by rememberSaveable { mutableStateOf(true) }

            LaunchedEffect(isOledDark) {
                val navStyle = if (isOledDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                    navigationBarStyle = navStyle
                )
            }

            GateTheme(isOledDark = isOledDark) {
                Crossfade(
                    targetState = when {
                        showSplash -> 0
                        !onboardingCompleted -> 1
                        !adminRegistered -> 2
                        !isSessionAuthenticated -> 3
                        else -> 4
                    },
                    animationSpec = tween(durationMillis = 300),
                    label = "gate_root_transition"
                ) { stage ->
                    when (stage) {
                        0 -> GateSplashScreen(onFinished = { showSplash = false })
                        1 -> GateOnboardingScreen(
                            onFinished = {
                                settingsManager.setOnboardingCompleted(true)
                                onboardingCompleted = true
                            }
                        )
                        2 -> AdminRegistrationScreen(
                            settingsManager = settingsManager,
                            onRegistrationComplete = { updatedProfile ->
                                adminProfile = updatedProfile
                                appLockEnabled = settingsManager.isAppLockEnabled()
                                biometricEnabled = settingsManager.isBiometricEnabled()
                                adminRegistered = true
                            }
                        )
                        3 -> GateLoginScreen(
                            adminProfile = adminProfile,
                            biometricEnabled = biometricEnabled,
                            settingsManager = settingsManager,
                            onLoginSuccess = { welcomeMsg ->
                                adminProfile = settingsManager.getAdminProfile()
                                pendingWelcomeMessage = welcomeMsg
                                isSessionAuthenticated = true
                            },
                            onProfileUpdated = {
                                adminProfile = settingsManager.getAdminProfile()
                                appLockEnabled = settingsManager.isAppLockEnabled()
                                biometricEnabled = settingsManager.isBiometricEnabled()
                            }
                        )
                        else -> GateOfflineShell(
                            themeMode = themeMode,
                            adminProfile = adminProfile,
                            customWallpaperBitmap = customWallpaperBitmap,
                            appLockEnabled = appLockEnabled,
                            biometricEnabled = biometricEnabled,
                            settingsManager = settingsManager,
                            welcomeMessage = pendingWelcomeMessage,
                            onWelcomeShown = { pendingWelcomeMessage = null },
                            onThemeModeChange = { nextMode ->
                                themeModeName = nextMode.name
                                themePrefs.setThemeMode(nextMode)
                            },
                            onWallpaperUpdated = {
                                wallpaperRev = System.currentTimeMillis()
                            },
                            onAppLockStateChanged = { lockOn, bioOn ->
                                appLockEnabled = lockOn
                                biometricEnabled = bioOn
                            },
                            onAdminProfileUpdated = {
                                adminProfile = settingsManager.getAdminProfile()
                            },
                            onLockNow = {
                                isSessionAuthenticated = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GateOfflineShell(
    themeMode: GateThemeMode,
    adminProfile: LocalAdminProfile,
    customWallpaperBitmap: ImageBitmap?,
    appLockEnabled: Boolean,
    biometricEnabled: Boolean,
    settingsManager: GateLocalSettingsManager,
    welcomeMessage: String?,
    onWelcomeShown: () -> Unit,
    onThemeModeChange: (GateThemeMode) -> Unit,
    onWallpaperUpdated: () -> Unit,
    onAppLockStateChanged: (Boolean, Boolean) -> Unit,
    onAdminProfileUpdated: () -> Unit,
    onLockNow: () -> Unit
) {
    val viewModel: GateViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val dao = GateDatabase.getInstance(app).gateDao()
                GateViewModel(GateRepository(dao))
            }
        }
    )

    val data by viewModel.workspaceState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val searchQuery by viewModel.orderSearchQuery.collectAsStateWithLifecycle()
    val selectedStage by viewModel.selectedStageFilter.collectAsStateWithLifecycle()
    val selectedWorkerId by viewModel.selectedWorkerFilterId.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedMaterialCategory.collectAsStateWithLifecycle()
    val selectedPayrollWorkerId by viewModel.selectedPayrollWorkerId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var showCreateOrderDialog by remember { mutableStateOf(false) }
    var quickProgressOrder by remember { mutableStateOf<WorkOrder?>(null) }

    LaunchedEffect(welcomeMessage) {
        if (!welcomeMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(welcomeMessage)
            onWelcomeShown()
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val lowStockCount = data.lowStockMaterials.size
    val isTopLevelRoute = topLevelDestinations.any { it.route == currentRoute }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val colors = GateThemeColors.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isTopLevelRoute) {
                NavigationRail(
                    containerColor = colors.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(12.dp))
                    topLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.accentGreen,
                                selectedTextColor = colors.accentGreen,
                                indicatorColor = colors.emeraldSoft,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary
                            ),
                            icon = {
                                NavIconWithBadge(
                                    dest = dest,
                                    selected = selected,
                                    lowStockCount = lowStockCount
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_${dest.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = colors.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && isTopLevelRoute) {
                        Column {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.outline.copy(alpha = 0.75f)
                            )
                            NavigationBar(
                                containerColor = colors.surface,
                                tonalElevation = 0.dp
                            ) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.accentGreen,
                                            selectedTextColor = colors.accentGreen,
                                            indicatorColor = colors.emeraldSoft,
                                            unselectedIconColor = colors.textSecondary,
                                            unselectedTextColor = colors.textSecondary
                                        ),
                                        icon = {
                                            NavIconWithBadge(
                                                dest = dest,
                                                selected = selected,
                                                lowStockCount = lowStockCount
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        enterTransition = { fadeIn(animationSpec = tween(200)) },
                        exitTransition = { fadeOut(animationSpec = tween(160)) },
                        modifier = Modifier.widthIn(max = 900.dp).fillMaxSize()
                    ) {
                        composable(ROUTE_HOME) {
                            DashboardScreen(
                                data = data,
                                isMutating = isMutating,
                                adminProfile = adminProfile,
                                customWallpaperBitmap = customWallpaperBitmap,
                                onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                                onOpenOrderDetail = { orderId ->
                                    navController.navigate("order_detail/$orderId")
                                },
                                onQuickUpdateProgress = { order ->
                                    quickProgressOrder = order
                                },
                                onNavigateToOrders = { navigateTopLevel(ROUTE_ORDERS) },
                                onNavigateToStock = { navigateTopLevel(ROUTE_STOCK) },
                                onNavigateToPayroll = { navigateTopLevel(ROUTE_PAYROLL) },
                                onNavigateToFinance = { navigateTopLevel(ROUTE_FINANCE) },
                                onCreateOrderClick = { showCreateOrderDialog = true },
                                onSeedSampleData = { viewModel.seedStarterData() }
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                data = data,
                                themeMode = themeMode,
                                adminProfile = adminProfile,
                                customWallpaperBitmap = customWallpaperBitmap,
                                appLockEnabled = appLockEnabled,
                                biometricEnabled = biometricEnabled,
                                settingsManager = settingsManager,
                                onBack = { navController.popBackStack() },
                                onThemeModeChange = onThemeModeChange,
                                onWallpaperUpdated = onWallpaperUpdated,
                                onAppLockStateChanged = onAppLockStateChanged,
                                onAdminProfileUpdated = onAdminProfileUpdated,
                                onLockNow = onLockNow,
                                onBuildBackupSnapshot = { viewModel.buildBackupSnapshot() },
                                onRestoreBackupSnapshot = { snap, onSuccess ->
                                    viewModel.restoreBackupSnapshot(snap, onSuccess)
                                },
                                onShowMessage = viewModel::postMessage
                            )
                        }

                        composable(ROUTE_ORDERS) {
                            OrdersScreen(
                                orders = data.workOrders,
                                workers = data.workers,
                                searchQuery = searchQuery,
                                selectedStage = selectedStage,
                                selectedWorkerId = selectedWorkerId,
                                onSearchChange = viewModel::setOrderSearchQuery,
                                onStageSelect = viewModel::setStageFilter,
                                onWorkerSelect = viewModel::setWorkerFilter,
                                onOpenOrderDetail = { orderId ->
                                    navController.navigate("order_detail/$orderId")
                                },
                                onCreateOrderClick = { showCreateOrderDialog = true }
                            )
                        }

                        composable(ROUTE_STOCK) {
                            StockScreen(
                                materials = data.materials,
                                selectedCategory = selectedCategory,
                                onSelectCategory = viewModel::setMaterialCategory,
                                onAdjustQuantity = viewModel::adjustMaterialQuantity,
                                onSaveMaterial = { item -> viewModel.saveMaterial(item) },
                                onDeleteMaterial = viewModel::deleteMaterial
                            )
                        }

                        composable(ROUTE_PAYROLL) {
                            PayrollScreen(
                                workers = data.workers,
                                summaries = data.workerPayrollSummaries,
                                entries = data.payrollEntries,
                                orders = data.workOrders,
                                selectedWorkerId = selectedPayrollWorkerId,
                                onSelectWorker = viewModel::setPayrollWorkerFilter,
                                onSaveWorker = { worker -> viewModel.saveWorker(worker) },
                                onDeleteWorker = viewModel::deleteWorker,
                                onAddPayrollEntry = { entry -> viewModel.addPayrollEntry(entry) },
                                onSettleEntry = viewModel::settlePayrollEntry,
                                onDeleteEntry = viewModel::deletePayrollEntry
                            )
                        }

                        composable(ROUTE_FINANCE) {
                            FinanceScreen(
                                data = data,
                                onSaveTransaction = { tx, delta, onSuccess ->
                                    viewModel.saveFinanceTransaction(tx, delta, onSuccess)
                                },
                                onDeleteTransaction = viewModel::deleteFinanceTransaction,
                                onBuildBackupSnapshot = { viewModel.buildBackupSnapshot() },
                                onRestoreBackupSnapshot = { snap, onSuccess ->
                                    viewModel.restoreBackupSnapshot(snap, onSuccess)
                                },
                                onShowMessage = viewModel::postMessage
                            )
                        }

                        composable(
                            route = ROUTE_ORDER_DETAIL,
                            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                        ) { entry ->
                            val orderId = entry.arguments?.getString("orderId").orEmpty()
                            val order = data.workOrders.firstOrNull { it.id == orderId }
                            val orderReports = data.progressReports.filter { it.orderId == orderId }
                            OrderDetailScreen(
                                order = order,
                                reports = orderReports,
                                workers = data.workers,
                                leadNameSuggestions = data.workOrders.map { it.projectLeadName },
                                onBack = { navController.popBackStack() },
                                onUpdateOrder = { updated -> viewModel.updateWorkOrder(updated) },
                                onQuickAddWorker = { worker, onSaved ->
                                    viewModel.saveWorker(worker, onSaved)
                                },
                                onUpdateSurvey = { targetOrder, w, h, model, rail, side, notes, photo ->
                                    viewModel.updateSurveyMeasurements(
                                        targetOrder, w, h, model, rail, side, notes, photo
                                    )
                                },
                                onSubmitProgress = { targetOrder, stage, workerName, note, photo ->
                                    viewModel.submitProgressReport(
                                        targetOrder, stage, workerName, note, photo
                                    )
                                },
                                onDeleteOrder = { id ->
                                    viewModel.deleteWorkOrder(id) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }

                    if (showCreateOrderDialog) {
                        CreateEditOrderDialog(
                            workers = data.workers,
                            leadNameSuggestions = data.workOrders.map { it.projectLeadName },
                            onQuickAddWorker = { worker, onSaved ->
                                viewModel.saveWorker(worker, onSaved)
                            },
                            onDismiss = { showCreateOrderDialog = false },
                            onSave = { newOrder ->
                                viewModel.createWorkOrder(newOrder) {
                                    showCreateOrderDialog = false
                                }
                            }
                        )
                    }

                    quickProgressOrder?.let { targetOrder ->
                        AddProgressReportDialog(
                            order = targetOrder,
                            workers = data.workers,
                            onQuickAddWorker = { worker, onSaved ->
                                viewModel.saveWorker(worker, onSaved)
                            },
                            onDismiss = { quickProgressOrder = null },
                            onSubmit = { stage, workerName, note, photo ->
                                viewModel.submitProgressReport(targetOrder, stage, workerName, note, photo) {
                                    quickProgressOrder = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    dest: GateNavDestination,
    selected: Boolean,
    lowStockCount: Int
) {
    val colors = GateThemeColors.current
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.route == ROUTE_STOCK && lowStockCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = colors.danger,
                    contentColor = GateWhite
                ) {
                    Text(lowStockCount.toString())
                }
            }
        ) {
            Icon(icon, contentDescription = dest.label)
        }
    } else {
        Icon(icon, contentDescription = dest.label)
    }
}
