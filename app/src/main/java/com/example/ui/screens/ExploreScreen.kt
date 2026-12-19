package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Deck
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.BlogContent
import com.example.ui.theme.MesaTheme
import com.example.data.model.AppLanguage
import com.example.data.model.CuisineCategory
import com.example.data.model.CulinaryZone
import com.example.data.model.DiningOccasion
import com.example.data.model.PriceTier
import com.example.data.model.ScoredRestaurant
import com.example.data.model.SortOption
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeroRestaurantCard
import com.example.ui.components.RestaurantListCard
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.labelRes
import com.example.ui.state.FilterState
import com.example.ui.state.RecorridoUiState
import java.util.Calendar

private fun occasionIcon(occasion: DiningOccasion): ImageVector = when (occasion) {
    DiningOccasion.ANTOJO -> Icons.Rounded.LocalDining
    DiningOccasion.CITA -> Icons.Rounded.Favorite
    DiningOccasion.AMIGOS -> Icons.Rounded.Groups
    DiningOccasion.MERCADO -> Icons.Rounded.Storefront
    DiningOccasion.EXOTICO -> Icons.Rounded.LocalFireDepartment
    DiningOccasion.SOBREMESA -> Icons.Rounded.Coffee
}

@Composable
fun ExploreScreen(
    uiState: RecorridoUiState,
    onSearchChange: (String) -> Unit,
    onToggleOccasion: (DiningOccasion) -> Unit,
    onToggleCategory: (CuisineCategory?) -> Unit,
    onToggleZone: (CulinaryZone?) -> Unit,
    onTogglePriceTier: (PriceTier) -> Unit,
    onToggleOpenNow: () -> Unit,
    onToggleTerrace: () -> Unit,
    onToggleVegan: () -> Unit,
    onToggleExotic: () -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onClearFilters: () -> Unit,
    onSurpriseMe: () -> Unit,
    onOpenPreferences: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenTours: () -> Unit,
    onOpenMercados: () -> Unit,
    onOpenExperiencias: () -> Unit,
    onShuffleRecommendations: () -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (ScoredRestaurant) -> Unit,
    onOpenBlog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSortMenu by remember { mutableStateOf(false) }
    val filters = uiState.filters
    val currentLanguage = LocalAppLanguage.current
    val greetingRes = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> R.string.greeting_morning
            hour < 18 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("explore_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            // Brand logo banner & quick actions header
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MesaTheme.colors.brandYellow,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_logo_banner"),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_brand_logo),
                            contentDescription = stringResource(R.string.brand_full_name),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    // Top row: time-of-day greeting on the left + ES/EN language button & preferences on the right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(greetingRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Surface(
                                onClick = onToggleLanguage,
                                shape = RoundedCornerShape(50.dp),
                                color = if (currentLanguage == AppLanguage.EN) {
                                    MesaTheme.colors.brandBlack
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("language_toggle_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = stringResource(R.string.language_toggle_cd),
                                        tint = if (currentLanguage == AppLanguage.EN) {
                                            MesaTheme.colors.brandYellow
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${stringResource(R.string.language_chip_es)} / ${stringResource(R.string.language_chip_en)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (currentLanguage == AppLanguage.EN) {
                                            MesaTheme.colors.brandYellow
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenPreferences,
                                modifier = Modifier.testTag("open_preferences_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = stringResource(R.string.action_settings),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    // Headline row + Surprise me button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.explore_headline),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .testTag("surprise_me_button")
                                .clickable(onClick = onSurpriseMe),
                            shape = RoundedCornerShape(50.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Casino,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(R.string.action_surprise),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // Search bar
            item(key = "search") {
                OutlinedTextField(
                    value = filters.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        if (filters.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_filters),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .testTag("search_input"),
                )
            }

            // Featured hero card when not filtering aggressively
            if (!filters.hasActiveFilters && uiState.featuredRestaurant != null) {
                item(key = "featured") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.section_featured),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HeroRestaurantCard(
                            scored = uiState.featuredRestaurant,
                            onClick = { onOpenRestaurant(uiState.featuredRestaurant.restaurant.id) },
                            onToggleFavorite = { onToggleFavorite(uiState.featuredRestaurant) },
                        )
                    }
                }
            }

            // Editorial banner linking to the blog's 5 comidas raras de México feature
            if (!filters.hasActiveFilters) {
                item(key = "blog_banner") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                            .clip(MaterialTheme.shapes.large)
                            .clickable(onClick = onOpenBlog)
                            .testTag("explore_blog_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.blog_eyebrow).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = BlogContent.featureTitle(currentLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = stringResource(R.string.blog_banner_cta),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Mood / plan strip
            item(key = "moods") {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = stringResource(R.string.section_moods),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(DiningOccasion.entries, key = { it.name }) { occasion ->
                            val selected = filters.selectedOccasion == occasion
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleOccasion(occasion) },
                                label = { Text(stringResource(occasion.labelRes)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = occasionIcon(occasion),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("occasion_chip_${occasion.name}"),
                            )
                        }
                    }
                }
            }

            // Culinary categories strip
            item(key = "categories") {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = stringResource(R.string.section_cuisines),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "cat_all") {
                            FilterChip(
                                selected = filters.selectedCategory == null,
                                onClick = { onToggleCategory(null) },
                                label = { Text(stringResource(R.string.filter_all)) },
                                shape = RoundedCornerShape(50.dp),
                            )
                        }
                        items(CuisineCategory.entries, key = { it.name }) { category ->
                            val selected = filters.selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleCategory(category) },
                                label = { Text(stringResource(category.labelRes)) },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                ),
                                modifier = Modifier.testTag("category_chip_${category.name}"),
                            )
                        }
                    }
                }
            }

            // Zones strip
            item(key = "zones") {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Text(
                        text = stringResource(R.string.section_zones),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "zone_all") {
                            FilterChip(
                                selected = filters.selectedZone == null,
                                onClick = { onToggleZone(null) },
                                label = { Text(stringResource(R.string.filter_all)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                    )
                                },
                                shape = RoundedCornerShape(50.dp),
                            )
                        }
                        items(CulinaryZone.entries, key = { it.name }) { zone ->
                            val selected = filters.selectedZone == zone
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleZone(zone) },
                                label = { Text(stringResource(zone.labelRes)) },
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.testTag("zone_chip_${zone.name}"),
                            )
                        }
                    }
                }
            }

            // Quick toggles + Price filters
            item(key = "quick_filters") {
                LazyRow(
                    modifier = Modifier.padding(top = 8.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = filters.openNowOnly,
                            onClick = onToggleOpenNow,
                            label = { Text(stringResource(R.string.filter_open_now)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("filter_open_now"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = filters.exoticOnly,
                            onClick = onToggleExotic,
                            label = { Text(stringResource(R.string.filter_exotic)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("filter_exotic"),
                        )
                    }
                    items(PriceTier.entries, key = { it.name }) { tier ->
                        FilterChip(
                            selected = filters.selectedPriceTier == tier,
                            onClick = { onTogglePriceTier(tier) },
                            label = { Text(tier.symbol) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("filter_price_${tier.name}"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = filters.terraceOnly,
                            onClick = onToggleTerrace,
                            label = { Text(stringResource(R.string.filter_terrace)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Deck,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                    item {
                        FilterChip(
                            selected = filters.veganOnly,
                            onClick = onToggleVegan,
                            label = { Text(stringResource(R.string.filter_vegan)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Eco,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }

            // Section header with count + sort dropdown + clear button
            item(key = "results_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.section_recommended),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (filters.hasActiveFilters) {
                                    stringResource(R.string.results_count_fmt, uiState.filteredResults.size)
                                } else {
                                    stringResource(
                                        R.string.results_random_fmt,
                                        uiState.homeRecommendations.size,
                                        uiState.allScored.size,
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            AnimatedVisibility(
                                visible = filters.hasActiveFilters,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                TextButton(
                                    onClick = onClearFilters,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("clear_filters_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.clear_filters),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                    }

                    if (!filters.hasActiveFilters) {
                        Surface(
                            onClick = onShuffleRecommendations,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shuffle_recommendations_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.action_shuffle),
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = stringResource(R.string.action_shuffle),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    } else {
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag("sort_button")
                                    .clickable { showSortMenu = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = stringResource(R.string.sort_label),
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = stringResource(filters.sortOption.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (filters.sortOption == option) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            MaterialTheme.colorScheme.outlineVariant
                                                        },
                                                    ),
                                            )
                                            Text(stringResource(option.labelRes))
                                        }
                                    },
                                    onClick = {
                                        onSelectSort(option)
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                    }
                }
            }

            val displayedResults = if (filters.hasActiveFilters) {
                uiState.filteredResults
            } else {
                uiState.homeRecommendations
            }

            if (displayedResults.isEmpty()) {
                item(key = "empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = stringResource(R.string.no_results_title),
                        body = stringResource(R.string.no_results_body),
                        actionLabel = stringResource(R.string.clear_filters),
                        onAction = onClearFilters,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    )
                }
            } else {
                items(displayedResults, key = { it.restaurant.id }) { scored ->
                    RestaurantListCard(
                        scored = scored,
                        onClick = { onOpenRestaurant(scored.restaurant.id) },
                        onToggleFavorite = { onToggleFavorite(scored) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp),
                    )
                }
            }

            // Uploaded "EXPERIENCIAS LOCALES" banner button alongside the bottom banners
            item(key = "experiencias_banner") {
                Surface(
                    onClick = onOpenExperiencias,
                    shape = MaterialTheme.shapes.large,
                    color = androidx.compose.ui.graphics.Color(0xFFD91E85),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp)
                        .testTag("experiencias_banner_button"),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_experiencias_locales_banner),
                        contentDescription = stringResource(R.string.exp_banner_cd),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Uploaded "TIANGUIS Y MERCADOS" banner button above Tours
            item(key = "mercados_banner") {
                Surface(
                    onClick = onOpenMercados,
                    shape = MaterialTheme.shapes.large,
                    color = androidx.compose.ui.graphics.Color(0xFFD61F00),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 6.dp)
                        .testTag("mercados_banner_button"),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tianguis_mercados_banner),
                        contentDescription = stringResource(R.string.mercados_banner_cd),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Uploaded "TOURS Y GUIAS" banner button at the bottom of the app
            item(key = "tours_banner") {
                Surface(
                    onClick = onOpenTours,
                    shape = MaterialTheme.shapes.large,
                    color = androidx.compose.ui.graphics.Color(0xFF2075B2),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 14.dp)
                        .testTag("tours_banner_button"),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tours_guias_banner),
                        contentDescription = stringResource(R.string.tours_banner_cd),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
