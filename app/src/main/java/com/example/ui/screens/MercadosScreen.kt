package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.MercadosCatalog
import com.example.data.model.ScoredRestaurant
import com.example.ui.components.RestaurantListCard

private val MercadosBannerRed = Color(0xFFD61F00)

private enum class MarketGroup {
    MUNICIPAL,
    FARMERS,
    TIANGUIS,
}

private val municipalIds = setOf(
    "mercado-rio-cuale",
    "mercado-emiliano-zapata",
    "mercado-del-mar-5dic",
    "mercado-el-pitillal",
    "mercado-palmar-aramara",
)

private val farmersIds = setOf(
    "olas-altas-farmers-market",
    "art-market-marina",
    "three-hens-and-a-rooster",
    "organic-select-fluvial",
)

private val tianguisIds = setOf(
    "tianguis-las-mojoneras",
    "tianguis-coapinole",
    "tianguis-ixtapa",
)

private val allMarketIds = MercadosCatalog.all.map { it.id }.toSet()

@Composable
private fun marketGroupLabel(group: MarketGroup): String = when (group) {
    MarketGroup.MUNICIPAL -> stringResource(R.string.mercados_filter_municipal)
    MarketGroup.FARMERS -> stringResource(R.string.mercados_filter_farmers)
    MarketGroup.TIANGUIS -> stringResource(R.string.mercados_filter_tianguis)
}

private fun marketGroupIcon(group: MarketGroup): ImageVector = when (group) {
    MarketGroup.MUNICIPAL -> Icons.Rounded.Storefront
    MarketGroup.FARMERS -> Icons.Rounded.LocalFlorist
    MarketGroup.TIANGUIS -> Icons.Rounded.ShoppingBag
}

@Composable
fun MercadosScreen(
    allScored: List<ScoredRestaurant>,
    onBack: () -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (ScoredRestaurant) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedGroup by remember { mutableStateOf<MarketGroup?>(null) }

    val marketItems = remember(allScored, selectedGroup) {
        val base = allScored.filter { it.restaurant.id in allMarketIds }
        when (selectedGroup) {
            null -> base
            MarketGroup.MUNICIPAL -> base.filter { it.restaurant.id in municipalIds }
            MarketGroup.FARMERS -> base.filter { it.restaurant.id in farmersIds }
            MarketGroup.TIANGUIS -> base.filter { it.restaurant.id in tianguisIds }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("mercados_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar with Back button
            item(key = "top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 8.dp, end = 20.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mercados_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Text(
                        text = stringResource(R.string.mercados_screen_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Uploaded red TIANGUIS Y MERCADOS banner
            item(key = "banner") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MercadosBannerRed,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tianguis_mercados_banner),
                        contentDescription = stringResource(R.string.mercados_banner_cd),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Intro copy
            item(key = "intro") {
                Text(
                    text = stringResource(R.string.mercados_intro),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            // Filter chips by market type
            item(key = "filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "grp_all") {
                        FilterChip(
                            selected = selectedGroup == null,
                            onClick = { selectedGroup = null },
                            label = { Text(stringResource(R.string.filter_all)) },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MercadosBannerRed,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.testTag("mercados_filter_ALL"),
                        )
                    }
                    items(MarketGroup.entries, key = { it.name }) { group ->
                        val selected = selectedGroup == group
                        FilterChip(
                            selected = selected,
                            onClick = { selectedGroup = if (selected) null else group },
                            label = { Text(marketGroupLabel(group)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = marketGroupIcon(group),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MercadosBannerRed,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                            ),
                            modifier = Modifier.testTag("mercados_filter_${group.name}"),
                        )
                    }
                }
            }

            // Market count label
            item(key = "count") {
                Text(
                    text = stringResource(R.string.mercados_count_fmt, marketItems.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            // Market cards (tapping opens full DetailScreen)
            items(marketItems, key = { it.restaurant.id }) { scored ->
                RestaurantListCard(
                    scored = scored,
                    onClick = { onOpenRestaurant(scored.restaurant.id) },
                    onToggleFavorite = { onToggleFavorite(scored) },
                    extraFooter = {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MercadosBannerRed,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = scored.restaurant.hoursLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            // Tip card
            item(key = "tip") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.mercados_tip_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.mercados_tip_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                        )
                    }
                }
            }
        }
    }
}
