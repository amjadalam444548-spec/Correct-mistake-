package com.utopian.correctmistake

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.screens.*
import com.utopian.correctmistake.ui.theme.AppTheme
import com.utopian.correctmistake.ui.theme.DarkGreenPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                val scope = rememberCoroutineScope()
                val auditState = remember { AuditStateHolder(scope) }
                val activeScreen = auditState.activeScreen

                Scaffold(
                    topBar = {
                        Surface(color = DarkGreenPrimary, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text("Correct Mistake", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${auditState.selectedRepo.fullName} • $activeScreen",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = activeScreen == "Dashboard",
                                onClick = { auditState.navigateTo("Dashboard") },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "GitHubConnect",
                                onClick = { auditState.navigateTo("GitHubConnect") },
                                icon = { Icon(Icons.Default.Lock, contentDescription = "GitHub") },
                                label = { Text("GitHub") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "ProjectFileAnalysis" || activeScreen == "CodeAuditJudgment" || activeScreen == "SecurityAudit" || activeScreen == "UpdateAudit" || activeScreen == "ApplicationAudit",
                                onClick = { auditState.navigateTo("SecurityAudit") },
                                icon = { Icon(Icons.Default.Search, contentDescription = "Audits") },
                                label = { Text("Audits") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "CorrectMistakes" || activeScreen == "UpdateProject" || activeScreen == "PushToGitHub",
                                onClick = { auditState.navigateTo("CorrectMistakes") },
                                icon = { Icon(Icons.Default.Build, contentDescription = "Repair") },
                                label = { Text("Repair") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "ReleaseReadiness" || activeScreen == "VerifyGitHub" || activeScreen == "BuildAndroid" || activeScreen == "FinalVerification" || activeScreen == "SecretsManager",
                                onClick = { auditState.navigateTo("ReleaseReadiness") },
                                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Readiness") },
                                label = { Text("Ready") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (activeScreen) {
                            "Dashboard" -> DashboardScreen(auditState, onNavigate = { auditState.navigateTo(it) })
                            "GitHubConnect" -> GitHubConnectScreen(auditState)
                            "ProjectFileAnalysis" -> ProjectFileAnalysisScreen(auditState)
                            "CodeAuditJudgment" -> CodeAuditJudgmentScreen(auditState)
                            "CorrectMistakes" -> CorrectMistakesScreen(auditState)
                            "SecurityAudit" -> SecurityAuditScreen(auditState)
                            "UpdateAudit" -> UpdateAuditScreen(auditState)
                            "ApplicationAudit" -> ApplicationAuditScreen(auditState)
                            "ReleaseReadiness" -> ReleaseReadinessScreen(auditState)
                            "UpdateProject" -> UpdateProjectScreen(auditState)
                            "PushToGitHub" -> PushToGitHubScreen(auditState)
                            "VerifyGitHub" -> VerifyGitHubScreen(auditState)
                            "BuildAndroid" -> BuildAndroidScreen(auditState, onOpenSecretsManager = { auditState.navigateTo("SecretsManager") })
                            "FinalVerification" -> FinalVerificationScreen(auditState)
                            "SecretsManager" -> SecretsManagerScreen(auditState, onBackToVerify = { auditState.navigateTo("BuildAndroid") })
                            else -> DashboardScreen(auditState, onNavigate = { auditState.navigateTo(it) })
                        }
                    }
                }
            }
        }
    }
}
