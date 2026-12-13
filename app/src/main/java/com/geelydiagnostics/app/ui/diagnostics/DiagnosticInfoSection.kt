package com.geelydiagnostics.app.ui.diagnostics

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.model.ReadStatus
import com.geelydiagnostics.app.model.DiagnosticApiNote
import com.geelydiagnostics.app.ui.components.StatusCard
import com.geelydiagnostics.app.R

internal fun LazyListScope.diagnosticInfoItems(state: DiagnosticsUiState) {
    val details = state.ecarxDiagnosticDetails
    item("info-status") {
        StatusCard(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.info_api_title),
            description = stringResource(R.string.info_api_description),
            status = details.partInfoStatus,
            detail = if (details.parts.isNotEmpty()) {
                stringResource(R.string.info_part_fill_count, details.parts.count { !it.value.isNullOrBlank() }, details.parts.size)
            } else details.partInfoDetail.ifBlank {
                state.diagnosticsDetail.takeIf { state.diagnosticsStatus == ReadStatus.ERROR }.orEmpty()
            },
        )
    }
    item("info-parts") {
        DiagnosticSectionCard(
            title = stringResource(R.string.info_part_title),
            subtitle = stringResource(R.string.info_part_subtitle),
            initiallyExpanded = true,
        ) {
            if (details.parts.isEmpty()) DiagnosticNote(stringResource(R.string.info_parts_empty))
            details.parts.forEach { field ->
                val titleRes = when (field.key) {
                    "PART_INFO_ECU_CORE_ASSEMBLY_NO" -> R.string.info_part_1
                    "PART_INFO_ECU_DELIVERY_ASSEMBLY_NO" -> R.string.info_part_2
                    "PART_INFO_IHU_VP_LOAD_MODULE_NO" -> R.string.info_part_3
                    "PART_INFO_IHU_AP_LOAD_MODULE_NO" -> R.string.info_part_4
                    "PART_INFO_IHU_VP_LOCAL_CONFIG_NO" -> R.string.info_part_5
                    "PART_INFO_IHU_AP_LOCAL_CONFIG_NO" -> R.string.info_part_6
                    "PART_INFO_IHU_POST_BUILD_NO" -> R.string.info_part_7
                    else -> null
                }
                DiagnosticDetailLine(
                    if (titleRes != null) stringResource(titleRes) else field.title,
                    field.value?.takeIf(String::isNotBlank) ?: stringResource(R.string.info_not_reported),
                )
                if (field.error.isNotBlank()) DiagnosticNote(field.error, isError = true)
            }
        }
    }
    item("info-api") {
        DiagnosticSectionCard(
            title = stringResource(R.string.info_api_capabilities),
            subtitle = stringResource(R.string.info_methods, details.apis.count { it.present == true }, details.apis.size),
        ) {
            DiagnosticNote(stringResource(R.string.info_api_note))
            if (details.apis.isEmpty()) DiagnosticNote(stringResource(R.string.info_api_unchecked))
            details.apis.forEach { api ->
                DiagnosticDetailLine(api.name, when (api.present) {
                    true -> stringResource(R.string.info_api_found)
                    false -> stringResource(R.string.info_api_absent)
                    null -> stringResource(R.string.info_api_not_checked)
                })
                val note = when (api.note) {
                    DiagnosticApiNote.MANAGER_UNAVAILABLE -> stringResource(R.string.info_api_manager_unavailable)
                    DiagnosticApiNote.PRESENCE_ONLY -> stringResource(R.string.info_api_presence_only)
                    null -> api.detail
                }
                if (note.isNotBlank()) DiagnosticNote(note)
            }
        }
    }
}
