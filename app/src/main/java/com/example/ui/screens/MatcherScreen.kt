package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CuisineCategory
import com.example.data.model.DiningOccasion
import com.example.data.model.PriceTier
import com.example.data.model.ScoredRestaurant
import com.example.ui.components.HeroRestaurantCard
import com.example.ui.i18n.labelRes
import com.example.ui.i18n.shortLabelRes
import com.example.ui.state.RecorridoUiState
import com.example.ui.theme.MesaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatcherScreen(
    uiState: RecorridoUiState,
    onSelectOccasion: (DiningOccasion?) -> Unit,
    onSelectBudget: (PriceTier?) -> Unit,
    onSelectCategory: (CuisineCategory?) -> Unit,
    onRecommendNow: () -> Unit,
    onTryAnother: () -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (ScoredRestaurant) -> Unit,
    modifier: Modifier = Modifier,
) {
    val matcher = uiState.matcher
    val matchCount = uiState.matcherCandidates.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("matcher_screen"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "header") {
                Column {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MesaTheme.colors.brandYellow,
                    ) {
                        Text(
                            text = stringResource(R.string.matcher_eyebrow).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MesaTheme.colors.brandBlack,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.matcher_headline),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.matcher_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Step 1: Occasion
            item(key = "step_occasion") {
                StepCard(title = stringResource(R.string.matcher_step_occasion)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        DiningOccasion.entries.forEach { occasion ->
                            val selected = matcher.occasion == occasion
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectOccasion(occasion) },
                                label = { Text(stringResource(occasion.labelRes)) },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("matcher_occ_${occasion.name}"),
                            )
                        }
                    }
                }
            }

            // Step 2: Budget
            item(key = "step_budget") {
                StepCard(title = stringResource(R.string.matcher_step_budget)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FilterChip(
                            selected = matcher.maxPrice == null,
                            onClick = { onSelectBudget(null) },
                            label = { Text(stringResource(R.string.matcher_budget_any)) },
                            shape = RoundedCornerShape(50.dp),
                        )
                        PriceTier.entries.forEach { tier ->
                            val selected = matcher.maxPrice == tier
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectBudget(tier) },
                                label = { Text("${tier.symbol} ${stringResource(tier.shortLabelRes)}") },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                ),
                                modifier = Modifier.testTag("matcher_price_${tier.name}"),
                            )
                        }
                    }
                }
            }

            // Step 3: Cuisine
            item(key = "step_cuisine") {
                StepCard(title = stringResource(R.string.matcher_step_cuisine)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FilterChip(
                            selected = matcher.category == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text(stringResource(R.string.matcher_cuisine_any)) },
                            shape = RoundedCornerShape(50.dp),
                        )
                        CuisineCategory.entries.forEach { category ->
                            val selected = matcher.category == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = { Text(stringResource(category.labelRes)) },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiary,
                                ),
                                modifier = Modifier.testTag("matcher_cat_${category.name}"),
                            )
                        }
                    }
                }
            }

            // CTA & live count
            item(key = "cta") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (matchCount > 0) {
                            stringResource(R.string.matcher_matches_fmt, matchCount)
                        } else {
                            stringResource(R.string.matcher_no_match)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (matchCount > 0) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onRecommendNow,
                        enabled = matchCount > 0,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("recommend_now_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_recommend_now),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            // Animated recommendation reveal
            if (uiState.matcherPick != null) {
                item(key = "result") {
                    AnimatedContent(
                        targetState = Pair(matcher.revealPulse, uiState.matcherPick),
                        transitionSpec = {
                            (fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = spring())) togetherWith fadeOut()
                        },
                        label = "matcher_reveal",
                    ) { (_, pick) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.matcher_result_label),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }

                            HeroRestaurantCard(
                                scored = pick,
                                onClick = { onOpenRestaurant(pick.restaurant.id) },
                                onToggleFavorite = { onToggleFavorite(pick) },
                            )

                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = stringResource(R.string.matcher_why_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.matcher_standout_fmt,
                                            pick.matchReason,
                                            pick.restaurant.signatureDishes.first().name,
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (matchCount > 1) {
                                    OutlinedButton(
                                        onClick = onTryAnother,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("try_another_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_try_another))
                                    }
                                }
                                Button(
                                    onClick = { onOpenRestaurant(pick.restaurant.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("matcher_view_details_button"),
                                ) {
                                    Text(stringResource(R.string.action_view_details))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.large,
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
