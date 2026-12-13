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
fun CorrectMistakesScreen(state: AuditStateHolder) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STEP 03 — CORRECT MISTAKES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Create a backup before modifying any file. Only approved fixes are applied.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { state.createBackupSnapshot() }, enabled = !state.backupCreated, modifier = Modifier.weight(1f)) {
                            Text(if (state.backupCreated) "Backup: ${state.backupSnapshotId}" else "Create Backup")
                        }
                        OutlinedButton(onClick = { state.restoreBackup() }, enabled = state.backupCreated, modifier = Modifier.weight(1f)) {
                            Text("Restore Backup")
                        }
                    }
                }
            }
        }

        items(state.auditIssues, key = { it.id }) { issue ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, if (issue.isSelected) GreenAccent else BorderColor), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = issue.isSelected, onCheckedChange = { state.toggleAuditIssueSelection(issue.id) })
                        Column {
                            Text("${issue.id} • ${issue.location}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            Text(issue.description, style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                    }
                    Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("- ${issue.oldCode}", color = ErrorRed, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
                    }
                    Surface(color = SoftGreenSurface, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("+ ${issue.newCode}", color = DarkGreenPrimary, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { state.approveAndApplySelectedFixes() },
                            enabled = state.backupCreated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Approve & Apply")
                        }
                        OutlinedButton(onClick = { state.rejectAllChanges() }, modifier = Modifier.weight(1f)) {
                            Text("Reject Changes")
                        }
                    }
                    state.rescanStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary) }
                }
            }
        }
    }
}
