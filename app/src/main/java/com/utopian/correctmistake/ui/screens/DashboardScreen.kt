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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.VerificationStatus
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GitHub Connection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            color = if (state.isGitHubConnected) SoftGreenSurface else Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = if (state.isGitHubConnected) "Connected" else "Disconnected",
                                color = if (state.isGitHubConnected) DarkGreenPrimary else ErrorRed,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(state.backendStatus, style = MaterialTheme.typography.bodySmall, color = MutedText)
                    if (state.isGitHubConnected) {
                        Text("Account: ${state.githubAccount}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        OutlinedButton(
                            onClick = { state.disconnectGitHub() },
                            border = BorderStroke(1.dp, ErrorRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Text("Disconnect GitHub")
                        }
                    } else {
                        Button(onClick = { state.connectGitHub() }) {
                            Text("Connect GitHub via Backend OAuth")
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
                    Text("Repository Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    state.repositories.forEach { repo ->
                        val isCurrent = repo.id == state.selectedRepo.id
                        Surface(
                            onClick = { state.selectRepository(repo) },
                            color = if (isCurrent) SoftGreenSurface else SlateBackground,
                            border = BorderStroke(1.dp, if (isCurrent) GreenAccent else BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(repo.fullName, fontWeight = FontWeight.SemiBold, color = SlateText)
                                Text(
                                    "Branch: ${if (isCurrent) state.selectedBranch else repo.defaultBranch} • ${repo.techStack} • ${repo.totalFiles} files",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Four Maintenance Tools & Signing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ToolQuickCard(
                        title = "1. Check All Files",
                        subtitle = if (state.scanCompleted) "${state.scannedFilesCount} scanned" else "Inspect repo",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("CheckFiles") }
                    )
                    ToolQuickCard(
                        title = "2. Select Mistakes",
                        subtitle = "${state.mistakes.count { it.isSelected }}/${state.mistakes.size} selected",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("SelectMistakes") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ToolQuickCard(
                        title = "3. Correct & Update",
                        subtitle = if (state.fixesApplied) "Committed" else "Safe diff & patch",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("CorrectUpdate") }
                    )
                    ToolQuickCard(
                        title = "4. Verify & Build",
                        subtitle = state.verificationReport?.status?.label ?: "Pending check",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("VerifyConfirm") }
                    )
                }
                ToolQuickCard(
                    title = "5. GitHub Signing Secrets & Base64",
                    subtitle = if (state.secretConfigReport?.signingReady == true) "4/4 Secrets & Workflow Ready" else "Configure APK/AAB Signing",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate("SecretsManager") }
                )
            }
        }

        item {
            Text("Scan & Audit History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(state.scanHistory) { entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.repoName, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${entry.branch} • ${entry.filesScanned} files • ${entry.errorsFixed}/${entry.errorsFound} fixed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                        Text(entry.timestamp, style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                    Surface(
                        color = if (entry.status == VerificationStatus.SUCCESS) SoftGreenSurface else Color(0xFFFFFBEB),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            entry.status.label,
                            color = if (entry.status == VerificationStatus.SUCCESS) DarkGreenPrimary else WarningAmber,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolQuickCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
    }
}
