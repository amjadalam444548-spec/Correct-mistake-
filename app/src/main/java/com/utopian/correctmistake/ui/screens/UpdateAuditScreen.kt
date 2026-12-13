package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.ReadinessCheckState
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun UpdateAuditScreen(state: AuditStateHolder) {
    val report = state.updateAuditReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TOOL 06 — UPDATE AUDIT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Verifies applicationId, versionCode, SDK compatibility, signing certificate, and user data preservation for in-place updates without uninstalling.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.runUpdateAudit() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Run Update Compatibility Audit")
                    }
                }
            }
        }

        if (report != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (report.canUpdateWithoutUninstall) SoftGreenSurface else Color(0xFFFFFBEB)),
                    border = BorderStroke(1.dp, if (report.canUpdateWithoutUninstall) GreenAccent else WarningAmber),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Update Compatibility: ${report.compatibilityPercent}% — ${report.updateReadinessStatus}", fontWeight = FontWeight.Bold, color = if (report.canUpdateWithoutUninstall) DarkGreenPrimary else WarningAmber)
                        Text("Passed: ${report.passedCount} • Failed: ${report.failedCount} • Untested: ${report.untestedCount}", style = MaterialTheme.typography.bodySmall)
                        Text(report.dataPreservationNote, style = MaterialTheme.typography.labelSmall, color = SlateText)
                    }
                }
            }
            items(report.checks) { chk ->
                val fg = when (chk.state) {
                    ReadinessCheckState.PASSED -> DarkGreenPrimary
                    ReadinessCheckState.FAILED -> ErrorRed
                    ReadinessCheckState.UNTESTED -> WarningAmber
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(chk.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(chk.state.label, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(chk.detail, style = MaterialTheme.typography.bodySmall, color = MutedText)
                        chk.requiredCorrection?.let { Text("Required Correction: $it", style = MaterialTheme.typography.labelSmall, color = ErrorRed) }
                    }
                }
            }
        }
    }
}
