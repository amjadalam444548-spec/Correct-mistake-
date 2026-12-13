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
import com.utopian.correctmistake.model.AndroidBuildType
import com.utopian.correctmistake.model.BuildReadinessStatus
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun BuildAndroidScreen(state: AuditStateHolder, onOpenSecretsManager: () -> Unit) {
    val readiness = state.buildReadinessReport
    val run = state.workflowRun
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("STEP 07 — BUILD ANDROID", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    OutlinedButton(onClick = onOpenSecretsManager, modifier = Modifier.fillMaxWidth()) {
                        Text("Configure GitHub Signing Secrets & Base64")
                    }
                    Button(onClick = { state.runBuildReadinessCheck() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Run Pre-Build Verification")
                    }
                    readiness?.let { r ->
                        Text("Readiness: ${r.status.label} — ${r.summary}", color = if (r.status == BuildReadinessStatus.READY) DarkGreenPrimary else ErrorRed, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        r.checks.forEach { c -> Text("${if (c.passed) "✓" else "✗"} ${c.name}: ${c.detail}", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Build Target", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Button(onClick = { state.triggerAndroidBuildOnGitHub(AndroidBuildType.DEBUG_APK) }, modifier = Modifier.fillMaxWidth()) {
                        Text("A. Build DEBUG APK (assembleDebug)")
                    }
                    OutlinedButton(onClick = { state.triggerAndroidBuildOnGitHub(AndroidBuildType.RELEASE_APK) }, modifier = Modifier.fillMaxWidth()) {
                        Text("B. Build RELEASE APK (assembleRelease)")
                    }
                    OutlinedButton(onClick = { state.triggerAndroidBuildOnGitHub(AndroidBuildType.SIGNED_RELEASE_APK) }, modifier = Modifier.fillMaxWidth()) {
                        Text("C. Build SIGNED RELEASE APK")
                    }
                    OutlinedButton(onClick = { state.triggerAndroidBuildOnGitHub(AndroidBuildType.ANDROID_AAB) }, modifier = Modifier.fillMaxWidth()) {
                        Text("D. Build ANDROID APP BUNDLE (AAB)")
                    }
                }
            }
        }

        if (run != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Run #${run.runId} • ${run.status.label}", fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { run.progress }, modifier = Modifier.fillMaxWidth(), color = GreenAccent)
                        Text(run.currentStep, style = MaterialTheme.typography.bodySmall)
                        run.errorLog?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.labelSmall) }
                        OutlinedButton(onClick = { state.refreshLatestWorkflowRun() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Refresh GitHub Actions Status")
                        }
                    }
                }
            }
        }
    }
}
