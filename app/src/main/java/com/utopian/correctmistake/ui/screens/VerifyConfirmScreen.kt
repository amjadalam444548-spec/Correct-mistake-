package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.*
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun VerifyConfirmScreen(
    state: AuditStateHolder,
    onOpenSecretsManager: () -> Unit
) {
    val report = state.verificationReport
    val readiness = state.buildReadinessReport
    val wfRun = state.workflowRun
    val aiFail = state.buildFailureAnalysis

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
                    Text("APK / AAB Build Readiness Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text(
                        "Verifies Android project, Gradle wrapper, SDK/JDK compatibility, dependencies, App ID, signing secrets, and CI workflow before building.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    OutlinedButton(
                        onClick = onOpenSecretsManager,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.secretConfigReport?.signingReady == true) "Signing Secrets Ready (Manage)"
                            else "Configure GitHub Signing Secrets & Base64"
                        )
                    }
                    Button(
                        onClick = { state.runBuildReadinessCheck() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Run 9-Point Build Readiness Check")
                    }
                    if (readiness != null) {
                        val badgeColor = when (readiness.status) {
                            BuildReadinessStatus.READY -> DarkGreenPrimary
                            BuildReadinessStatus.PARTIAL -> WarningAmber
                            BuildReadinessStatus.NOT_READY -> ErrorRed
                        }
                        Text("Result: ${readiness.status.label} — ${readiness.summary}", color = badgeColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        readiness.checks.forEach { chk ->
                            Text(
                                "${if (chk.passed) "✓" else "✗"} ${chk.name}: ${chk.detail}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (chk.passed) SlateText else ErrorRed
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("GitHub Actions APK / AAB Build", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AndroidBuildType.entries.forEach { type ->
                            FilterChip(
                                selected = state.selectedBuildType == type,
                                onClick = { state.selectBuildType(type) },
                                label = { Text(type.label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { state.triggerGitHubActionsBuild(simulateFailure = false) },
                            enabled = state.fixesApplied,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Trigger CI Build")
                        }
                        OutlinedButton(
                            onClick = { state.triggerGitHubActionsBuild(simulateFailure = true) },
                            enabled = state.fixesApplied && state.aiLoopAttempt < state.maxAiLoopAttempts,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Test Fail Loop")
                        }
                    }
                    if (wfRun != null) {
                        LinearProgressIndicator(progress = { wfRun.progress }, modifier = Modifier.fillMaxWidth(), color = GreenAccent)
                        Text("Run ${wfRun.runId} • ${wfRun.status.label}: ${wfRun.currentStep}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        wfRun.artifactName?.let { art ->
                            Text("Artifact Ready: $art", style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary, fontWeight = FontWeight.Bold)
                            Text("Link: ${wfRun.artifactUrl}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                    }
                }
            }
        }

        if (aiFail != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, ErrorRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Build Failure -> AI Correction Loop (${aiFail.attempt}/${state.maxAiLoopAttempts})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ErrorRed)
                        Text("Failing Step: ${aiFail.failingStep}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(aiFail.logSnippet, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, color = ErrorRed)
                        Text(aiFail.explanation, style = MaterialTheme.typography.bodySmall, color = SlateText)
                        Text("Affected: ${aiFail.affectedFile}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Surface(color = Color.White, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("- ${aiFail.oldCode}\n+ ${aiFail.proposedCode}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = aiFail.approved, onCheckedChange = { state.updateAiLoopApproval(it) })
                            Text("Approve AI fix, push to branch & rebuild", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { state.applyAiLoopFixAndRebuild() },
                            enabled = aiFail.approved,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Apply AI Fix, Push & Trigger Rebuild")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tool 4: Verify & Confirm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text(
                        "Final SUCCESS requires all approved fixes applied, zero unresolved errors, GitHub files verified, CI workflow passed, and artifact confirmed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { state.runVerification(simulatePartial = false) },
                            enabled = state.fixesApplied,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Run Final Verification")
                        }
                        OutlinedButton(
                            onClick = { state.runVerification(simulatePartial = true) },
                            enabled = state.fixesApplied,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Test Partial")
                        }
                    }
                }
            }
        }

        if (report != null) {
            val statusBg = when (report.status) {
                VerificationStatus.SUCCESS -> SoftGreenSurface
                VerificationStatus.PARTIAL -> Color(0xFFFFFBEB)
                VerificationStatus.FAILED -> Color(0xFFFEF2F2)
                VerificationStatus.UNVERIFIED -> SlateBackground
            }
            val statusFg = when (report.status) {
                VerificationStatus.SUCCESS -> DarkGreenPrimary
                VerificationStatus.PARTIAL -> WarningAmber
                VerificationStatus.FAILED -> ErrorRed
                VerificationStatus.UNVERIFIED -> MutedText
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = statusBg),
                    border = BorderStroke(1.dp, statusFg),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Verification Status: ${report.status.label}", fontWeight = FontWeight.Bold, color = statusFg)
                        Text(report.notes, style = MaterialTheme.typography.bodySmall, color = SlateText)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Final Audit Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        MetricRow("Total Files Scanned", "${state.scannedFilesCount}")
                        MetricRow("Errors Found", "${state.mistakes.size}")
                        MetricRow("Errors Selected", "${state.mistakes.count { it.isSelected }}")
                        MetricRow("Errors Corrected", "${state.mistakes.count { it.isFixed }}")
                        MetricRow("Files Changed", "${report.filesChanged}")
                        MetricRow("Commit ID", report.commitId)
                        MetricRow("GitHub Push Status", report.pushStatus)
                        MetricRow("Artifact Verified", if (report.artifactVerified) "Yes" else "No")
                        MetricRow("Signing Verified", if (report.signingVerified) "Yes" else "Pending/N/A")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = SlateText)
    }
}
