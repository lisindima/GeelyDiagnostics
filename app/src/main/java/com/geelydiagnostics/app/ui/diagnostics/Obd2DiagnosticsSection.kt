package com.geelydiagnostics.app.ui.diagnostics

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.model.*
import com.geelydiagnostics.app.ui.components.CountSummary
import com.geelydiagnostics.app.ui.components.EmptyMessage
import com.geelydiagnostics.app.ui.components.StatusCard
import com.geelydiagnostics.app.ui.components.aggregateReadStatus
import com.geelydiagnostics.app.vehicle.vhal.Obd2Properties
import com.geelydiagnostics.app.vehicle.vhal.formatVhalNumber
import com.geelydiagnostics.app.R

internal fun LazyListScope.obd2DiagnosticsItems(state: DiagnosticsUiState) {
    val snapshot = state.obd2
    val status = if (snapshot.capabilities.isNotEmpty()) {
        aggregateReadStatus(snapshot.capabilities.map { it.status })
    } else if (state.vhalStatus == ReadStatus.ERROR) ReadStatus.ERROR else ReadStatus.NOT_CHECKED
    item("obd2-status") {
        StatusCard(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.obd_diagnostics),
            description = "VHAL · " + when (snapshot.backend) {
                "HIDL" -> stringResource(R.string.obd_direct_hidl)
                "CAR_DIAGNOSTIC_MANAGER" -> "Car API"
                else -> state.selectedVhalBackend.title
            },
            status = status,
            detail = when {
                snapshot.detail.isNotBlank() -> snapshot.detail
                state.vhalStatus == ReadStatus.ERROR -> state.vhalDetail
                status == ReadStatus.ERROR || status == ReadStatus.PARTIAL ->
                    stringResource(R.string.obd_partial_note)
                else -> ""
            },
        )
    }
    item("obd2-live") {
        if (snapshot.live != null) {
            Obd2FrameCard(snapshot.live, freeze = false, autoUpdates = snapshot.autoUpdates)
        } else {
            DiagnosticSectionCard(stringResource(R.string.obd_live_frame), stringResource(R.string.obd_no_data), initiallyExpanded = true) {
                DiagnosticNote(stringResource(R.string.obd_live_unavailable))
            }
        }
    }
    item("obd2-freeze-title") {
        CountSummary(
            title = stringResource(R.string.obd_freeze_frames),
            count = snapshot.freezeFrames.size,
            detail = stringResource(R.string.obd_freeze_summary, snapshot.freezeTimestamps.size),
        )
    }
    if (snapshot.freezeFrames.isEmpty()) {
        item("obd2-freeze-empty") {
            EmptyMessage(if (snapshot.capabilities.any {
                it.propertyId == Obd2Properties.INFO && it.status == ReadStatus.AVAILABLE
            } && snapshot.freezeTimestamps.isEmpty()) {
                stringResource(R.string.obd_saved_freeze_empty)
            } else stringResource(R.string.obd_freeze_unavailable))
        }
    } else snapshot.freezeFrames.forEachIndexed { index, frame ->
        item("obd2-freeze-$index-${frame.requestedTimestampNanos ?: frame.timestampNanos}") {
            Obd2FrameCard(frame, freeze = true)
        }
    }
    item("obd2-access") {
        DiagnosticSectionCard(
            title = stringResource(R.string.obd_access),
            subtitle = stringResource(R.string.obd_access_details),
        ) {
            if (snapshot.capabilities.isEmpty()) DiagnosticNote(stringResource(R.string.obd_support_unchecked))
            snapshot.capabilities.forEach { capability ->
                DiagnosticDetailLine(Obd2Properties.name(capability.propertyId), when {
                    capability.status == ReadStatus.ERROR -> stringResource(R.string.obd_read_error)
                    capability.supported == false -> stringResource(R.string.obd_unavailable)
                    capability.status == ReadStatus.AVAILABLE -> stringResource(R.string.obd_read)
                    capability.status == ReadStatus.PARTIAL -> stringResource(R.string.obd_partial)
                    capability.supported == true -> stringResource(R.string.obd_supported)
                    else -> stringResource(R.string.obd_unchecked)
                })
                if (capability.detail.isNotBlank()) {
                    DiagnosticNote(capability.detail, isError = capability.status == ReadStatus.ERROR)
                }
            }
            if (snapshot.backend.isNotBlank()) DiagnosticDetailLine(stringResource(R.string.obd_backend), snapshot.backend)
        }
    }
    item("obd2-note") {
        DiagnosticNote(stringResource(R.string.obd_no_merge_note))
    }
}

@Composable
private fun Obd2FrameCard(frame: Obd2Frame, freeze: Boolean, autoUpdates: Boolean = false) {
    val count = frame.integers.size + frame.floats.size
    DiagnosticSectionCard(
        title = if (freeze) {
            stringResource(R.string.obd_freeze_frame) + frame.dtc.takeIf(String::isNotBlank)?.let { " · $it" }.orEmpty()
        } else stringResource(R.string.obd_live_frame),
        subtitle = if (freeze) {
            stringResource(R.string.obd_freeze_subtitle, count, (frame.requestedTimestampNanos ?: frame.timestampNanos)?.toString() ?: "—")
        } else {
            stringResource(R.string.obd_live_subtitle, count, if (autoUpdates) stringResource(R.string.obd_subscription) else stringResource(R.string.data_manual_update_lower))
        },
        initiallyExpanded = !freeze,
    ) {
        if (frame.error.isNotBlank()) DiagnosticNote(frame.error, isError = true)
        if (count == 0 && frame.error.isBlank()) DiagnosticNote(stringResource(R.string.obd_no_sensor_values))
        frame.integers.toSortedMap().forEach { (id, value) ->
            DiagnosticDetailLine(obdIntegerNameRes[id]?.let { stringResource(it) } ?: "OBD int[$id]", value.toString())
        }
        frame.floats.toSortedMap().forEach { (id, value) ->
            DiagnosticDetailLine(obdFloatNameRes[id]?.let { stringResource(it) } ?: "OBD float[$id]", formatVhalNumber(value))
        }
        DiagnosticNote(stringResource(R.string.obd_timestamp, frame.timestampNanos?.toString() ?: "—"))
        DiagnosticNote(stringResource(R.string.obd_raw_values))
    }
}

// AOSP Android 11 IntegerSensorIndex / FloatSensorIndex. Unknown/vendor indices remain visible.
private val obdIntegerNameRes = mapOf(1 to R.string.obd_sensor_mil, 4 to R.string.obd_sensor_intake_temp,
    7 to R.string.obd_sensor_engine_runtime, 13 to R.string.obd_sensor_ambient_temp, 23 to R.string.obd_sensor_oil_temp)
private val obdFloatNameRes = mapOf(0 to R.string.obd_sensor_engine_load, 1 to R.string.obd_sensor_coolant_temp,
    8 to R.string.obd_sensor_rpm, 9 to R.string.obd_sensor_speed, 12 to R.string.obd_sensor_throttle,
    42 to R.string.obd_sensor_fuel_level)
