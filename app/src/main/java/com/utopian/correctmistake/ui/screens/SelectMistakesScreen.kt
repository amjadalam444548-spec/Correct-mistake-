package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.ErrorCategory
import com.utopian.correctmistake.model.Severity
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun SelectMistakesScreen(
    state: AuditStateHolder,
    onGoToCorrectUpdate: () -> Unit
) {
    val fileOptions = listOf("All Files") + state.mistakes.map { it.fileName }.distinct()
    val filtered = state.mistakes.filter { m ->
        (state.selectedFileFilter == "All Files" || m.fileName == state.selectedFileFilter) &&
            (state.selectedCategoryFilter == null || m.category == state.selectedCategoryFilter)
    }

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tool 2: Select Mistakes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                    Text(
                        "No files are selected or modified automatically. Choose the exact errors you want to fix.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { state.selectAllMistakes() }, modifier = Modifier.weight(1f)) {
                            Text("Select All")
                        }
                        OutlinedButton(onClick = { state.deselectAllMistakes() }, modifier = Modifier.weight(1f)) {
                            Text("Deselect All")
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        fileOptions.forEach { file ->
                            FilterChip(
                                selected = state.selectedFileFilter == file,
                                onClick = { state.updateFileFilter(file) },
                                label = { Text(file) }
                            )
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = state.selectedCategoryFilter == null,
                            onClick = { state.updateCategoryFilter(null) },
                            label = { Text("All Categories") }
                        )
                        ErrorCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = state.selectedCategoryFilter == cat,
                                onClick = { state.updateCategoryFilter(cat) },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (state.scanCompleted) "No mistakes match the active filters." else "Run Tool 1 (Check All Files) first to detect errors.",
                        modifier = Modifier.padding(16.dp),
                        color = MutedText
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { mistake ->
            val sevColor = when (mistake.severity) {
                Severity.CRITICAL -> ErrorRed
                Severity.HIGH -> WarningAmber
                Severity.MEDIUM -> DarkGreenPrimary
                Severity.LOW -> MutedText
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, if (mistake.isSelected) GreenAccent else BorderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = mistake.isSelected,
                        onCheckedChange = { state.toggleMistake(mistake.id) }
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(mistake.id, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Surface(color = sevColor.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    mistake.severity.label,
                                    color = sevColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(mistake.category.label, style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                        Text("${mistake.filePath}:${mistake.line}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(mistake.description, style = MaterialTheme.typography.bodySmall)
                        Text("Suggested: ${mistake.suggestedFix}", style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary)
                        Text(
                            if (mistake.requiresManualReview) "Status: Requires Manual Review" else "Status: Confirmed Error",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mistake.requiresManualReview) WarningAmber else GreenAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (state.mistakes.any { it.isSelected }) {
            item {
                Button(onClick = onGoToCorrectUpdate, modifier = Modifier.fillMaxWidth()) {
                    Text("Review ${state.mistakes.count { it.isSelected }} Selected in Tool 3")
                }
            }
        }
    }
}
