package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SavedListType
import com.example.data.model.ScoredRestaurant
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RestaurantListCard
import com.example.ui.state.RecorridoUiState
import com.example.ui.theme.MesaTheme

@Composable
fun SavedScreen(
    uiState: RecorridoUiState,
    onSelectTab: (SavedListType) -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (ScoredRestaurant) -> Unit,
    onSaveNote: (ScoredRestaurant, Int, String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingNoteFor by remember { mutableStateOf<ScoredRestaurant?>(null) }

    val activeItems = when (uiState.savedTab) {
        SavedListType.FAVORITE -> uiState.favoriteItems
        SavedListType.WANT_TO_TRY -> uiState.wantToTryItems
        SavedListType.VISITED -> uiState.visitedItems
        SavedListType.NONE -> emptyList()
    }

    val progress = if (uiState.totalZoneCount > 0) {
        uiState.visitedZoneCount.toFloat() / uiState.totalZoneCount.toFloat()
    } else {
        0f
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("saved_screen"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                Column {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MesaTheme.colors.brandYellow,
                    ) {
                        Text(
                            text = stringResource(R.string.brand_full_name).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MesaTheme.colors.brandBlack,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.saved_headline),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.saved_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Route progress card
            item(key = "progress") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Map,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = stringResource(
                                        R.string.zones_progress_fmt,
                                        uiState.visitedZoneCount,
                                        uiState.totalZoneCount,
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }
            }

            // Segmented list tabs
            item(key = "tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SavedTabPill(
                        label = "${stringResource(R.string.saved_tab_favorites)} (${uiState.favoriteItems.size})",
                        selected = uiState.savedTab == SavedListType.FAVORITE,
                        onClick = { onSelectTab(SavedListType.FAVORITE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("saved_tab_favorites"),
                    )
                    SavedTabPill(
                        label = "${stringResource(R.string.saved_tab_want)} (${uiState.wantToTryItems.size})",
                        selected = uiState.savedTab == SavedListType.WANT_TO_TRY,
                        onClick = { onSelectTab(SavedListType.WANT_TO_TRY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("saved_tab_want"),
                    )
                    SavedTabPill(
                        label = "${stringResource(R.string.saved_tab_visited)} (${uiState.visitedItems.size})",
                        selected = uiState.savedTab == SavedListType.VISITED,
                        onClick = { onSelectTab(SavedListType.VISITED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("saved_tab_visited"),
                    )
                }
            }

            if (activeItems.isEmpty()) {
                item(key = "empty") {
                    val (icon, titleRes, bodyRes) = when (uiState.savedTab) {
                        SavedListType.FAVORITE -> Triple(
                            Icons.Outlined.FavoriteBorder,
                            R.string.saved_empty_favorites_title,
                            R.string.saved_empty_favorites_body,
                        )
                        SavedListType.WANT_TO_TRY -> Triple(
                            Icons.Outlined.BookmarkBorder,
                            R.string.saved_empty_want_title,
                            R.string.saved_empty_want_body,
                        )
                        else -> Triple(
                            Icons.Outlined.CheckCircle,
                            R.string.saved_empty_visited_title,
                            R.string.saved_empty_visited_body,
                        )
                    }
                    EmptyStateCard(
                        icon = icon,
                        title = stringResource(titleRes),
                        body = stringResource(bodyRes),
                        actionLabel = stringResource(R.string.action_explore_now),
                        onAction = onExploreClick,
                    )
                }
            } else {
                items(activeItems, key = { it.restaurant.id }) { scored ->
                    val entry = scored.savedEntry
                    RestaurantListCard(
                        scored = scored,
                        onClick = { onOpenRestaurant(scored.restaurant.id) },
                        onToggleFavorite = { onToggleFavorite(scored) },
                        extraFooter = {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (entry.personalRating > 0) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                repeat(5) { idx ->
                                                    Icon(
                                                        imageVector = if (idx < entry.personalRating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                                        contentDescription = null,
                                                        tint = MesaTheme.colors.starColor,
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = if (entry.personalNote.isNotBlank()) {
                                                "${stringResource(R.string.note_saved_prefix)} ${entry.personalNote}"
                                            } else {
                                                stringResource(R.string.action_edit_note)
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingNoteFor = scored },
                                        modifier = Modifier.testTag("edit_note_${scored.restaurant.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = stringResource(R.string.action_edit_note),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    editingNoteFor?.let { target ->
        PersonalNoteDialog(
            restaurantName = target.restaurant.name,
            initialRating = target.savedEntry.personalRating,
            initialNote = target.savedEntry.personalNote,
            onDismiss = { editingNoteFor = null },
            onSave = { rating, note ->
                onSaveNote(target, rating, note)
                editingNoteFor = null
            },
        )
    }
}

@Composable
private fun SavedTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        onClick = onClick,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun PersonalNoteDialog(
    restaurantName: String,
    initialRating: Int,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit,
) {
    var rating by remember(restaurantName) { mutableIntStateOf(initialRating) }
    var note by remember(restaurantName) { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.note_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = restaurantName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.note_rating_label),
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..5).forEach { value ->
                        IconButton(onClick = { rating = value }) {
                            Icon(
                                imageVector = if (value <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(R.string.note_stars_cd_fmt, value),
                                tint = MesaTheme.colors.starColor,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.note_field_label)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_text_field"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(rating, note) },
                modifier = Modifier.testTag("save_note_button"),
            ) {
                Text(stringResource(R.string.action_save_note))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
