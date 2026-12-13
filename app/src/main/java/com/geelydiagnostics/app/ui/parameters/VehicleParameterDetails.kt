package com.geelydiagnostics.app.ui.parameters

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.geelydiagnostics.app.ui.catalog.catalogDescription
import com.geelydiagnostics.app.ui.catalog.catalogLabel
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.ui.catalog.formatUpdateTime
import com.geelydiagnostics.app.ui.components.DescriptionBlock
import com.geelydiagnostics.app.ui.components.ValueLine
import com.geelydiagnostics.app.vehicle.property.VehicleParameter
import com.geelydiagnostics.app.R

/** Source-aware technical details shared by every unified catalog section. */
@Composable
internal fun VehicleParameterDetails(
    parameter: VehicleParameter,
    nowMillis: Long,
    updatedSuffix: String = "",
    overviewContent: @Composable () -> Unit = {},
) {
    val resources = LocalResources.current
    parameter.sourceReadings
        .mapNotNull { reading ->
            reading.description?.let { reading.badgeLabel to resources.catalogDescription(reading, it) }
        }
        .distinct()
        .forEach { (source, description) ->
            DescriptionBlock(stringResource(R.string.value_description, source), description)
        }
    ValueLine(stringResource(R.string.value_type), parameter.valueKind)
    ValueLine(
        stringResource(R.string.value_updated),
        formatUpdateTime(parameter.updatedAtMillis, nowMillis) + updatedSuffix,
    )
    overviewContent()
    parameter.sourceReadings.forEach { reading ->
        val label = reading.badgeLabel
        ValueLine(stringResource(R.string.catalog_api_label, label), reading.signalLabel)
        ValueLine(stringResource(R.string.catalog_raw_label, label), reading.value.raw)
        reading.details.forEach { detail ->
            ValueLine("$label · ${resources.catalogLabel(detail.label)}", detail.value)
        }
        reading.sourceTimestampNanos?.let {
            ValueLine(stringResource(R.string.catalog_timestamp_label, label), stringResource(R.string.value_nanos_since_boot, it))
        }
        if (reading.error.isNotBlank()) ValueLine(stringResource(R.string.value_source_error, label), reading.error)
    }
}

@Composable
internal fun VehicleParameterErrors(parameter: VehicleParameter) {
    parameter.sourceReadings.filter { it.error.isNotBlank() }.forEach { reading ->
        Text(
            text = "${reading.source.label}: ${reading.error}",
            color = MaterialTheme.colorScheme.error,
        )
    }
}
