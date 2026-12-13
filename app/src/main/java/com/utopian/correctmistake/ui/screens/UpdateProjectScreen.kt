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
fun UpdateProjectScreen(state: AuditStateHolder) {
    val summary = state.projectUpdateSummary
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderColor), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STEP 04 — UPDATE PROJECT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text("Verifies applicationId (com.utopian.correctmistake), package name, and signing configuration are preserved before GitHub push.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Button(onClick = { state.prepareAndConfirmProjectUpdate() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Verify Preservation & Confirm Project Update")
                    }
                }
            }
        }

        if (summary != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SoftGreenSurface), border = BorderStroke(1.dp, GreenAccent), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Change Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        Text("✓ applicationId preserved: ${summary.applicationIdPreserved}", style = MaterialTheme.typography.bodySmall)
                        Text("✓ Package name preserved: ${summary.packageNamePreserved}", style = MaterialTheme.typography.bodySmall)
                        Text("✓ Signing config preserved: ${summary.signingConfigPreserved}", style = MaterialTheme.typography.bodySmall)
                        Text("Modified files: ${summary.modifiedFiles.size}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        summary.modifiedFiles.forEach { Text("• $it", style = MaterialTheme.typography.labelSmall) }
                        Text(summary.summaryText, style = MaterialTheme.typography.bodySmall, color = SlateText)
                        Button(onClick = { state.navigateTo("PushToGitHub") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Proceed to Step 05: Push to GitHub")
                        }
                    }
                }
            }
        }
    }
}
