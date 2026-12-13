package com.geelydiagnostics.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.ui.theme.AppSizes
import com.geelydiagnostics.app.ui.theme.AppSpacing
import com.geelydiagnostics.app.ui.theme.AppType
import com.geelydiagnostics.app.vehicle.mapping.VehicleProfile
import com.geelydiagnostics.app.vehicle.vhal.VhalGatewayBackend
import com.geelydiagnostics.app.R

@Composable
internal fun VhalSettingsDialog(
    selectedProfile: VehicleProfile,
    selectedBackend: VhalGatewayBackend,
    decodedCount: Int,
    totalCount: Int,
    onProfileSelected: (VehicleProfile) -> Unit,
    onBackendSelected: (VhalGatewayBackend) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            modifier = Modifier
                .padding(AppSpacing.XLarge)
                .widthIn(max = AppSizes.SettingsDialogMaxWidth)
                .fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.extraLarge,
            border = BorderStroke(AppSizes.Border, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = AppSizes.DialogElevation,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(AppSpacing.XLarge),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Large),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.vhal_settings),
                            fontSize = AppType.DialogTitle,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.vhal_settings_description),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = AppType.Supporting,
                        )
                    }
                    val closeDescription = stringResource(R.string.action_close)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.semantics { contentDescription = closeDescription },
                    ) {
                        Text("×", fontSize = AppType.DialogClose)
                    }
                }

                ProfileSetting(
                    selected = selectedProfile,
                    decodedCount = decodedCount,
                    totalCount = totalCount,
                    onSelected = onProfileSelected,
                )

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
                    Text(
                        text = stringResource(R.string.vhal_transport),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = AppType.Label,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Small),
                    ) {
                        VhalGatewayBackend.entries.forEach { backend ->
                            BackendChoice(
                                backend = backend,
                                selected = backend == selectedBackend,
                                onClick = { onBackendSelected(backend) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = stringResource(R.string.action_done),
                        fontSize = AppType.Body,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSetting(
    selected: VehicleProfile,
    decodedCount: Int,
    totalCount: Int,
    onSelected: (VehicleProfile) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
        Text(
            text = stringResource(R.string.vhal_profile),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = AppType.Label,
            fontWeight = FontWeight.Bold,
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = "${selected.key} · ${selected.vehicle}",
                        fontSize = AppType.BodyEmphasis,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (selected == VehicleProfile.RAW) {
                            stringResource(R.string.vhal_no_profile)
                        } else {
                            stringResource(R.string.vhal_decoded_count, decodedCount, totalCount)
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = AppType.Technical,
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                VehicleProfile.entries.forEach { profile ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(profile.key, fontWeight = FontWeight.Bold)
                                Text(profile.vehicle, fontSize = AppType.Technical)
                            }
                        },
                        onClick = {
                            expanded = false
                            onSelected(profile)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BackendChoice(
    backend: VhalGatewayBackend,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        ),
        border = BorderStroke(
            AppSizes.Border,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Column(Modifier.padding(AppSpacing.Medium)) {
            Text(
                text = backend.title,
                fontSize = AppType.Body,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = backend.description,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontSize = AppType.Technical,
                maxLines = 2,
            )
        }
    }
}
