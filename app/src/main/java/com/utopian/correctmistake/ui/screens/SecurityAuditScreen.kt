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
fun SecurityAuditScreen(state: AuditStateHolder) {
    val report = state.securityAuditReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TOOL 05 — SECURITY AUDIT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Inspects imported project files for exposed tokens, insecure permissions, network cleartext, exported components, and signing/release security.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.runSecurityAudit() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Run Complete Security Audit")
                    }
                }
            }
        }

        if (report != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SoftGreenSurface), border = BorderStroke(1.dp, GreenAccent), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Security Score: ${report.securityScorePercent}% (${report.passedChecks}/${report.totalApplicableChecks} passed, ${report.untestedCount} untested)", fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        Text("Critical: ${report.criticalCount} • High: ${report.highCount} • Medium: ${report.mediumCount} • Low: ${report.lowCount}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(report.disclaimer, style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                }
            }
            items(report.items, key = { it.id }) { item ->
                val fg = when (item.state) {
                    ReadinessCheckState.PASSED -> DarkGreenPrimary
                    ReadinessCheckState.FAILED -> ErrorRed
                    ReadinessCheckState.UNTESTED -> WarningAmber
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.checkName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text("${item.state.label} • ${item.severity.label}", color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("Target: ${item.filePath}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(item.detail, style = MaterialTheme.typography.bodySmall)
                        Text("Fix: ${item.recommendedFix}", style = MaterialTheme.typography.labelSmall, color = DarkGreenPrimary)
                    }
                }
            }
        }
    }
}
