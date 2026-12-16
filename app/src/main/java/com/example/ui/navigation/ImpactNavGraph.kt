package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ImpactBottomNavBar
import com.example.ui.screens.AddTreesScreen
import com.example.ui.screens.ForceScreen
import com.example.ui.screens.GreenForestCardScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MaintenancePlansScreen
import com.example.ui.screens.MyForestScreen
import com.example.ui.screens.RewardsMarketplaceScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.WelcomeOnboardingScreen
import com.example.ui.viewmodel.ImpactForestViewModel

object ImpactRoutes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val MY_FOREST = "my_forest"
    const val ADD_TREES = "add_trees"
    const val MAINTENANCE_PLANS = "maintenance_plans"
    const val LEADERBOARD = "leaderboard"
    const val REWARDS = "rewards_marketplace"
    const val GREENFOREST_CARD = "greenforest_card"
    const val FORCE = "force"
    const val PROFILE = "user_profile"
}

private val TOP_LEVEL_ROUTES = setOf(
    ImpactRoutes.HOME,
    ImpactRoutes.MY_FOREST,
    ImpactRoutes.ADD_TREES,
    ImpactRoutes.LEADERBOARD,
    ImpactRoutes.PROFILE,
)

@Composable
fun ImpactForestApp(
    viewModel: ImpactForestViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ImpactRoutes.WELCOME

    val showBottomBar = currentRoute != ImpactRoutes.WELCOME

    fun navigateTopLevel(route: String) {
        if (route == currentRoute) return
        navController.navigate(route) {
            popUpTo(ImpactRoutes.HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToDestination(route: String) {
        if (route in TOP_LEVEL_ROUTES) {
            navigateTopLevel(route)
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                ImpactBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateTopLevel(route) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp),
        ) {
            NavHost(
                navController = navController,
                startDestination = ImpactRoutes.WELCOME,
                enterTransition = {
                    val target = targetState.destination.route
                    if (target in TOP_LEVEL_ROUTES || target == ImpactRoutes.WELCOME) {
                        fadeIn(animationSpec = tween(160, easing = FastOutSlowInEasing))
                    } else {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(240, easing = FastOutSlowInEasing),
                        ) + fadeIn(animationSpec = tween(180))
                    }
                },
                exitTransition = {
                    val target = targetState.destination.route
                    if (target in TOP_LEVEL_ROUTES || target == ImpactRoutes.WELCOME) {
                        fadeOut(animationSpec = tween(130, easing = FastOutSlowInEasing))
                    } else {
                        fadeOut(animationSpec = tween(180))
                    }
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(180, easing = FastOutSlowInEasing))
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(160))
                },
            ) {
                composable(ImpactRoutes.WELCOME) {
                    WelcomeOnboardingScreen(
                        isDarkTheme = uiState.isDarkTheme,
                        onToggleTheme = viewModel::toggleTheme,
                        onGetStarted = {
                            navController.navigate(ImpactRoutes.HOME) {
                                popUpTo(ImpactRoutes.WELCOME) { inclusive = true }
                            }
                        },
                        onExploreForest = {
                            navController.navigate(ImpactRoutes.HOME) {
                                popUpTo(ImpactRoutes.WELCOME) { inclusive = true }
                            }
                            navController.navigate(ImpactRoutes.MY_FOREST) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(ImpactRoutes.HOME) {
                    HomeDashboardScreen(
                        uiState = uiState,
                        onNavigate = ::navigateToDestination,
                        onToggleTheme = viewModel::toggleTheme,
                        onClaimQuest = viewModel::claimDailyQuest,
                        onDismissMessage = viewModel::clearStatusBanner,
                    )
                }

                composable(ImpactRoutes.MY_FOREST) {
                    MyForestScreen(
                        uiState = uiState,
                        onSelectTree = viewModel::selectTree,
                        onSelectFilter = viewModel::selectTreeFilter,
                        onManageMaintenance = { navigateToDestination(ImpactRoutes.MAINTENANCE_PLANS) },
                    )
                }

                composable(ImpactRoutes.ADD_TREES) {
                    AddTreesScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateTopLevel(ImpactRoutes.HOME)
                            }
                        },
                        onConfirmPlanting = { qty, species, targetRoute ->
                            viewModel.sponsorTrees(qty, species)
                            navigateToDestination(targetRoute)
                        },
                    )
                }

                composable(ImpactRoutes.MAINTENANCE_PLANS) {
                    MaintenancePlansScreen(
                        uiState = uiState,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateTopLevel(ImpactRoutes.HOME)
                            }
                        },
                        onSelectCareTier = viewModel::selectMaintenanceTier,
                    )
                }

                composable(ImpactRoutes.LEADERBOARD) {
                    LeaderboardScreen(
                        uiState = uiState,
                        onSelectScope = viewModel::selectLeaderboardScope,
                    )
                }

                composable(ImpactRoutes.REWARDS) {
                    RewardsMarketplaceScreen(
                        uiState = uiState,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateTopLevel(ImpactRoutes.HOME)
                            }
                        },
                        onSelectCategory = viewModel::selectRewardCategory,
                        onRedeemOffer = viewModel::redeemOffer,
                        onOpenGreenForestCard = { navigateToDestination(ImpactRoutes.GREENFOREST_CARD) },
                        onDismissMessage = viewModel::clearStatusBanner,
                    )
                }

                composable(ImpactRoutes.GREENFOREST_CARD) {
                    GreenForestCardScreen(
                        uiState = uiState,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateTopLevel(ImpactRoutes.HOME)
                            }
                        },
                        onSelectCardTier = viewModel::selectCardTier,
                        onViewAllRewards = { navigateToDestination(ImpactRoutes.REWARDS) },
                    )
                }

                composable(ImpactRoutes.FORCE) {
                    ForceScreen(
                        uiState = uiState,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateTopLevel(ImpactRoutes.HOME)
                            }
                        },
                        onSelectCategory = viewModel::selectPetitionCategory,
                        onSignPetition = viewModel::signPetition,
                        onCreatePetition = viewModel::createCustomPetition,
                        onDismissMessage = viewModel::clearStatusBanner,
                    )
                }

                composable(ImpactRoutes.PROFILE) {
                    UserProfileScreen(
                        uiState = uiState,
                        onOpenWelcome = {
                            navController.navigate(ImpactRoutes.WELCOME) {
                                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            }
                        },
                        onNavigate = ::navigateToDestination,
                        onSetDarkTheme = viewModel::setDarkTheme,
                        onToggleAutoRenew = viewModel::setAutoRenew,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                    )
                }
            }
        }
    }
}
