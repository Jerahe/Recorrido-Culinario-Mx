package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CulinaryZone
import com.example.ui.i18n.labelRes
import com.example.ui.state.RecorridoUiState
import com.example.ui.theme.MesaTheme

private data class ExplorerLevel(
    val number: Int,
    val titleRes: Int,
    val minPoints: Int,
    val nextPoints: Int?,
    val nextTitleRes: Int?,
)

private data class RewardBadge(
    val id: String,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val current: Int,
    val target: Int,
) {
    val unlocked: Boolean get() = current >= target
    val progress: Float get() = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

private data class PointRule(
    val icon: ImageVector,
    val labelRes: Int,
    val points: Int,
)

private fun resolveLevel(points: Int): ExplorerLevel = when {
    points >= 500 -> ExplorerLevel(4, R.string.rewards_level_4, 500, null, null)
    points >= 250 -> ExplorerLevel(3, R.string.rewards_level_3, 250, 500, R.string.rewards_level_4)
    points >= 100 -> ExplorerLevel(2, R.string.rewards_level_2, 100, 250, R.string.rewards_level_3)
    else -> ExplorerLevel(1, R.string.rewards_level_1, 0, 100, R.string.rewards_level_2)
}

@Composable
fun RewardsScreen(
    uiState: RecorridoUiState,
    onExploreClick: () -> Unit,
    onExploreZone: (CulinaryZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    val visitedCount = uiState.visitedItems.size
    val favoritesCount = uiState.favoriteItems.size
    val wantCount = uiState.wantToTryItems.size
    val zoneCount = uiState.visitedZoneCount
    val triedBlogCount = uiState.triedBlogDishIds.size
    val notesCount = remember(uiState.allScored) {
        uiState.allScored.count { it.savedEntry.personalNote.isNotBlank() }
    }

    val totalPoints = remember(visitedCount, favoritesCount, wantCount, zoneCount, triedBlogCount, notesCount) {
        visitedCount * 25 +
            zoneCount * 30 +
            triedBlogCount * 20 +
            notesCount * 15 +
            favoritesCount * 10 +
            wantCount * 5
    }

    val level = remember(totalPoints) { resolveLevel(totalPoints) }
    val levelProgress = if (level.nextPoints != null) {
        ((totalPoints - level.minPoints).toFloat() / (level.nextPoints - level.minPoints).toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }

    val badges = remember(visitedCount, favoritesCount, notesCount, zoneCount, triedBlogCount) {
        listOf(
            RewardBadge(
                id = "first_stop",
                titleRes = R.string.rewards_badge_first_stop_title,
                descRes = R.string.rewards_badge_first_stop_desc,
                icon = Icons.Rounded.Restaurant,
                current = visitedCount,
                target = 1,
            ),
            RewardBadge(
                id = "collector",
                titleRes = R.string.rewards_badge_collector_title,
                descRes = R.string.rewards_badge_collector_desc,
                icon = Icons.Rounded.Favorite,
                current = favoritesCount,
                target = 5,
            ),
            RewardBadge(
                id = "critic",
                titleRes = R.string.rewards_badge_critic_title,
                descRes = R.string.rewards_badge_critic_desc,
                icon = Icons.Rounded.EditNote,
                current = notesCount,
                target = 3,
            ),
            RewardBadge(
                id = "zones",
                titleRes = R.string.rewards_badge_zones_title,
                descRes = R.string.rewards_badge_zones_desc,
                icon = Icons.Rounded.Explore,
                current = zoneCount,
                target = 4,
            ),
            RewardBadge(
                id = "brave",
                titleRes = R.string.rewards_badge_brave_title,
                descRes = R.string.rewards_badge_brave_desc,
                icon = Icons.Rounded.LocalFireDepartment,
                current = triedBlogCount,
                target = 3,
            ),
            RewardBadge(
                id = "master",
                titleRes = R.string.rewards_badge_master_title,
                descRes = R.string.rewards_badge_master_desc,
                icon = Icons.Rounded.WorkspacePremium,
                current = visitedCount,
                target = 10,
            ),
        )
    }

    val unlockedCount = badges.count { it.unlocked }

    val pointRules = remember {
        listOf(
            PointRule(Icons.Rounded.CheckCircle, R.string.rewards_how_visited, 25),
            PointRule(Icons.Rounded.LocationOn, R.string.rewards_how_zone, 30),
            PointRule(Icons.AutoMirrored.Rounded.MenuBook, R.string.rewards_how_blog, 20),
            PointRule(Icons.Rounded.EditNote, R.string.rewards_how_note, 15),
            PointRule(Icons.Rounded.Favorite, R.string.rewards_how_favorite, 10),
            PointRule(Icons.Rounded.Bookmark, R.string.rewards_how_want, 5),
        )
    }

    val brandYellow = MesaTheme.colors.brandYellow
    val brandBlack = MesaTheme.colors.brandBlack

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("rewards_screen"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item(key = "header") {
                Column {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = brandYellow,
                    ) {
                        Text(
                            text = stringResource(R.string.rewards_eyebrow).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = brandBlack,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.rewards_headline),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.rewards_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Hero Culinary Passport Card
            item(key = "passport_card") {
                val gradientStart = brandYellow
                val gradientEnd = Color(0xFFFFB703)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(gradientStart, gradientEnd),
                            ),
                        )
                        .drawBehind {
                            val ringColor = brandBlack.copy(alpha = 0.08f)
                            drawCircle(
                                color = ringColor,
                                radius = size.height * 0.85f,
                                center = Offset(size.width * 0.92f, size.height * 0.15f),
                                style = Stroke(width = 18.dp.toPx()),
                            )
                            drawCircle(
                                color = ringColor,
                                radius = size.height * 0.5f,
                                center = Offset(size.width * 0.92f, size.height * 0.15f),
                                style = Stroke(width = 10.dp.toPx()),
                            )
                        }
                        .padding(20.dp)
                        .testTag("rewards_passport_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = brandBlack,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = brandYellow,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${stringResource(R.string.rewards_level_prefix, level.number)} · ${stringResource(level.titleRes)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = brandYellow,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.MilitaryTech,
                                contentDescription = null,
                                tint = brandBlack.copy(alpha = 0.85f),
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "$totalPoints",
                                style = MaterialTheme.typography.displayLarge,
                                color = brandBlack,
                                fontWeight = FontWeight.Black,
                            )
                            Text(
                                text = stringResource(R.string.rewards_points_label),
                                style = MaterialTheme.typography.titleLarge,
                                color = brandBlack.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50.dp)),
                                color = brandBlack,
                                trackColor = brandBlack.copy(alpha = 0.16f),
                                strokeCap = StrokeCap.Round,
                            )
                            Text(
                                text = if (level.nextPoints != null && level.nextTitleRes != null) {
                                    stringResource(
                                        R.string.rewards_next_level_fmt,
                                        level.nextPoints - totalPoints,
                                        stringResource(level.nextTitleRes),
                                    )
                                } else {
                                    stringResource(R.string.rewards_max_level)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = brandBlack.copy(alpha = 0.85f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        HorizontalDivider(color = brandBlack.copy(alpha = 0.15f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            PassportStat(
                                value = "$visitedCount",
                                label = stringResource(R.string.rewards_stat_visited),
                                textColor = brandBlack,
                                modifier = Modifier.weight(1f),
                            )
                            PassportStat(
                                value = "$unlockedCount/${badges.size}",
                                label = stringResource(R.string.rewards_stat_badges),
                                textColor = brandBlack,
                                modifier = Modifier.weight(1f),
                            )
                            PassportStat(
                                value = "$notesCount",
                                label = stringResource(R.string.rewards_stat_notes),
                                textColor = brandBlack,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Badges section
            item(key = "badges_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.rewards_badges_section),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "$unlockedCount/${badges.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            item(key = "badges_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    badges.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { badge ->
                                BadgeCard(
                                    badge = badge,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Zone Stamps section
            item(key = "stamps_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.rewards_stamps_section),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${uiState.visitedZoneCount}/${uiState.totalZoneCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = stringResource(R.string.rewards_stamps_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CulinaryZone.entries.chunked(2).forEach { rowZones ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowZones.forEach { zone ->
                                    val stamped = zone in uiState.visitedZones
                                    ZoneStampChip(
                                        zone = zone,
                                        stamped = stamped,
                                        onClick = { onExploreZone(zone) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowZones.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // How to earn points card
            item(key = "how_to_earn") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.rewards_how_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        pointRules.forEach { rule ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = rule.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(rule.labelRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = "+${rule.points}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // CTA to keep exploring
            item(key = "cta") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("rewards_explore_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.rewards_cta_explore),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = stringResource(R.string.rewards_local_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PassportStat(
    value: String,
    label: String,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor.copy(alpha = 0.78f),
        )
    }
}

@Composable
private fun BadgeCard(
    badge: RewardBadge,
    modifier: Modifier = Modifier,
) {
    val unlocked = badge.unlocked
    val containerColor = if (unlocked) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderColor = if (unlocked) {
        MesaTheme.colors.brandYellow
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        modifier = modifier
            .border(
                width = if (unlocked) 1.5.dp else 1.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.large,
            )
            .testTag("reward_badge_${badge.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 2.dp else 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (unlocked) {
                                MesaTheme.colors.brandBlack
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (unlocked) badge.icon else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) {
                            MesaTheme.colors.brandYellow
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = if (unlocked) {
                        stringResource(R.string.rewards_badge_unlocked)
                    } else {
                        "${badge.current.coerceAtMost(badge.target)}/${badge.target}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = stringResource(badge.titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = stringResource(badge.descRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
            )
            LinearProgressIndicator(
                progress = { badge.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun ZoneStampChip(
    zone: CulinaryZone,
    stamped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (stamped) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        modifier = modifier
            .height(58.dp)
            .border(
                width = 1.dp,
                color = if (stamped) {
                    MesaTheme.colors.brandYellow
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = MaterialTheme.shapes.medium,
            )
            .testTag("rewards_zone_${zone.name}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (stamped) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (stamped) {
                    MesaTheme.colors.brandYellow
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(zone.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (stamped) {
                        MaterialTheme.colorScheme.onSecondary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(if (stamped) R.string.rewards_stamp_done else R.string.rewards_stamp_pending),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (stamped) {
                        MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
        }
    }
}
