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
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
                var activeScreen by remember { mutableStateOf("Dashboard") }

                Scaffold(
                    topBar = {
                        Surface(color = DarkGreenPrimary, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text("Correct Mistake", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(auditState.selectedRepo.fullName, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = activeScreen == "Dashboard",
                                onClick = { activeScreen = "Dashboard" },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "CheckFiles",
                                onClick = { activeScreen = "CheckFiles" },
                                icon = { Icon(Icons.Default.Search, contentDescription = "Check") },
                                label = { Text("Scan") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "SelectMistakes",
                                onClick = { activeScreen = "SelectMistakes" },
                                icon = { Icon(Icons.Default.List, contentDescription = "Select") },
                                label = { Text("Select") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "CorrectUpdate",
                                onClick = { activeScreen = "CorrectUpdate" },
                                icon = { Icon(Icons.Default.Build, contentDescription = "Fix") },
                                label = { Text("Fix") }
                            )
                            NavigationBarItem(
                                selected = activeScreen == "VerifyConfirm" || activeScreen == "SecretsManager",
                                onClick = { activeScreen = "VerifyConfirm" },
                                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Verify") },
                                label = { Text("Verify") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (activeScreen) {
                            "Dashboard" -> DashboardScreen(auditState, onNavigate = { activeScreen = it })
                            "CheckFiles" -> CheckFilesScreen(auditState, onGoToSelectMistakes = { activeScreen = "SelectMistakes" })
                            "SelectMistakes" -> SelectMistakesScreen(auditState, onGoToCorrectUpdate = { activeScreen = "CorrectUpdate" })
                            "CorrectUpdate" -> CorrectUpdateScreen(auditState, onGoToVerify = { activeScreen = "VerifyConfirm" })
                            "VerifyConfirm" -> VerifyConfirmScreen(auditState, onOpenSecretsManager = { activeScreen = "SecretsManager" })
                            "SecretsManager" -> SecretsManagerScreen(auditState, onBackToVerify = { activeScreen = "VerifyConfirm" })
                        }
                    }
                }
            }
        }
    }
}
