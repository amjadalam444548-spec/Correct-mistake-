package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.ReadinessCheckState
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun ReleaseReadinessScreen(state: AuditStateHolder) {
    val report = state.releaseReadinessReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("FINAL RELEASE READINESS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Evaluates all 13 project, code, security, update, signing, APK, AAB, GitHub, and backup criteria before release.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.runFinalReleaseReadiness() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Analyze Final Release Readiness")
                    }
                }
            }
        }

        if (report != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SoftGreenSurface), border = BorderStroke(1.dp, GreenAccent), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Verified Readiness: ${report.readinessPercent}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        Text(report.summaryNote, style = MaterialTheme.typography.bodySmall, color = SlateText)
                    }
                }
            }

            item { Text("Target Readiness Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
            items(report.targetResults) { tgt ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tgt.targetName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            Text(tgt.statusLabel, color = if (tgt.ready) DarkGreenPrimary else WarningAmber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(tgt.detail, style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                }
            }

            item { Text("13-Point Evaluation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
            items(report.categories) { cat ->
                val fg = when (cat.state) {
                    ReadinessCheckState.PASSED -> DarkGreenPrimary
                    ReadinessCheckState.FAILED -> ErrorRed
                    ReadinessCheckState.UNTESTED -> WarningAmber
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${cat.index}. ${cat.name}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            Text(cat.detail, style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                        Text(cat.state.label, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (report.missingIssues.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)), border = BorderStroke(1.dp, WarningAmber), shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Some issues remain in your project. Would you like AI to prepare corrections for these issues?", fontWeight = FontWeight.Bold, color = SlateText, style = MaterialTheme.typography.bodyMedium)
                            report.missingIssues.forEach { iss ->
                                Text("• ${iss.id} (${iss.affectedFile}): ${iss.title}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text("  Why: ${iss.whyItMatters} | Fix: ${iss.recommendedCorrection}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { state.prepareAiFixesForMissingIssues() }, modifier = Modifier.weight(1f)) {
                                    Text("YES — PREPARE & FIX ISSUES")
                                }
                                OutlinedButton(onClick = { state.markReviewReportOnly() }, modifier = Modifier.weight(1f)) {
                                    Text("NO — REVIEW REPORT")
                                }
                            }
                        }
                    }
                }
            }

            if (report.aiFixesPrepared && !report.aiFixesApplied) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, GreenAccent), shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Proposed AI Corrections (Backup: ${state.backupSnapshotId})", fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                            report.missingIssues.filter { it.oldCode != null && it.newCode != null }.forEach { iss ->
                                Text(iss.affectedFile, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text("- ${iss.oldCode}\n+ ${iss.newCode}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, color = DarkGreenPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = state.aiReadinessApproval, onCheckedChange = { state.updateAiReadinessApproval(it) })
                                Text("Approve applying prepared corrections and re-running readiness checks", style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { state.approveAndApplyAiReadinessFixes() },
                                enabled = state.aiReadinessApproval,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Apply Approved Fixes & Recalculate")
                            }
                        }
                    }
                }
            }
        }
    }
}
