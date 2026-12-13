package com.geelydiagnostics.app.ui.components

import com.geelydiagnostics.app.model.*
import com.geelydiagnostics.app.ui.theme.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.geelydiagnostics.app.vehicle.property.VehicleDisplayValue
import com.geelydiagnostics.app.R
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource

@Composable
internal fun FullscreenValueDialog(
    title: String,
    apiName: String,
    idText: String,
    value: VehicleDisplayValue,
    sourceLabels: List<String>,
    modeLabel: String,
    isFavorite: Boolean = false,
    onFavoriteToggle: () -> Unit = {},
    onDismiss: () -> Unit,
    chart: (@Composable () -> Unit)? = null,
    details: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        FullscreenValueScreen(
            title = title,
            apiName = apiName,
            idText = idText,
            value = value,
            sourceLabels = sourceLabels,
            modeLabel = modeLabel,
            isFavorite = isFavorite,
            onFavoriteToggle = onFavoriteToggle,
            onDismiss = onDismiss,
            chart = chart,
            details = details,
        )
    }
}

/** Directly renderable content used by both the dialog and Android Studio Preview. */
@Composable
internal fun FullscreenValueScreen(
    title: String,
    apiName: String,
    idText: String,
    value: VehicleDisplayValue,
    sourceLabels: List<String>,
    modeLabel: String,
    isFavorite: Boolean = false,
    onFavoriteToggle: () -> Unit = {},
    onDismiss: () -> Unit,
    chart: (@Composable () -> Unit)? = null,
    details: @Composable () -> Unit,
) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = AppSpacing.Huge,
                    vertical = AppSpacing.XXXLarge,
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.XLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            SourceBadges(sourceLabels)
                            if (modeLabel.isNotBlank()) {
                                Text(
                                    text = modeLabel,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = AppType.Supporting,
                                )
                            }
                        }
                        Spacer(Modifier.width(AppSpacing.Large))
                        val favoriteDescription = stringResource(
                            if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
                        )
                        IconButton(
                            onClick = onFavoriteToggle,
                            modifier = Modifier.semantics {
                                contentDescription = favoriteDescription
                            },
                        ) {
                            Text(
                                text = if (isFavorite) "★" else "☆",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = AppType.DialogFavorite,
                            )
                        }
                        Spacer(Modifier.width(AppSpacing.Small))
                        val closeDescription = stringResource(R.string.action_close)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.semantics { contentDescription = closeDescription },
                        ) {
                            Text(
                                text = "×",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = AppType.DialogClose,
                                lineHeight = AppType.DialogCloseLine,
                            )
                        }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(AppSizes.Border, MaterialTheme.colorScheme.outlineVariant),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Column {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = AppSpacing.XLarge,
                                    vertical = AppSpacing.Default,
                                ),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.Technical),
                            ) {
                                Text(
                                    text = title,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontSize = AppType.DialogTitle,
                                    lineHeight = AppType.DialogTitleLine,
                                    fontWeight = FontWeight.Bold,
                                )
                                TechnicalLabel(
                                    apiName = apiName,
                                    idLabel = idText,
                                    fontSize = AppType.Body,
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = value.display,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = AppSpacing.XLarge,
                                                vertical = AppSpacing.XXLarge,
                                            ),
                                        textAlign = TextAlign.Center,
                                        fontSize = AppType.DialogValue,
                                        lineHeight = AppType.DialogValueLine,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
                if (chart != null) {
                    item { chart() }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(AppSizes.Border, MaterialTheme.colorScheme.outlineVariant),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = AppSpacing.XLarge,
                                vertical = AppSpacing.Large,
                            ),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium),
                        ) {
                            Text(
                                text = stringResource(R.string.value_raw),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = FontFamily.Monospace,
                                fontSize = AppType.Supporting,
                                fontWeight = FontWeight.Bold,
                            )
                            SelectionContainer {
                                Text(
                                    text = "raw  ${value.raw}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = AppType.SectionTitle,
                                    lineHeight = AppType.DialogRawLine,
                                )
                            }
                            details()
                        }
                    }
                }
                item {
                    Button(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(stringResource(R.string.action_back_to_list), fontSize = AppType.Count)
                    }
                }
            }
        }
}
