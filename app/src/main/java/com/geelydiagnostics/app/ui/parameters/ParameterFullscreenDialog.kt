package com.geelydiagnostics.app.ui.parameters

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.ui.catalog.catalogTitle
import com.geelydiagnostics.app.ui.catalog.catalogValue
import com.geelydiagnostics.app.ui.catalog.isStale
import com.geelydiagnostics.app.ui.components.FullscreenValueDialog
import com.geelydiagnostics.app.ui.components.ParameterHistoryChart
import com.geelydiagnostics.app.ui.components.ValueLine
import com.geelydiagnostics.app.vehicle.property.VehicleParameter
import com.geelydiagnostics.app.vehicle.property.VehicleParameterSample
import com.geelydiagnostics.app.R

/** Complete fullscreen presentation for one vehicle parameter. */
@Composable
internal fun ParameterFullscreenDialog(
    parameter: VehicleParameter,
    history: List<VehicleParameterSample>,
    nowMillis: Long,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onDismiss: () -> Unit,
) {
    FullscreenValueDialog(
        title = parameter.catalogTitle(),
        apiName = parameter.fieldName,
        idText = parameter.cardIdLabel,
        value = parameter.catalogValue(),
        sourceLabels = parameter.sourceLabels,
        modeLabel = if (parameter.autoUpdates) {
            stringResource(R.string.value_subscription_badge)
        } else {
            stringResource(R.string.value_manual_badge)
        },
        isFavorite = isFavorite,
        onFavoriteToggle = onFavoriteToggle,
        onDismiss = onDismiss,
        chart = if (parameter.chartable) {
            {
                ParameterHistoryChart(
                    samples = history,
                    isLive = parameter.autoUpdates,
                )
            }
        } else {
            null
        },
    ) {
        ParameterDetails(parameter, nowMillis)
    }
}

@Composable
private fun ParameterDetails(parameter: VehicleParameter, nowMillis: Long) {
    VehicleParameterDetails(
        parameter = parameter,
        nowMillis = nowMillis,
        updatedSuffix = if (parameter.isStale(nowMillis)) stringResource(R.string.value_stale_suffix) else "",
    ) {
        ValueLine(
            stringResource(R.string.value_update),
            if (parameter.autoUpdates) stringResource(R.string.value_update_subscription) else stringResource(R.string.value_update_manual),
        )
        if (parameter.changedSinceScan) ValueLine(stringResource(R.string.value_state), stringResource(R.string.value_changed_since_scan))
        ValueLine(
            stringResource(R.string.value_decoding),
            when {
                !parameter.decoded -> stringResource(R.string.value_not_decoded)
                parameter.propertyId != null -> stringResource(R.string.value_merged)
                parameter.sourceReadings.any { it.profile == "AOSP" } ->
                    stringResource(R.string.value_aosp)
                else -> stringResource(R.string.value_profile)
            },
        )
    }
}
