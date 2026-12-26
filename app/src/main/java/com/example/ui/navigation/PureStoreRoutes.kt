package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

object PureStoreRoutes {
    const val ROUTE_DISCOVERY = "discovery"
    const val ROUTE_NEW_APPS = "new_apps"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_SUBMIT = "submit"
    const val ROUTE_MANIFESTO = "manifesto"
    const val ARG_APP_ID = "appId"
    const val ROUTE_DETAILS = "details/{$ARG_APP_ID}"

    fun detailsRoute(appId: String): String = "details/$appId"
}

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DISCOVERY(
        route = PureStoreRoutes.ROUTE_DISCOVERY,
        label = "Discover",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_discover"
    ),
    NEW_APPS(
        route = PureStoreRoutes.ROUTE_NEW_APPS,
        label = "New Apps",
        selectedIcon = Icons.Filled.NewReleases,
        unselectedIcon = Icons.Outlined.NewReleases,
        testTag = "nav_new_apps"
    ),
    SEARCH(
        route = PureStoreRoutes.ROUTE_SEARCH,
        label = "Search",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    SUBMIT(
        route = PureStoreRoutes.ROUTE_SUBMIT,
        label = "Submit",
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline,
        testTag = "nav_submit"
    ),
    MANIFESTO(
        route = PureStoreRoutes.ROUTE_MANIFESTO,
        label = "Manifesto",
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_manifesto"
    )
}
