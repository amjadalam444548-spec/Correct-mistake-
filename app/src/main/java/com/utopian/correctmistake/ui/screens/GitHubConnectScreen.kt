package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun GitHubConnectScreen(state: AuditStateHolder) {
    var tokenInput by remember { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }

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
                    Text("Stage 1: GitHub Connect", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text(
                        "Enter your GitHub Personal Access Token. Your account and accessible repositories are discovered automatically via the official GitHub API.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("GitHub Personal Access Token") },
                        visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { showToken = !showToken }) {
                                Text(if (showToken) "Hide" else "Show")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val toSend = tokenInput
                            tokenInput = ""
                            state.connectWithToken(toSend)
                        },
                        enabled = !state.isConnectingGitHub,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isConnectingGitHub) "Connecting..." else "Connect")
                    }
                    state.githubAuthError?.let { err ->
                        Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(err, color = ErrorRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }

        if (state.isGitHubConnected) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftGreenSurface),
                    border = BorderStroke(1.dp, GreenAccent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Authenticated Account: @${state.githubAccount}", fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        Text("Select target repository below to continue to Step 01: Project File Analysis.", style = MaterialTheme.typography.bodySmall, color = SlateText)
                        OutlinedButton(
                            onClick = { state.disconnectGitHub() },
                            border = BorderStroke(1.dp, ErrorRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Text("Disconnect GitHub")
                        }
                    }
                }
            }

            items(state.repositories, key = { it.id }) { repo ->
                val isSelected = repo.id == state.selectedRepo.id
                Surface(
                    onClick = { state.selectRepository(repo) },
                    color = if (isSelected) SoftGreenSurface else Color.White,
                    border = BorderStroke(1.dp, if (isSelected) GreenAccent else BorderColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(repo.fullName, fontWeight = FontWeight.Bold, color = SlateText)
                        Text("Branch: ${repo.defaultBranch} • ${repo.techStack}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                }
            }

            item {
                Button(
                    onClick = { state.navigateTo("ProjectFileAnalysis") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue to Step 01: Project File Analysis")
                }
            }
        }
    }
}
