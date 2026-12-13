package com.geelydiagnostics.app.ui.catalog

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.geelydiagnostics.app.R
import com.geelydiagnostics.app.vehicle.property.VehicleDataSection
import com.geelydiagnostics.app.vehicle.property.VehicleDisplayValue
import com.geelydiagnostics.app.vehicle.property.VehicleParameter
import com.geelydiagnostics.app.vehicle.property.VehiclePropertySource
import com.geelydiagnostics.app.vehicle.property.VehicleSourceReading
import com.geelydiagnostics.app.vehicle.property.primaryReading

internal fun VehicleParameter.sourceCatalogTitle(resources: Resources): String {
    val reading = primaryReading
    if (reading.source == VehiclePropertySource.ECARX) {
        val titles = when (section) {
            VehicleDataSection.PARAMETER -> CatalogResources.sensorTitles
            VehicleDataSection.VEHICLE_INFO -> CatalogResources.carInfoTitles
            VehicleDataSection.CAPABILITY -> CatalogResources.functionTitles
        }
        val key = reading.signalName
        val res = titles[key] ?: if (section == VehicleDataSection.VEHICLE_INFO) {
            titles[key.replace(carInfoTypedPrefix, "")]
        } else null
        if (res != null) return resources.getString(res)
    }
    if (reading.source == VehiclePropertySource.VHAL && reading.profile == "AOSP") {
        val res = CatalogResources.vhalTitles[reading.signalName]
        val base = res?.let(resources::getString) ?: title.substringBefore(" · ")
        val area = title.substringAfter(" · ", "")
        return if (area.isEmpty()) base else "$base · ${area.split(" + ").joinToString(" + ") { resources.catalogLabel(it) }}"
    }
    return unknownSignal.matchEntire(title)?.let {
        resources.getString(R.string.catalog_unknown_signal, reading.source.label, it.groupValues[1])
    } ?: title
}

internal fun Resources.catalogLabel(text: String): String =
    CatalogResources.displayLabels[text]?.let(::getString) ?: text

internal fun Resources.catalogDescription(reading: VehicleSourceReading, original: String): String =
    if (reading.source == VehiclePropertySource.VHAL && reading.profile == "AOSP") {
        CatalogResources.vhalDescriptions[reading.signalName]?.let(::getString) ?: original
    } else original

@Composable
internal fun VehicleParameter.catalogValue(): VehicleDisplayValue = catalogValue(LocalResources.current)

internal fun VehicleParameter.catalogValue(resources: Resources): VehicleDisplayValue =
    value.copy(display = localizeCatalogValue(value, resources::catalogLabel))

// Localize only derived display text. Vendor strings shown verbatim and raw/export data stay intact.
internal fun localizeCatalogValue(value: VehicleDisplayValue, label: (String) -> String): String {
    if (value.display == value.raw) return value.display
    fun translatePiece(piece: String): String {
        val exact = label(piece)
        if (exact != piece) return exact
        val match = numberAndUnit.matchEntire(piece) ?: return piece
        return "${match.groupValues[1]} ${label(match.groupValues[2])}"
    }
    return value.display.split(", ").joinToString(", ", transform = ::translatePiece)
}

private val carInfoTypedPrefix = Regex("^(FLT|INT|INTS|MAP|STRING)_")
private val unknownSignal = Regex("^Неизвестный (?:ECARX|VHAL|MOCK)-сигнал (.+)$")
private val numberAndUnit = Regex("^(-?[0-9]+(?:[.,][0-9]+)?) (.+)$")
