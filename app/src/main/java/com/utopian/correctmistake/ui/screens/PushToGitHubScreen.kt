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
fun PushToGitHubScreen(state: AuditStateHolder) {
    val push = state.gitHubPushReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STEP 05 — PUSH TO GITHUB", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Target: ${state.selectedRepo.fullName} (${state.selectedBranch})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = state.pushCommitMessage,
                        onValueChange = { state.updatePushCommitMessage(it) },
                        label = { Text("Commit Message") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = { state.pushApprovedChangesToGitHub() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Check Remote & Push Approved Changes")
                    }
                }
            }
        }

        if (push != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (push.conflictDetected) Color(0xFFFEF2F2) else SoftGreenSurface),
                    border = BorderStroke(1.dp, if (push.conflictDetected) ErrorRed else GreenAccent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Push Report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Repository: ${push.repoName}", style = MaterialTheme.typography.bodySmall)
                        Text("Branch: ${push.branchName}", style = MaterialTheme.typography.bodySmall)
                        Text("Commit Hash: ${push.commitHash}", style = MaterialTheme.typography.bodySmall)
                        Text("Changed Files: ${push.changedFileCount}", style = MaterialTheme.typography.bodySmall)
                        Text("Result: ${push.pushResult}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (!push.conflictDetected) {
                            Button(onClick = { state.navigateTo("VerifyGitHub") }, modifier = Modifier.fillMaxWidth()) {
                                Text("Proceed to Step 06: Verify GitHub")
                            }
                        }
                    }
                }
            }
        }
    }
}
