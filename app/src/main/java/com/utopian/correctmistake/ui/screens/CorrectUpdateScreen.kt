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
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun CorrectUpdateScreen(
    state: AuditStateHolder,
    onGoToVerify: () -> Unit
) {
    val selected = state.mistakes.filter { it.isSelected }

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
                    Text("Tool 3: Correct & Update", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text(
                        "Mandatory Safety Guards: Snapshot backup required • Package ID & signing keys locked • Separate branch • No force-push.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    OutlinedButton(
                        onClick = { state.createBackupSnapshot() },
                        enabled = selected.isNotEmpty() && !state.backupCreated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.backupCreated) "Backup Snapshot Ready (${state.backupSnapshotId})"
                            else "1. Create Recoverable Backup Snapshot"
                        )
                    }
                    OutlinedTextField(
                        value = state.targetFixBranch,
                        onValueChange = { state.updateTargetBranch(it) },
                        label = { Text("Target Fix Branch (Non-Main)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        items(selected, key = { it.id }) { mistake ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${mistake.id} • ${mistake.filePath}:${mistake.line}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "- ${mistake.oldCode}",
                            color = ErrorRed,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Surface(color = SoftGreenSurface, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "+ ${mistake.newCode}",
                            color = DarkGreenPrimary,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp)
                        )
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.explicitApproval,
                            onCheckedChange = { state.updateExplicitApproval(it) }
                        )
                        Text(
                            "I explicitly approve applying only these ${selected.size} selected fixes and pushing to ${state.targetFixBranch}.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(
                        onClick = { state.applyApprovedFixes() },
                        enabled = selected.isNotEmpty() && state.backupCreated && state.explicitApproval && !state.fixesApplied,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.fixesApplied) "Committed & Re-scanned (${state.lastCommitId})" else "2. Apply, Re-scan, Commit & Push")
                    }
                    state.rescanStatus?.let { status ->
                        Text(status, style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        if (state.failedCorrections.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, ErrorRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Unresolved Errors (Not Marked Fixed)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ErrorRed)
                        state.failedCorrections.forEach { fail ->
                            Text("• ${fail.errorId} (${fail.filePath})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            Text("Reason: ${fail.reason}", style = MaterialTheme.typography.bodySmall, color = SlateText)
                            Text("Action: ${fail.requiredManualAction}", style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary)
                        }
                    }
                }
            }
        }

        state.gitHubUpdateReport?.let { ghReport ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftGreenSurface),
                    border = BorderStroke(1.dp, GreenAccent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("GitHub Update Verification Report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        Text("Branch: ${ghReport.branchName} • Commit: ${ghReport.remoteCommitId}", style = MaterialTheme.typography.bodySmall)
                        ghReport.verifiedFiles.forEach { path ->
                            Text("✓ Verified remote file matches approved fix: $path", style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = state.mergeToMainApproved,
                                onCheckedChange = { state.updateMergeToMainApproval(it) },
                                enabled = !ghReport.mergedToMain && state.failedCorrections.isEmpty()
                            )
                            Text("Explicitly confirm merging ${ghReport.branchName} into main", style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(
                            onClick = { state.mergeCorrectionBranchToMain() },
                            enabled = state.mergeToMainApproved && !ghReport.mergedToMain && state.failedCorrections.isEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (ghReport.mergedToMain) "Merged to main" else "Merge Approved Branch into main")
                        }
                        Button(onClick = onGoToVerify, modifier = Modifier.fillMaxWidth()) {
                            Text("Proceed to Tool 4: Verify & Build Readiness")
                        }
                    }
                }
            }
        }
    }
}
