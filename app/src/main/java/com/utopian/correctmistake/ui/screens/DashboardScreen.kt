package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.StageStatus
import com.utopian.correctmistake.model.VerificationStatus
import com.utopian.correctmistake.model.WorkflowStage
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun DashboardScreen(
    state: AuditStateHolder,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Primary Tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CornerToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Lock,
                    title = "GitHub Connect",
                    description = if (state.isGitHubConnected) "@${state.githubAccount}" else "Token auth & repo discovery",
                    statusLabel = if (state.isGitHubConnected) "DONE" else "NOT STARTED",
                    statusDone = state.isGitHubConnected,
                    onClick = { onNavigate("GitHubConnect") }
                )
                CornerToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Search,
                    title = "Project File Analysis",
                    description = "${state.scannedFilesCount} files analyzed",
                    statusLabel = (state.stageStatuses[WorkflowStage.PROJECT_FILE_ANALYSIS] ?: StageStatus.NOT_STARTED).label,
                    statusDone = state.stageStatuses[WorkflowStage.PROJECT_FILE_ANALYSIS] == StageStatus.DONE,
                    onClick = { onNavigate("ProjectFileAnalysis") }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CornerToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Warning,
                    title = "Code Audit & Judgment",
                    description = "${state.auditIssues.size} issue(s) detected",
                    statusLabel = (state.stageStatuses[WorkflowStage.CODE_AUDIT_JUDGMENT] ?: StageStatus.NOT_STARTED).label,
                    statusDone = state.stageStatuses[WorkflowStage.CODE_AUDIT_JUDGMENT] == StageStatus.DONE,
                    onClick = { onNavigate("CodeAuditJudgment") }
                )
                CornerToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Build,
                    title = "Correct Mistakes",
                    description = if (state.backupCreated) "Backup ${state.backupSnapshotId}" else "Backup & apply fixes",
                    statusLabel = (state.stageStatuses[WorkflowStage.CORRECT_MISTAKES] ?: StageStatus.NOT_STARTED).label,
                    statusDone = state.stageStatuses[WorkflowStage.CORRECT_MISTAKES] == StageStatus.DONE,
                    onClick = { onNavigate("CorrectMistakes") }
                )
            }
        }

        item {
            Text("Additional System Tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
        }

        item {
            SystemToolCard(
                icon = Icons.Default.Lock,
                title = "Tool 05 — Security Audit",
                description = state.securityAuditReport?.let { "Score: ${it.securityScorePercent}% • ${it.criticalCount} critical, ${it.untestedCount} untested" } ?: "Check tokens, permissions, cleartext, signing & leaks",
                badge = state.securityAuditReport?.let { "${it.securityScorePercent}%" } ?: "READY",
                onClick = { onNavigate("SecurityAudit") }
            )
        }

        item {
            SystemToolCard(
                icon = Icons.Default.Refresh,
                title = "Tool 06 — Update Audit",
                description = state.updateAuditReport?.let { "${it.compatibilityPercent}% • ${it.updateReadinessStatus}" } ?: "Verify in-place APK/AAB upgrade & data preservation",
                badge = state.updateAuditReport?.let { "${it.compatibilityPercent}%" } ?: "READY",
                onClick = { onNavigate("UpdateAudit") }
            )
        }

        item {
            SystemToolCard(
                icon = Icons.Default.Info,
                title = "Tool 07 — Application Audit",
                description = state.applicationAuditReport?.let { "Working: ${it.workingCount} • Broken: ${it.brokenCount} • Untested: ${it.untestedCount}" } ?: "Audit screens, navigation, storage, offline & tests",
                badge = state.applicationAuditReport?.let { "${it.workingCount} OK" } ?: "READY",
                onClick = { onNavigate("ApplicationAudit") }
            )
        }

        item {
            Text("Final Analysis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
        }

        item {
            Card(
                onClick = { onNavigate("ReleaseReadiness") },
                colors = CardDefaults.cardColors(containerColor = SoftGreenSurface),
                border = BorderStroke(1.5.dp, GreenAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Star, contentDescription = "Final Release Readiness", tint = DarkGreenPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tool 08 — Final Release Readiness", fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        Text(
                            state.releaseReadinessReport?.let { "Verified Readiness: ${it.readinessPercent}% (${it.passedCount} passed, ${it.failedCount} failed, ${it.untestedCount} untested)" }
                                ?: "13-point analyzer for Debug APK, Release APK, Signed APK, AAB & Play readiness",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                }
            }
        }

        item {
            Text("Release & GitHub Delivery Pipeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(WorkflowStage.entries.filter { it.stepNumber >= 5 }) { stage ->
            val status = state.stageStatuses[stage] ?: StageStatus.NOT_STARTED
            val unlocked = state.isStageUnlocked(stage)
            Card(
                onClick = { if (unlocked) onNavigate(stage.screenName) },
                enabled = unlocked,
                colors = CardDefaults.cardColors(containerColor = if (unlocked) Color.White else SlateBackground),
                border = BorderStroke(1.dp, if (status == StageStatus.DONE) GreenAccent else BorderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${stage.stepNumber}. ${stage.title}", fontWeight = FontWeight.Bold, color = if (unlocked) SlateText else MutedText)
                        Text(if (unlocked) "Tap to open stage" else "Locked until previous stage is verified", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                    Text(status.label, color = if (status == StageStatus.DONE) DarkGreenPrimary else MutedText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            SystemToolCard(
                icon = Icons.Default.CheckCircle,
                title = "GitHub Signing Secrets & Base64 Manager",
                description = if (state.secretConfigReport?.signingReady == true) "4/4 Secrets & Workflow Ready" else "Configure APK/AAB Signing Secrets",
                badge = if (state.secretConfigReport?.signingReady == true) "READY" else "SETUP",
                onClick = { onNavigate("SecretsManager") }
            )
        }

        if (state.scanHistory.isNotEmpty()) {
            item {
                Text("Build & Audit History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(state.scanHistory) { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.repoName, fontWeight = FontWeight.SemiBold)
                            Text("${entry.branch} • ${entry.filesScanned} files • ${entry.errorsFixed}/${entry.errorsFound} fixed", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        }
                        Text(entry.status.label, color = if (entry.status == VerificationStatus.SUCCESS) DarkGreenPrimary else WarningAmber, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CornerToolCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    description: String,
    statusLabel: String,
    statusDone: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(166.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (statusDone) GreenAccent else BorderColor),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = DarkGreenPrimary)
                Surface(color = if (statusDone) SoftGreenSurface else SlateBackground, shape = RoundedCornerShape(8.dp)) {
                    Text(statusLabel, color = if (statusDone) DarkGreenPrimary else MutedText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(description, style = MaterialTheme.typography.labelSmall, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun SystemToolCard(
    icon: ImageVector,
    title: String,
    description: String,
    badge: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = title, tint = DarkGreenPrimary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MutedText)
            }
            Surface(color = SoftGreenSurface, shape = RoundedCornerShape(8.dp)) {
                Text(badge, color = DarkGreenPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
    }
}
