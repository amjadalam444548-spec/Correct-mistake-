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
import com.utopian.correctmistake.model.FeatureAuditStatus
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun ApplicationAuditScreen(state: AuditStateHolder) {
    val report = state.applicationAuditReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TOOL 07 — APPLICATION AUDIT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Evaluates navigation, screens, forms, GitHub API operations, offline persistence, backup/restore, and runtime test coverage.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.runApplicationAudit() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Run Application Audit")
                    }
                }
            }
        }

        if (report != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SoftGreenSurface), border = BorderStroke(1.dp, GreenAccent), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Working: ${report.workingCount} • Broken: ${report.brokenCount} • Incomplete: ${report.incompleteCount} • Untested: ${report.untestedCount}", fontWeight = FontWeight.Bold, color = DarkGreenPrimary, style = MaterialTheme.typography.bodySmall)
                        Text(report.runtimeVerificationNote, style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                }
            }
            items(report.items) { item ->
                val fg = when (item.status) {
                    FeatureAuditStatus.WORKING -> DarkGreenPrimary
                    FeatureAuditStatus.BROKEN -> ErrorRed
                    FeatureAuditStatus.INCOMPLETE -> WarningAmber
                    FeatureAuditStatus.UNTESTED -> MutedText
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.area, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(item.status.label, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                }
            }
        }
    }
}
