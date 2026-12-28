package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.SehatSunnahHeader
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.JadwalScreen
import com.example.ui.screens.MakananScreen
import com.example.ui.screens.OlahragaScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.theme.Amber600
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Sage200
import com.example.ui.theme.Sage50
import com.example.ui.theme.Sage500
import com.example.ui.theme.SehatSunnahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SehatSunnahTheme {
                SehatSunnahApp()
            }
        }
    }
}

private data class NavTabMeta(
    val tab: AppTab,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val NAV_TABS = listOf(
    NavTabMeta(AppTab.BERANDA, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabMeta(AppTab.MAKANAN, Icons.Rounded.Restaurant, Icons.Outlined.Restaurant),
    NavTabMeta(AppTab.SCAN, Icons.Rounded.CameraAlt, Icons.Outlined.CameraAlt),
    NavTabMeta(AppTab.OLAHRAGA, Icons.Rounded.DirectionsRun, Icons.Outlined.DirectionsRun),
    NavTabMeta(AppTab.JADWAL, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth)
)

@Composable
fun SehatSunnahApp(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeCategory by viewModel.activeCategory.collectAsStateWithLifecycle()
    val selectedFoodSlotKey by viewModel.selectedFoodSlotKey.collectAsStateWithLifecycle()
    val selectedScanSlotKey by viewModel.selectedScanSlotKey.collectAsStateWithLifecycle()
    val scanUiState by viewModel.scanUiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastWarning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { (message, isWarning) ->
            lastToastWarning = isWarning
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Back gesture from secondary tab returns to Beranda
    BackHandler(enabled = selectedTab != AppTab.BERANDA) {
        viewModel.selectTab(AppTab.BERANDA)
    }

    val effectiveFoodSlot = selectedFoodSlotKey
        ?.takeIf { key -> uiState.activeSlots.any { it.key == key } }
        ?: uiState.activeSlots.first().key

    val effectiveScanSlot = selectedScanSlotKey
        ?.takeIf { key -> uiState.activeSlots.any { it.key == key } }
        ?: uiState.activeSlots.first().key

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Sage50)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Sage50,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        containerColor = if (lastToastWarning) Amber600 else Emerald600,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    Surface(
                        color = Color.White.copy(alpha = 0.98f),
                        shadowElevation = 6.dp
                    ) {
                        Column {
                            HorizontalDivider(color = Sage200.copy(alpha = 0.7f))
                            NavigationBar(
                                containerColor = Color.White,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                NAV_TABS.forEach { meta ->
                                    val selected = selectedTab == meta.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(meta.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) meta.activeIcon else meta.inactiveIcon,
                                                contentDescription = meta.tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = meta.tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Emerald700,
                                            selectedTextColor = Emerald700,
                                            indicatorColor = Emerald50,
                                            unselectedIconColor = Sage500,
                                            unselectedTextColor = Sage500
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${meta.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Surface(
                    color = Color.White,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    SehatSunnahHeader(
                        formattedDate = uiState.formattedDate,
                        isFastingMode = uiState.isFastingMode,
                        onToggleMode = { viewModel.toggleDayMode() }
                    )
                }

                Row(modifier = Modifier.weight(1f)) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = Color.White,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NAV_TABS.forEach { meta ->
                                val selected = selectedTab == meta.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(meta.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) meta.activeIcon else meta.inactiveIcon,
                                            contentDescription = meta.tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = meta.tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Emerald700,
                                        selectedTextColor = Emerald700,
                                        indicatorColor = Emerald50,
                                        unselectedIconColor = Sage500,
                                        unselectedTextColor = Sage500
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${meta.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            AppTab.BERANDA -> BerandaScreen(
                                uiState = uiState,
                                onNavigateTab = { viewModel.selectTab(it) },
                                onSelectFoodSlotAndNavigate = { slotKey ->
                                    viewModel.setSelectedFoodSlot(slotKey)
                                    viewModel.selectTab(AppTab.MAKANAN)
                                },
                                onDeleteMealLog = { viewModel.deleteMealLog(it) },
                                onSetWaterCount = { viewModel.setWaterCount(it) },
                                onResetWater = { viewModel.resetWater() },
                                onToggleRecommendedExercise = { viewModel.toggleRecommendedExercise(it) },
                                onDeleteCustomExercise = { viewModel.deleteCustomExercise(it) }
                            )

                            AppTab.MAKANAN -> MakananScreen(
                                uiState = uiState,
                                searchQuery = searchQuery,
                                activeCategory = activeCategory,
                                selectedSlotKey = effectiveFoodSlot,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onCategoryChange = { viewModel.setActiveCategory(it) },
                                onSlotChange = { viewModel.setSelectedFoodSlot(it) },
                                onAddFoodToLog = { viewModel.logFood(it) },
                                onAddCustomFood = { name, portion, cal, cat, p, c, f ->
                                    viewModel.addCustomFood(name, portion, cal, cat, p, c, f)
                                }
                            )

                            AppTab.SCAN -> ScanScreen(
                                uiState = uiState,
                                scanUiState = scanUiState,
                                selectedSlotKey = effectiveScanSlot,
                                onSlotChange = { viewModel.setSelectedScanSlot(it) },
                                onPhotoSelected = { viewModel.onPhotoSelected(it) },
                                onResetScan = { viewModel.resetScan() },
                                onAnalyzePhoto = { viewModel.analyzeSelectedPhoto() },
                                onAddResultToLog = { viewModel.addScannedResultToLog(it) },
                                onAddHistoryToLog = { viewModel.addScanHistoryItemToLog(it) },
                                onClearHistory = { viewModel.clearScanHistory() }
                            )

                            AppTab.OLAHRAGA -> OlahragaScreen(
                                uiState = uiState,
                                onToggleRecommended = { viewModel.toggleRecommendedExercise(it) },
                                onToggleCustom = { viewModel.toggleCustomExercise(it) },
                                onDeleteCustom = { viewModel.deleteCustomExercise(it) },
                                onAddCustomExercise = { name, duration, cal, time ->
                                    viewModel.addCustomExercise(name, duration, cal, time)
                                }
                            )

                            AppTab.JADWAL -> JadwalScreen(
                                uiState = uiState,
                                onToggleWeeklyCheck = { viewModel.toggleWeeklyCheck(it) },
                                onSaveCalorieTarget = { viewModel.saveCalorieTarget(it) },
                                onSaveScheduleTimes = { s, b -> viewModel.saveScheduleTimes(s, b) },
                                onClearTodayLogs = { viewModel.clearTodayLogs() }
                            )
                        }
                    }
                }
            }
        }
    }
}
