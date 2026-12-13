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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun ProjectFileAnalysisScreen(state: AuditStateHolder) {
    val report = state.fileAnalysisReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STEP 01 — PROJECT FILE ANALYSIS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Repository: ${state.selectedRepo.fullName} (${state.selectedBranch})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = { state.runProjectFileAnalysis() },
                        enabled = state.isGitHubConnected && !state.isScanning,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isScanning) "Retrieving Files..." else "Retrieve & Analyze Project Files")
                    }
                    if (state.isScanning) {
                        LinearProgressIndicator(progress = { state.scanProgress }, modifier = Modifier.fillMaxWidth(), color = GreenAccent)
                        Text(state.currentScanningFile, style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                }
            }
        }

        if (report != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Retrieval & Analysis Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        InfoRow("Total files discovered", "${report.totalDiscovered}")
                        InfoRow("Files successfully downloaded", "${report.filesDownloaded}")
                        InfoRow("Files analyzed", "${report.filesAnalyzed}")
                        InfoRow("Missing files", "${report.missingFiles.size}")
                        InfoRow("Unsupported files", "${report.unsupportedFiles.size}")
                        InfoRow("File retrieval errors", "${report.retrievalErrors.size}")
                        if (report.retrievalErrors.isNotEmpty()) {
                            report.retrievalErrors.forEach { err ->
                                Text("• $err", color = ErrorRed, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Button(onClick = { state.navigateTo("CodeAuditJudgment") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Proceed to Step 02: Code Audit & Judgment")
                        }
                    }
                }
            }

            item {
                Text("Repository File Tree Viewer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(report.fileTree.take(40)) { path ->
                Surface(color = Color.White, border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(path, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = SlateText)
    }
}
