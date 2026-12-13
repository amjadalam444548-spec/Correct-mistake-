package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.AuditSeverity
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun CodeAuditJudgmentScreen(state: AuditStateHolder) {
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
                    Text("STEP 02 — CODE AUDIT & JUDGMENT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Inspects downloaded repository files for verifiable syntax, Gradle, Android config, workflow, and lint issues.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.runCodeAuditAndJudgment() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Run Code Audit & Judgment")
                    }
                }
            }
        }

        if (state.auditIssues.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SoftGreenSurface), border = BorderStroke(1.dp, GreenAccent), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No verifiable issues detected in analyzed files (or audit not yet run).", style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary)
                        Button(onClick = { state.navigateTo("CorrectMistakes") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Continue to Step 03: Correct Mistakes")
                        }
                    }
                }
            }
        } else {
            items(state.auditIssues, key = { it.id }) { issue ->
                val sevColor = when (issue.severity) {
                    AuditSeverity.CRITICAL -> ErrorRed
                    AuditSeverity.HIGH, AuditSeverity.WARNING -> WarningAmber
                    AuditSeverity.MEDIUM -> DarkGreenPrimary
                    AuditSeverity.LOW -> MutedText
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("1. ${issue.fileName}", fontWeight = FontWeight.Bold)
                            Text("4. ${issue.severity.label}", color = sevColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("2. Location: ${issue.location}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text("3. Error: ${issue.description}", style = MaterialTheme.typography.bodySmall)
                        Text("5. Why: ${issue.whyItOccurs}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        Text("6. Recommended: ${issue.recommendedCorrection}", style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary)
                        Text("7. Expected Result: ${issue.expectedResult}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Button(onClick = { state.navigateTo("CorrectMistakes") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Proceed to Step 03: Correct Mistakes")
                }
            }
        }
    }
}
