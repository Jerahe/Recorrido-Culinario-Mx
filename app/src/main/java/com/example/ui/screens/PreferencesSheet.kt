package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferencesState
import com.example.ui.theme.MesaTheme

private const val BLOG_URL = "https://recorridoculinariomx.wordpress.com/"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PreferencesBottomSheet(
    preferences: UserPreferencesState,
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleVegan: () -> Unit,
    onToggleGlutenFree: () -> Unit,
    onToggleExotic: () -> Unit,
    onSelectMaxPrice: (Int) -> Unit,
    onReset: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val browserErrorMsg = stringResource(R.string.intent_error_browser)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 6.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.prefs_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(R.string.prefs_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("prefs_reset_button"),
                ) {
                    Text(stringResource(R.string.action_reset_all))
                }
            }

            // Language selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.language_section),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        AppLanguage.ES to R.string.language_spanish,
                        AppLanguage.EN to R.string.language_english,
                    ).forEach { (lang, labelRes) ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(stringResource(labelRes)) },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MesaTheme.colors.brandBlack,
                                selectedLabelColor = MesaTheme.colors.brandYellow,
                            ),
                            modifier = Modifier.testTag("lang_chip_${lang.name}"),
                        )
                    }
                }
            }

            HorizontalDivider(color = MesaTheme.colors.hairline)

            // Theme selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.prefs_theme_section),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        ThemePreference.SYSTEM to R.string.prefs_theme_system,
                        ThemePreference.LIGHT to R.string.prefs_theme_light,
                        ThemePreference.DARK to R.string.prefs_theme_dark,
                    ).forEach { (theme, labelRes) ->
                        FilterChip(
                            selected = preferences.themePreference == theme,
                            onClick = { onSelectTheme(theme) },
                            label = { Text(stringResource(labelRes)) },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("theme_chip_${theme.name}"),
                        )
                    }
                }
            }

            HorizontalDivider(color = MesaTheme.colors.hairline)

            // Dietary & flavor preferences
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.prefs_diet_section),
                    style = MaterialTheme.typography.titleMedium,
                )
                PreferenceSwitchRow(
                    icon = Icons.Rounded.Eco,
                    label = stringResource(R.string.filter_vegan),
                    checked = preferences.preferVegan,
                    onCheckedChange = { onToggleVegan() },
                )
                PreferenceSwitchRow(
                    icon = Icons.Rounded.Verified,
                    label = stringResource(R.string.filter_gluten_free),
                    checked = preferences.preferGlutenFree,
                    onCheckedChange = { onToggleGlutenFree() },
                )
                PreferenceSwitchRow(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = stringResource(R.string.filter_exotic),
                    checked = preferences.preferExotic,
                    onCheckedChange = { onToggleExotic() },
                )
            }

            HorizontalDivider(color = MesaTheme.colors.hairline)

            // Default max budget
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.prefs_budget_section),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        1 to stringResource(R.string.prefs_budget_eco),
                        2 to stringResource(R.string.prefs_budget_mod),
                        3 to stringResource(R.string.prefs_budget_all),
                    ).forEach { (rank, label) ->
                        FilterChip(
                            selected = preferences.defaultMaxPriceRank == rank,
                            onClick = { onSelectMaxPrice(rank) },
                            label = { Text(label) },
                            shape = RoundedCornerShape(50.dp),
                        )
                    }
                }
            }

            HorizontalDivider(color = MesaTheme.colors.hairline)

            // About Recorrido Culinario MX
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MesaTheme.colors.brandYellow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_brand_logo),
                            contentDescription = stringResource(R.string.brand_full_name),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.prefs_about_section),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.prefs_about_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, BLOG_URL.toUri()))
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    browserErrorMsg,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_blog_button"),
                    ) {
                        Text(stringResource(R.string.action_open_blog))
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.prefs_info_footer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
