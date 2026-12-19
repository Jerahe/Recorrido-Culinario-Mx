package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.BlogScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.ExperienciasScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MatcherScreen
import com.example.ui.screens.MercadosScreen
import com.example.ui.screens.PreferencesBottomSheet
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.ToursScreen
import com.example.ui.state.AppTab
import com.example.ui.state.RecorridoUiState
import com.example.ui.state.RecorridoViewModel

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val destinations = listOf(
    NavDestination(
        tab = AppTab.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore",
    ),
    NavDestination(
        tab = AppTab.MATCHER,
        labelRes = R.string.nav_matcher,
        selectedIcon = Icons.Filled.Casino,
        unselectedIcon = Icons.Outlined.Casino,
        testTag = "nav_matcher",
    ),
    NavDestination(
        tab = AppTab.BLOG,
        labelRes = R.string.nav_blog,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_blog",
    ),
    NavDestination(
        tab = AppTab.SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved",
    ),
    NavDestination(
        tab = AppTab.REWARDS,
        labelRes = R.string.nav_rewards,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_rewards",
    ),
)

@Composable
fun RecorridoApp(viewModel: RecorridoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedRestaurant = uiState.selectedRestaurantId?.let { id ->
        uiState.allScored.firstOrNull { it.restaurant.id == id }
    }

    val rootDestination = when {
        selectedRestaurant != null -> "detail_${selectedRestaurant.restaurant.id}"
        uiState.showTours -> "tours"
        uiState.showMercados -> "mercados"
        uiState.showExperiencias -> "experiencias"
        else -> "main"
    }

    AnimatedContent(
        targetState = rootDestination,
        transitionSpec = {
            if (targetState != "main") {
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith fadeOut()
            } else {
                fadeIn() togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        label = "root_screen_transition",
    ) { dest ->
        when {
            dest == "tours" -> {
                ToursScreen(onBack = viewModel::closeTours)
            }
            dest == "mercados" -> {
                MercadosScreen(
                    allScored = uiState.allScored,
                    onBack = viewModel::closeMercados,
                    onOpenRestaurant = viewModel::openRestaurant,
                    onToggleFavorite = viewModel::toggleFavorite,
                )
            }
            dest == "experiencias" -> {
                ExperienciasScreen(
                    onBack = viewModel::closeExperiencias,
                    onExploreStops = viewModel::exploreExperience,
                )
            }
            dest.startsWith("detail_") && selectedRestaurant != null -> {
                DetailScreen(
                    scored = selectedRestaurant,
                    similar = viewModel.similarRestaurantsFor(selectedRestaurant),
                    onBack = viewModel::closeRestaurant,
                    onSetListType = { listType ->
                        viewModel.setListType(selectedRestaurant.restaurant.id, selectedRestaurant.savedEntry, listType)
                    },
                    onSaveNote = { rating, note ->
                        viewModel.savePersonalNote(selectedRestaurant.restaurant.id, selectedRestaurant.savedEntry, rating, note)
                    },
                    onOpenRestaurant = viewModel::openRestaurant,
                )
            }
            else -> {
                AdaptiveMainShell(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }

    if (uiState.showPreferences) {
        PreferencesBottomSheet(
            preferences = uiState.preferences,
            language = uiState.language,
            onSelectLanguage = viewModel::setLanguage,
            onDismiss = { viewModel.setPreferencesVisible(false) },
            onSelectTheme = viewModel::updateTheme,
            onToggleVegan = viewModel::togglePrefVegan,
            onToggleGlutenFree = viewModel::togglePrefGlutenFree,
            onToggleExotic = viewModel::togglePrefExotic,
            onSelectMaxPrice = viewModel::updateDefaultMaxPrice,
            onReset = viewModel::resetPreferences,
        )
    }
}

@Composable
private fun AdaptiveMainShell(
    uiState: RecorridoUiState,
    viewModel: RecorridoViewModel,
) {
    val savedCount = uiState.favoriteItems.size + uiState.wantToTryItems.size

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    destinations.forEach { dest ->
                        val selected = uiState.currentTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                NavIconWithBadge(
                                    dest = dest,
                                    selected = selected,
                                    savedCount = savedCount,
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                Box(modifier = Modifier.weight(1f)) {
                    TabContent(uiState = uiState, viewModel = viewModel)
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    androidx.compose.foundation.layout.Column {
                        androidx.compose.material3.HorizontalDivider(
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f),
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            destinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        NavIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            savedCount = savedCount,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    TabContent(uiState = uiState, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    dest: NavDestination,
    selected: Boolean,
    savedCount: Int,
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.tab == AppTab.SAVED && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(if (savedCount > 9) "9+" else "$savedCount")
                }
            },
        ) {
            Icon(imageVector = icon, contentDescription = stringResource(dest.labelRes))
        }
    } else {
        Icon(imageVector = icon, contentDescription = stringResource(dest.labelRes))
    }
}

@Composable
private fun TabContent(
    uiState: RecorridoUiState,
    viewModel: RecorridoViewModel,
) {
    AnimatedContent(
        targetState = uiState.currentTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tab_content_transition",
    ) { tab ->
        when (tab) {
            AppTab.EXPLORE -> ExploreScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateSearchQuery,
                onToggleOccasion = viewModel::toggleOccasion,
                onToggleCategory = viewModel::toggleCategory,
                onToggleZone = viewModel::toggleZone,
                onTogglePriceTier = viewModel::togglePriceTier,
                onToggleOpenNow = viewModel::toggleOpenNow,
                onToggleTerrace = viewModel::toggleTerrace,
                onToggleVegan = viewModel::toggleVegan,
                onToggleExotic = viewModel::toggleExotic,
                onSelectSort = viewModel::setSortOption,
                onClearFilters = viewModel::clearFilters,
                onSurpriseMe = viewModel::surpriseMe,
                onOpenPreferences = { viewModel.setPreferencesVisible(true) },
                onToggleLanguage = viewModel::toggleLanguage,
                onOpenTours = viewModel::openTours,
                onOpenMercados = viewModel::openMercados,
                onOpenExperiencias = viewModel::openExperiencias,
                onShuffleRecommendations = viewModel::shuffleHomeRecommendations,
                onOpenRestaurant = viewModel::openRestaurant,
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenBlog = { viewModel.selectTab(AppTab.BLOG) },
            )

            AppTab.MATCHER -> MatcherScreen(
                uiState = uiState,
                onSelectOccasion = viewModel::setMatcherOccasion,
                onSelectBudget = viewModel::setMatcherBudget,
                onSelectCategory = viewModel::setMatcherCategory,
                onRecommendNow = viewModel::revealMatcherPick,
                onTryAnother = viewModel::nextMatcherPick,
                onOpenRestaurant = viewModel::openRestaurant,
                onToggleFavorite = viewModel::toggleFavorite,
            )

            AppTab.BLOG -> BlogScreen(
                triedDishIds = uiState.triedBlogDishIds,
                onToggleTried = viewModel::toggleBlogDishTried,
                onOpenRestaurant = viewModel::openRestaurant,
            )

            AppTab.SAVED -> SavedScreen(
                uiState = uiState,
                onSelectTab = viewModel::selectSavedTab,
                onOpenRestaurant = viewModel::openRestaurant,
                onToggleFavorite = viewModel::toggleFavorite,
                onSaveNote = { scored, rating, note ->
                    viewModel.savePersonalNote(scored.restaurant.id, scored.savedEntry, rating, note)
                },
                onExploreClick = { viewModel.selectTab(AppTab.EXPLORE) },
            )

            AppTab.REWARDS -> RewardsScreen(
                uiState = uiState,
                onExploreClick = { viewModel.selectTab(AppTab.EXPLORE) },
                onExploreZone = viewModel::exploreZone,
            )
        }
    }
}
