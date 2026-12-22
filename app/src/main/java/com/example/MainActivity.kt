package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.AppTab
import com.example.domain.HubTab
import com.example.domain.ThemeMode
import com.example.ui.ZalViewModel
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.SidePluginDock
import com.example.ui.components.ZalTopBar
import com.example.ui.screens.ElectricalScreen
import com.example.ui.screens.FormulasSettingsHub
import com.example.ui.screens.NormalCalculatorScreen
import com.example.ui.theme.ZalCalculatorTheme
import com.example.ui.theme.ZalTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZalCalculatorApp()
        }
    }
}

@Composable
fun ZalCalculatorApp(
    viewModel: ZalViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = when (state.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    ZalCalculatorTheme(darkTheme = darkTheme) {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val showToast: (String) -> Unit = { msg ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    ZalTopBar(
                        subtitle = if (state.activeTab == AppTab.ELECTRICAL) {
                            state.activeTool.fullTitle
                        } else {
                            "Normal & Scientific Calculator"
                        },
                        historyCount = state.history.size,
                        onOpenHistory = { viewModel.setHistorySheetOpen(true) },
                        onOpenFormulas = { viewModel.openHub(HubTab.FORMULAS) },
                    )
                },
                bottomBar = {
                    val zalColors = ZalTheme.colors
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        NavigationBarItem(
                            selected = state.activeTab == AppTab.ELECTRICAL && !state.isHubOpen,
                            onClick = { viewModel.selectTab(AppTab.ELECTRICAL) },
                            icon = {
                                Icon(
                                    imageVector = if (state.activeTab == AppTab.ELECTRICAL) Icons.Filled.Bolt else Icons.Outlined.Bolt,
                                    contentDescription = stringResource(R.string.nav_electrical),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_electrical)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = zalColors.power,
                                selectedTextColor = zalColors.power,
                                indicatorColor = zalColors.powerContainer,
                            ),
                            modifier = Modifier.testTag("nav_electrical"),
                        )
                        NavigationBarItem(
                            selected = state.activeTab == AppTab.NORMAL && !state.isHubOpen,
                            onClick = { viewModel.selectTab(AppTab.NORMAL) },
                            icon = {
                                Icon(
                                    imageVector = if (state.activeTab == AppTab.NORMAL) Icons.Filled.Calculate else Icons.Outlined.Calculate,
                                    contentDescription = stringResource(R.string.nav_normal),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_normal)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = zalColors.voltage,
                                selectedTextColor = zalColors.voltage,
                                indicatorColor = zalColors.voltageContainer,
                            ),
                            modifier = Modifier.testTag("nav_normal"),
                        )
                        NavigationBarItem(
                            selected = state.isHubOpen && state.hubTab == HubTab.VIDEOS,
                            onClick = { viewModel.openVideoForCurrentTool() },
                            icon = {
                                Icon(
                                    imageVector = if (state.isHubOpen && state.hubTab == HubTab.VIDEOS) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle,
                                    contentDescription = stringResource(R.string.nav_videos),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_videos)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = zalColors.voltage,
                                selectedTextColor = zalColors.voltage,
                                indicatorColor = zalColors.voltageContainer,
                            ),
                            modifier = Modifier.testTag("nav_videos"),
                        )
                        NavigationBarItem(
                            selected = state.isHubOpen && state.hubTab != HubTab.VIDEOS,
                            onClick = { viewModel.openHub(HubTab.FORMULAS) },
                            icon = {
                                Icon(
                                    imageVector = if (state.isHubOpen && state.hubTab != HubTab.VIDEOS) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                    contentDescription = stringResource(R.string.nav_formulas),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_formulas)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = zalColors.resistance,
                                selectedTextColor = zalColors.resistance,
                                indicatorColor = zalColors.resistanceContainer,
                            ),
                            modifier = Modifier.testTag("nav_formulas"),
                        )
                    }
                },
            ) { innerPadding ->
                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tab_content",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) { tab ->
                    when (tab) {
                        AppTab.ELECTRICAL -> ElectricalScreen(
                            state = state,
                            viewModel = viewModel,
                            onOpenFormulas = { viewModel.openHub(HubTab.FORMULAS) },
                            onNotify = showToast,
                        )
                        AppTab.NORMAL -> NormalCalculatorScreen(
                            state = state,
                            viewModel = viewModel,
                            onNotify = showToast,
                        )
                    }
                }
            }

            // Edge-Docked Side Plugin Dock -> Formulas (f(x)) & Videos (8s)
            AnimatedVisibility(
                visible = !state.isHubOpen,
                enter = fadeIn() + slideInHorizontally { it },
                exit = fadeOut() + slideOutHorizontally { it },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 84.dp),
            ) {
                SidePluginDock(
                    onOpenFormulas = { viewModel.openHub(HubTab.FORMULAS) },
                    onOpenVideos = { viewModel.openVideoForCurrentTool() },
                )
            }

            // Full-Screen Formulas & Settings Hub Overlay
            AnimatedVisibility(
                visible = state.isHubOpen,
                enter = slideInHorizontally(animationSpec = spring()) { it } + fadeIn(),
                exit = slideOutHorizontally(animationSpec = spring()) { it } + fadeOut(),
            ) {
                FormulasSettingsHub(
                    state = state,
                    viewModel = viewModel,
                    onNotify = showToast,
                )
            }

            // Shared Calculation History Bottom Sheet
            if (state.isHistorySheetOpen) {
                HistoryBottomSheet(
                    history = state.history,
                    onDismiss = { viewModel.setHistorySheetOpen(false) },
                    onSelectEntry = { viewModel.restoreFromHistory(it) },
                    onClearAll = {
                        viewModel.clearHistory()
                        showToast("History cleared")
                    },
                )
            }
        }
    }
}
