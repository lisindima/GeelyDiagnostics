package com.geelydiagnostics.app.ui.catalog

import com.geelydiagnostics.app.vehicle.ecarx.EcarxCarInfoMetadata
import com.geelydiagnostics.app.vehicle.ecarx.EcarxFunctionMetadata
import com.geelydiagnostics.app.vehicle.ecarx.EcarxSensorMetadata
import com.geelydiagnostics.app.vehicle.property.VehicleDisplayValue
import org.junit.Assert.assertEquals
import org.junit.Test

class VehicleCatalogTextTest {
    private val testLabels = mapOf("Включено" to "开启", "км/ч" to "km/h", "Дизель" to "柴油")
    private fun present(value: VehicleDisplayValue): String =
        localizeCatalogValue(value) { testLabels[it] ?: it }

    @Test
    fun translatesDecodedTextWithoutChangingRawValue() {
        val value = VehicleDisplayValue(display = "Включено", raw = "1")
        assertEquals("开启", present(value))
        assertEquals("1", value.raw)
        assertEquals("Включено", value.display)
    }

    @Test
    fun leavesVerbatimVendorStringsUntouchedEvenWhenTheyMatchKnownLabels() {
        assertEquals("Включено", present(VehicleDisplayValue.raw("Включено")))
    }

    @Test
    fun translatesNumericUnitsAndIndividualDecodedListItems() {
        assertEquals("123.5 km/h", present(VehicleDisplayValue("123.5 км/ч", "34.3")))
        assertEquals("柴油, 42", present(VehicleDisplayValue("Дизель, 42", "1048835, 42")))
        assertEquals("unknown payload", present(VehicleDisplayValue("unknown payload", "29")))
    }

    @Test
    fun allCyrillicStaticEcarxTitlesHaveResourcesByApiName() {
        val cyrillic = Regex("[\\u0400-\\u04FF]")
        val tables = listOf(
            EcarxSensorMetadata.fields to CatalogResources.sensorTitles,
            EcarxCarInfoMetadata.fields to CatalogResources.carInfoTitles,
            EcarxFunctionMetadata.fields to CatalogResources.functionTitles,
        )
        for ((fields, resources) in tables) {
            assertEquals(emptySet<String>(), fields.filterValues { cyrillic.containsMatchIn(it.title) }.keys - resources.keys)
        }
    }
}
