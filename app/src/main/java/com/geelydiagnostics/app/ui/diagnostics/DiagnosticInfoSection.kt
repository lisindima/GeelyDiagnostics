package com.geelydiagnostics.app.ui.diagnostics

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.geelydiagnostics.app.model.ReadStatus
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
            detail = details.partInfoDetail.ifBlank {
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
                DiagnosticDetailLine(field.title, field.value?.takeIf(String::isNotBlank) ?: stringResource(R.string.info_not_reported))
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
                if (api.detail.isNotBlank()) DiagnosticNote(api.detail)
            }
        }
    }
}
