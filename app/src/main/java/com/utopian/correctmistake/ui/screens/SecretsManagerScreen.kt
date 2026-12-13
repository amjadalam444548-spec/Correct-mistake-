package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.utopian.correctmistake.model.SecretStatus
import com.utopian.correctmistake.state.AuditStateHolder
import com.utopian.correctmistake.ui.theme.*

@Composable
fun SecretsManagerScreen(
    state: AuditStateHolder,
    onBackToVerify: () -> Unit
) {
    val report = state.secretConfigReport
    var storePassInput by remember { mutableStateOf("") }
    var aliasInput by remember { mutableStateOf("") }
    var keyPassInput by remember { mutableStateOf("") }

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
                    Text(
                        "GitHub Signing Secrets & Base64 Manager",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenPrimary
                    )
                    Text(
                        "Privacy Policy: Plaintext passwords, private keys, and Base64 keystore data are processed server-side only, encrypted with GitHub's Public Key API, and never logged, stored in source files, or revealed in UI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    Button(
                        onClick = { state.inspectSigningSecretsAndWorkflow() },
                        enabled = state.isGitHubConnected,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("1. Inspect Workflow & Required Secrets")
                    }
                }
            }
        }

        if (report != null) {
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
                            Text("Secret Configuration Report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(
                                color = if (report.signingReady) SoftGreenSurface else Color(0xFFFFFBEB),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (report.signingReady) "SIGNING READY" else "ACTION NEEDED",
                                    color = if (report.signingReady) DarkGreenPrimary else WarningAmber,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text("Target Repo: ${report.repoName}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        report.secrets.forEach { sec ->
                            val fg = when (sec.status) {
                                SecretStatus.CONFIGURED -> DarkGreenPrimary
                                SecretStatus.MISSING -> WarningAmber
                                SecretStatus.FAILED -> ErrorRed
                                SecretStatus.NEEDS_USER_ACTION -> WarningAmber
                            }
                            Surface(
                                color = SlateBackground,
                                border = BorderStroke(1.dp, BorderColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(sec.name, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        Text(sec.status.label, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(sec.purpose, style = MaterialTheme.typography.labelSmall, color = MutedText)
                                    sec.dateConfigured?.let {
                                        Text("Configured: $it • Verified: ${if (sec.verified) "Yes" else "No"}", style = MaterialTheme.typography.labelSmall, color = DarkGreenPrimary)
                                    }
                                }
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
                        Text("2. Authorize Keystore & Backend Base64 Upload", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        OutlinedButton(
                            onClick = { state.selectAuthorizedKeystore("release-upload-keystore.jks") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(state.authorizedKeystoreFileName?.let { "Selected Keystore: $it" } ?: "Select Authorized Release Keystore (.jks)")
                        }
                        OutlinedTextField(
                            value = storePassInput,
                            onValueChange = {
                                storePassInput = it
                                state.updateSigningInputsProvided(it.isNotBlank(), aliasInput.isNotBlank(), keyPassInput.isNotBlank())
                            },
                            label = { Text("Keystore Password (masked, backend-only)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = aliasInput,
                            onValueChange = {
                                aliasInput = it
                                state.updateSigningInputsProvided(storePassInput.isNotBlank(), it.isNotBlank(), keyPassInput.isNotBlank())
                            },
                            label = { Text("Key Alias (masked, backend-only)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = keyPassInput,
                            onValueChange = {
                                keyPassInput = it
                                state.updateSigningInputsProvided(storePassInput.isNotBlank(), aliasInput.isNotBlank(), it.isNotBlank())
                            },
                            label = { Text("Key Password (masked, backend-only)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = state.secretUploadApproval, onCheckedChange = { state.updateSecretUploadApproval(it) })
                            Text(
                                "I authorize configuring ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, and ANDROID_KEY_PASSWORD on ${report.repoName} for Signed APK/AAB builds.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = state.overwriteExistingApproval, onCheckedChange = { state.updateOverwriteExistingApproval(it) })
                            Text(
                                "Allow replacing existing release-signing secrets (optional).",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = {
                                state.configureGitHubSecretsOnBackend()
                                storePassInput = ""
                                aliasInput = ""
                                keyPassInput = ""
                            },
                            enabled = state.secretUploadApproval && state.authorizedKeystoreFileName != null && state.keystorePasswordProvided && state.keyAliasProvided && state.keyPasswordProvided && !state.isConfiguringSecrets,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (state.isConfiguringSecrets) "Encrypting & Uploading via GitHub API..." else "Generate Base64 & Configure GitHub Secrets")
                        }
                        state.secretBackupReceipt?.let { receipt ->
                            Surface(color = SoftGreenSurface, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(receipt, style = MaterialTheme.typography.bodySmall, color = DarkGreenPrimary, modifier = Modifier.padding(10.dp))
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("3. Workflow Signing Security Audit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkGreenPrimary)
                        val wf = report.workflowAudit
                        Text("File: ${wf.workflowPath}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Text("${if (wf.decodesInTempEnv) "✓" else "✗"} Decodes Base64 keystore only in temp runner", style = MaterialTheme.typography.bodySmall)
                        Text("${if (wf.cleansUpTempFiles) "✓" else "✗"} Deletes temporary signing files after build", style = MaterialTheme.typography.bodySmall)
                        Text("${if (wf.noSecretPrinting) "✓" else "✗"} Never prints secret values", style = MaterialTheme.typography.bodySmall)
                        Text("${if (wf.noKeystoreArtifactUpload) "✓" else "✗"} Does not upload keystore as artifact", style = MaterialTheme.typography.bodySmall)
                        wf.proposedMinimalPatch?.takeIf { !wf.patchApplied }?.let { patch ->
                            Surface(color = SoftGreenSurface, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(patch, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
                            }
                            Button(onClick = { state.approveAndPatchWorkflowForSigning() }, modifier = Modifier.fillMaxWidth()) {
                                Text("Approve & Apply Minimal Workflow Signing Patch")
                            }
                        }
                        OutlinedButton(onClick = onBackToVerify, modifier = Modifier.fillMaxWidth()) {
                            Text("Return to Verify & Build Readiness")
                        }
                    }
                }
            }
        }
    }
}
