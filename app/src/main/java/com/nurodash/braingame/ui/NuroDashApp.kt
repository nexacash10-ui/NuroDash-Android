package com.nurodash.braingame.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.ui.screens.GameplayScreen
import com.nurodash.braingame.ui.screens.HomeScreen
import com.nurodash.braingame.ui.screens.ModeIntroScreen
import com.nurodash.braingame.ui.screens.OnboardingScreen
import com.nurodash.braingame.ui.screens.ResultsScreen
import com.nurodash.braingame.ui.screens.SettingsScreen
import com.nurodash.braingame.ui.screens.ShopScreen
import com.nurodash.braingame.ui.screens.StatsScreen
import com.nurodash.braingame.ui.theme.NuroDashTheme

private object Routes {
    const val HOME = "home"
    const val STATS = "stats"
    const val SHOP = "shop"
    const val SETTINGS = "settings"
    const val LEVELS = "levels/{modeId}"
    const val PLAY = "play"
    const val RESULTS = "results"

    fun levels(mode: GameMode) = "levels/${mode.id}"
}

@Composable
fun NuroDashApp(viewModel: NuroDashViewModel = viewModel()) {
    val progress by viewModel.progress.collectAsState()
    val gameState by viewModel.gameState.collectAsState()
    val lastSummary by viewModel.lastSummary.collectAsState()

    NuroDashTheme(themeMode = progress.themeMode, accentPalette = progress.selectedPalette) {
        ProvideLocalizedLanguage(language = progress.language) {
            if (!progress.onboardingCompleted) {
                Scaffold { innerPadding ->
                    OnboardingScreen(
                        onFinish = { viewModel.completeOnboarding() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            } else {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val showBottomBar = currentRoute in listOf(Routes.HOME, Routes.STATS, Routes.SHOP, Routes.SETTINGS)

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == Routes.HOME,
                                    onClick = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                                    label = { Text(tr(R.string.nav_home)) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.STATS,
                                    onClick = {
                                        navController.navigate(Routes.STATS) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null) },
                                    label = { Text(tr(R.string.nav_stats)) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.SHOP,
                                    onClick = {
                                        navController.navigate(Routes.SHOP) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.Checkroom, contentDescription = null) },
                                    label = { Text(tr(R.string.nav_shop)) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.SETTINGS,
                                    onClick = {
                                        navController.navigate(Routes.SETTINGS) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                    label = { Text(tr(R.string.nav_settings)) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = if (showBottomBar) Modifier.padding(innerPadding) else Modifier
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                progress = progress,
                                todayIso = viewModel.todayIso(),
                                onSelectMode = { mode -> navController.navigate(Routes.levels(mode)) },
                                onStartDaily = {
                                    val modes = GameMode.entries
                                    val pick = modes[kotlin.math.abs(viewModel.todayIso().hashCode()) % modes.size]
                                    val lvl = if (pick == GameMode.FUNNY_PUZZLE) 1 else 2
                                    viewModel.startLevel(mode = pick, levelNumber = lvl, isPractice = false, isDaily = true)
                                    navController.navigate(Routes.PLAY)
                                }
                            )
                        }

                        composable(Routes.STATS) { StatsScreen(progress = progress) }

                        composable(Routes.SHOP) {
                            ShopScreen(
                                progress = progress,
                                onSelectLungi = viewModel::unlockOrSelectLungi,
                                onSelectRide = viewModel::unlockOrSelectRide,
                                onSelectPalette = viewModel::unlockOrSelectPalette
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                progress = progress,
                                onSelectTheme = viewModel::setTheme,
                                onSelectLanguage = viewModel::setLanguage,
                                onToggleSound = viewModel::setSoundEnabled,
                                onToggleHaptics = viewModel::setHapticsEnabled,
                                onConfirmReset = viewModel::resetProgress
                            )
                        }

                        composable(
                            route = Routes.LEVELS,
                            arguments = listOf(navArgument("modeId") { type = NavType.StringType })
                        ) { entry ->
                            val modeId = entry.arguments?.getString("modeId") ?: GameMode.LUNGI_RUN.id
                            val mode = GameMode.fromId(modeId)
                            ModeIntroScreen(
                                mode = mode,
                                progress = progress,
                                onBack = { navController.popBackStack() },
                                onStartLevel = { levelNum, isPractice ->
                                    viewModel.startLevel(mode = mode, levelNumber = levelNum, isPractice = isPractice, isDaily = false)
                                    navController.navigate(Routes.PLAY) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable(Routes.PLAY) {
                            GameplayScreen(
                                state = gameState,
                                selectedLungi = progress.selectedLungi,
                                selectedRide = progress.selectedRide,
                                hapticsEnabled = progress.hapticsEnabled,
                                onSteerLane = viewModel::steerToLane,
                                onSteerLeft = viewModel::steerLeft,
                                onSteerRight = viewModel::steerRight,
                                onJump = viewModel::triggerJump,
                                onHorn = viewModel::triggerHorn,
                                onDragPuzzle = viewModel::updatePuzzleDrag,
                                onPuzzleAction = viewModel::triggerPuzzleAction,
                                onRevealPuzzleHint = viewModel::revealPuzzleHint,
                                onPause = viewModel::pauseGame,
                                onResume = viewModel::resumeGame,
                                onRestart = {
                                    viewModel.startLevel(
                                        mode = gameState.mode,
                                        levelNumber = gameState.levelSpec.levelNumber,
                                        isPractice = gameState.isPractice,
                                        isDaily = gameState.isDaily
                                    )
                                },
                                onFinishPractice = viewModel::finishPracticeNow,
                                onQuitHome = {
                                    viewModel.abortSession()
                                    navController.popBackStack(Routes.HOME, inclusive = false)
                                },
                                onFinishedNavigate = {
                                    navController.navigate(Routes.RESULTS) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable(Routes.RESULTS) {
                            val summary = lastSummary
                            if (summary != null) {
                                ResultsScreen(
                                    summary = summary,
                                    onNextLevel = { nextLvl ->
                                        viewModel.startLevel(mode = summary.mode, levelNumber = nextLvl, isPractice = false, isDaily = false)
                                        navController.navigate(Routes.PLAY) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                        }
                                    },
                                    onPlayAgain = {
                                        viewModel.startLevel(
                                            mode = summary.mode,
                                            levelNumber = summary.levelNumber,
                                            isPractice = summary.isPractice,
                                            isDaily = summary.isDaily
                                        )
                                        navController.navigate(Routes.PLAY) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                        }
                                    },
                                    onGoHome = { navController.popBackStack(Routes.HOME, inclusive = false) }
                                )
                            } else {
                                HomeScreen(
                                    progress = progress,
                                    todayIso = viewModel.todayIso(),
                                    onSelectMode = { mode -> navController.navigate(Routes.levels(mode)) },
                                    onStartDaily = {
                                        viewModel.startLevel(GameMode.LUNGI_RUN, levelNumber = 2, isPractice = false, isDaily = true)
                                        navController.navigate(Routes.PLAY)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
