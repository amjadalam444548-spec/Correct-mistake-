package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(appName: String, onOpenDetails: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = appName, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "GitHub Repository Code Auditor, Error Detector, Code Fixer, and APK/AAB Verification System.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onOpenDetails) {
            Text("Explore Workspace")
        }
    }
}
