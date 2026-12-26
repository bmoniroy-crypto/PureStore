package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.di.AppContainer
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.DiscoveryScreen
import com.example.ui.screens.ManifestoScreen
import com.example.ui.screens.NewAppsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SubmitAppScreen
import com.example.ui.theme.PureStoreExtras
import com.example.ui.viewmodel.DetailsViewModel
import com.example.ui.viewmodel.DiscoveryViewModel
import com.example.ui.viewmodel.ManifestoViewModel
import com.example.ui.viewmodel.NewAppsViewModel
import com.example.ui.viewmodel.PureStoreViewModelFactory
import com.example.ui.viewmodel.SearchViewModel
import com.example.ui.viewmodel.SubmitAppViewModel

@Composable
fun PureStoreApp(
    appContainer: AppContainer,
    currentUserId: String,
    userDisplayName: String?,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = TopLevelDestination.entries.any { it.route == currentRoute }

    val navigateToTopLevel: (TopLevelDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 700.dp

        if (useRail && isTopLevel) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = destination.label
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = PureStoreExtras.colors.badgeBg,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(destination.testTag)
                        )
                    }
                }
                PureStoreNavHost(
                    navController = navController,
                    appContainer = appContainer,
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    onNavigateTopLevel = navigateToTopLevel,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (isTopLevel) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            TopLevelDestination.entries.forEach { destination ->
                                val selected = currentRoute == destination.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopLevel(destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                            contentDescription = destination.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = PureStoreExtras.colors.badgeBg,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(destination.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    PureStoreNavHost(
                        navController = navController,
                        appContainer = appContainer,
                        currentUserId = currentUserId,
                        userDisplayName = userDisplayName,
                        onNavigateTopLevel = navigateToTopLevel
                    )
                }
            }
        }
    }
}

@Composable
private fun PureStoreNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    currentUserId: String,
    userDisplayName: String?,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val baseFactory = remember(appContainer, currentUserId) {
        PureStoreViewModelFactory(appContainer.appRepository, currentUserId = currentUserId)
    }

    NavHost(
        navController = navController,
        startDestination = PureStoreRoutes.ROUTE_DISCOVERY,
        modifier = modifier.fillMaxSize()
    ) {
        composable(PureStoreRoutes.ROUTE_DISCOVERY) {
            val vm: DiscoveryViewModel = viewModel(key = currentUserId, factory = baseFactory)
            DiscoveryScreen(
                viewModel = vm,
                onAppClick = { appId -> navController.navigate(PureStoreRoutes.detailsRoute(appId)) },
                onSearchClick = { onNavigateTopLevel(TopLevelDestination.SEARCH) },
                onSubmitClick = { onNavigateTopLevel(TopLevelDestination.SUBMIT) },
                onManifestoClick = { onNavigateTopLevel(TopLevelDestination.MANIFESTO) }
            )
        }

        composable(PureStoreRoutes.ROUTE_NEW_APPS) {
            val vm: NewAppsViewModel = viewModel(key = currentUserId, factory = baseFactory)
            NewAppsScreen(
                viewModel = vm,
                onAppClick = { appId -> navController.navigate(PureStoreRoutes.detailsRoute(appId)) },
                onSubmitClick = { onNavigateTopLevel(TopLevelDestination.SUBMIT) }
            )
        }

        composable(PureStoreRoutes.ROUTE_SEARCH) {
            val vm: SearchViewModel = viewModel(key = currentUserId, factory = baseFactory)
            SearchScreen(
                viewModel = vm,
                onAppClick = { appId -> navController.navigate(PureStoreRoutes.detailsRoute(appId)) },
                onSubmitClick = { onNavigateTopLevel(TopLevelDestination.SUBMIT) }
            )
        }

        composable(PureStoreRoutes.ROUTE_SUBMIT) {
            val vm: SubmitAppViewModel = viewModel(key = currentUserId, factory = baseFactory)
            SubmitAppScreen(
                viewModel = vm,
                onViewSubmittedApp = { appId -> navController.navigate(PureStoreRoutes.detailsRoute(appId)) },
                onViewNewApps = { onNavigateTopLevel(TopLevelDestination.NEW_APPS) }
            )
        }

        composable(PureStoreRoutes.ROUTE_MANIFESTO) {
            val vm: ManifestoViewModel = viewModel(key = currentUserId, factory = baseFactory)
            ManifestoScreen(
                viewModel = vm,
                userDisplayName = userDisplayName
            )
        }

        composable(
            route = PureStoreRoutes.ROUTE_DETAILS,
            arguments = listOf(navArgument(PureStoreRoutes.ARG_APP_ID) { type = NavType.StringType })
        ) { entry ->
            val appId = entry.arguments?.getString(PureStoreRoutes.ARG_APP_ID).orEmpty()
            val detailsFactory = remember(appId, currentUserId, appContainer) {
                PureStoreViewModelFactory(
                    repository = appContainer.appRepository,
                    currentUserId = currentUserId,
                    appId = appId
                )
            }
            val vm: DetailsViewModel = viewModel(key = "$currentUserId-$appId", factory = detailsFactory)
            DetailsScreen(
                viewModel = vm,
                currentUserId = currentUserId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
