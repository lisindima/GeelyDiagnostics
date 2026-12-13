package com.geelydiagnostics.app.ui.catalog

import com.geelydiagnostics.app.model.*

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.vehicle.property.VehicleParameter
import com.geelydiagnostics.app.R
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@Composable
internal fun rememberCurrentTimeMillis(): State<Long> = produceState(System.currentTimeMillis()) {
    while (true) {
        delay(1_000L)
        value = System.currentTimeMillis()
    }
}

@Composable
internal fun formatUpdateTime(updatedAtMillis: Long?, nowMillis: Long): String {
    if (updatedAtMillis == null) return stringResource(R.string.freshness_no_data)
    val clock = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(updatedAtMillis))
    val ageSeconds = elapsedAgeSeconds(updatedAtMillis, nowMillis)
    val age = when {
        ageSeconds < 2 -> stringResource(R.string.freshness_now)
        ageSeconds < 60 -> stringResource(R.string.freshness_seconds, ageSeconds)
        ageSeconds < 3_600 -> stringResource(R.string.freshness_minutes, ageSeconds / 60)
        else -> stringResource(R.string.freshness_hours, ageSeconds / 3_600)
    }
    return "$clock · $age"
}

internal fun elapsedAgeSeconds(updatedAtMillis: Long, nowMillis: Long): Long =
    max(0L, nowMillis - updatedAtMillis) / 1_000L

internal fun VehicleParameter.isStale(nowMillis: Long): Boolean {
    if (!autoUpdates) return false
    val updatedAt = updatedAtMillis ?: return expectedUpdateIntervalMillis != null
    val limit = expectedUpdateIntervalMillis ?: return false
    return nowMillis - updatedAt > limit
}
