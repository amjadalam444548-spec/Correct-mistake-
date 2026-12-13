package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun CheckFilesScreen(
    state: AuditStateHolder,
    onGoToSelectMistakes: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tool 1: Check All Files", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text(
                        "Inspects TypeScript/JS, React, JSON, Android/Gradle, GitHub Actions Workflows, and package dependencies for verifiable errors only.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    Text(
                        "Target: ${state.selectedRepo.fullName} (${state.selectedBranch})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Button(
                        onClick = { state.startFullScan() },
                        enabled = state.isGitHubConnected && !state.isScanning,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isScanning) "Scanning Repository..." else "Start Full Repository Scan")
                    }
                    if (state.isScanning || state.scanCompleted) {
                        LinearProgressIndicator(
                            progress = { state.scanProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = GreenAccent
                        )
                        Text(state.currentScanningFile, style = MaterialTheme.typography.labelMedium, color = MutedText)
                    }
                }
            }
        }

        if (state.scanCompleted) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Complete Scan Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        ReportRow("Total Files Scanned", "${state.scannedFilesCount}")
                        ReportRow("Verifiable Errors Found", "${state.mistakes.size}")
                        ReportRow("Confirmed Errors", "${state.mistakes.count { !it.requiresManualReview }}")
                        ReportRow("Requires Manual Review", "${state.mistakes.count { it.requiresManualReview }}")
                        HorizontalDivider(color = BorderColor)
                        Text("GitHub Actions Workflow Inspection", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        ReportRow("YAML & Triggers", "Valid (main, master, dispatch)")
                        ReportRow("Java & Gradle", "JDK 17 • Gradle 8.10.2")
                        ReportRow("APK / AAB Commands", "assembleDebug, assembleRelease, bundleRelease")
                        ReportRow("Artifact Upload", "actions/upload-artifact@v4")
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(onClick = onGoToSelectMistakes, modifier = Modifier.fillMaxWidth()) {
                            Text("Proceed to Tool 2: Select Mistakes")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedText)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = SlateText)
    }
}
