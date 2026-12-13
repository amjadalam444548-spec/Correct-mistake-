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
import com.utopian.correctmistake.model.ArtifactVerificationItem
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun FinalVerificationScreen(state: AuditStateHolder) {
    val report = state.finalBuildVerificationReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STEP 08 — FINAL BUILD VERIFICATION", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Verifies generated APK and AAB artifacts directly from GitHub Actions outputs.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.runFinalArtifactVerification() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Verify Generated APK & AAB Artifacts")
                    }
                }
            }
        }

        if (report != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (report.overallPassed) SoftGreenSurface else Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, if (report.overallPassed) GreenAccent else ErrorRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (report.overallPassed) "FINAL VERIFICATION: PASS" else "FINAL VERIFICATION: INCOMPLETE / FAILED", fontWeight = FontWeight.Bold, color = if (report.overallPassed) DarkGreenPrimary else ErrorRed)
                        Text(report.notes, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            report.apkResult?.let { item { ArtifactCard("APK Verification Result", it) } }
            report.aabResult?.let { item { ArtifactCard("AAB Verification Result", it) } }
        }
    }
}

@Composable
private fun ArtifactCard(title: String, item: ArtifactVerificationItem) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
            Text("Artifact: ${item.fileName}", style = MaterialTheme.typography.bodySmall)
            Text("Exists & Non-Empty: ${item.exists} (${item.sizeBytes} bytes)", style = MaterialTheme.typography.bodySmall)
            Text("Task Completed: ${item.taskCompleted}", style = MaterialTheme.typography.bodySmall)
            Text("Application ID Valid: ${item.applicationIdValid}", style = MaterialTheme.typography.bodySmall)
            Text("Signature Valid: ${item.signatureValid}", style = MaterialTheme.typography.bodySmall)
            item.downloadUrl?.let { Text("Download URL: $it", style = MaterialTheme.typography.labelSmall, color = DarkGreenPrimary) }
        }
    }
}
