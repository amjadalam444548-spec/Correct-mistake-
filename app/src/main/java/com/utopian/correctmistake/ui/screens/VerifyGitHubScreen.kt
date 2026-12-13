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
fun VerifyGitHubScreen(state: AuditStateHolder) {
    val verify = state.gitHubVerifyReport
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STEP 06 — VERIFY GITHUB", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Independently queries the remote GitHub branch and Actions status to confirm synchronization.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.verifyGitHubSynchronization() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Independently Verify Remote Repository")
                    }
                }
            }
        }

        if (verify != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (verify.verified) SoftGreenSurface else Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, if (verify.verified) GreenAccent else ErrorRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Remote Commit: ${verify.latestRemoteCommit}", style = MaterialTheme.typography.bodySmall)
                        Text("Local Commit: ${verify.localCommit}", style = MaterialTheme.typography.bodySmall)
                        Text("Files Synchronized: ${verify.fileSynchronized}", style = MaterialTheme.typography.bodySmall)
                        Text("Branch Synchronized: ${verify.branchSynchronized}", style = MaterialTheme.typography.bodySmall)
                        Text("GitHub Actions Status: ${verify.actionsStatus}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (verify.verified) {
                            Button(onClick = { state.navigateTo("BuildAndroid") }, modifier = Modifier.fillMaxWidth()) {
                                Text("Proceed to Step 07: Build APK / AAB")
                            }
                        }
                    }
                }
            }
        }
    }
}
