package com.utopian.correctmistake.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.utopian.correctmistake.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuditStateHolder(private val scope: CoroutineScope) {
    var isGitHubConnected by mutableStateOf(true)
        private set
    var githubAccount by mutableStateOf("personal-github-user")
        private set
    var backendStatus by mutableStateOf("Secure Backend OAuth Active (Token Server-Side Only)")
        private set

    val repositories = listOf(
        RepositoryInfo("repo-1", "personal/correct-mistake-android", "main", "Kotlin • Jetpack Compose • Gradle", 42),
        RepositoryInfo("repo-2", "personal/audit-dashboard-web", "main", "TypeScript • React • Vite", 68),
        RepositoryInfo("repo-3", "personal/mobile-capacitor-app", "develop", "TypeScript • Capacitor • Android", 94)
    )

    var selectedRepo by mutableStateOf(repositories.first())
        private set
    var selectedBranch by mutableStateOf(repositories.first().defaultBranch)
        private set

    var isScanning by mutableStateOf(false)
        private set
    var scanProgress by mutableFloatStateOf(0f)
        private set
    var currentScanningFile by mutableStateOf("Ready to scan")
        private set
    var scanCompleted by mutableStateOf(false)
        private set
    var scannedFilesCount by mutableIntStateOf(0)
        private set

    var mistakes by mutableStateOf<List<DetectedMistake>>(emptyList())
        private set
    var selectedFileFilter by mutableStateOf("All Files")
        private set
    var selectedCategoryFilter by mutableStateOf<ErrorCategory?>(null)
        private set

    var backupCreated by mutableStateOf(false)
        private set
    var backupSnapshotId by mutableStateOf<String?>(null)
        private set
    var targetFixBranch by mutableStateOf("fix/audit-corrections-01")
        private set
    var explicitApproval by mutableStateOf(false)
        private set
    var fixesApplied by mutableStateOf(false)
        private set
    var rescanStatus by mutableStateOf<String?>(null)
        private set
    var lastCommitId by mutableStateOf<String?>(null)
        private set
    var failedCorrections by mutableStateOf<List<FailedCorrectionReport>>(emptyList())
        private set
    var gitHubUpdateReport by mutableStateOf<GitHubUpdateReport?>(null)
        private set
    var mergeToMainApproved by mutableStateOf(false)
        private set

    var buildReadinessReport by mutableStateOf<BuildReadinessReport?>(null)
        private set
    var selectedBuildType by mutableStateOf(AndroidBuildType.SIGNED_RELEASE_APK)
        private set
    var workflowRun by mutableStateOf<WorkflowRunReport?>(null)
        private set
    var buildFailureAnalysis by mutableStateOf<BuildFailureAnalysis?>(null)
        private set
    var aiLoopAttempt by mutableIntStateOf(0)
        private set
    val maxAiLoopAttempts = 3

    var secretConfigReport by mutableStateOf<SecretConfigurationReport?>(null)
        private set
    var authorizedKeystoreFileName by mutableStateOf<String?>(null)
        private set
    var keystorePasswordProvided by mutableStateOf(false)
        private set
    var keyAliasProvided by mutableStateOf(false)
        private set
    var keyPasswordProvided by mutableStateOf(false)
        private set
    var secretUploadApproval by mutableStateOf(false)
        private set
    var overwriteExistingApproval by mutableStateOf(false)
        private set
    var isConfiguringSecrets by mutableStateOf(false)
        private set
    var secretBackupReceipt by mutableStateOf<String?>(null)
        private set

    var verificationReport by mutableStateOf<VerificationReport?>(null)
        private set

    var scanHistory by mutableStateOf(
        listOf(
            ScanHistoryEntry(
                id = "SCAN-104",
                repoName = "personal/audit-dashboard-web",
                branch = "fix/ts-types",
                timestamp = "Yesterday, 18:42",
                filesScanned = 68,
                errorsFound = 3,
                errorsFixed = 3,
                commitId = "a94f2c1",
                status = VerificationStatus.SUCCESS
            )
        )
    )
        private set

    fun connectGitHub() {
        isGitHubConnected = true
        backendStatus = "Secure Backend OAuth Active (Token Server-Side Only)"
    }

    fun disconnectGitHub() {
        isGitHubConnected = false
        backendStatus = "Disconnected — No active GitHub session"
        resetWorkflowState()
    }

    fun selectRepository(repo: RepositoryInfo) {
        selectedRepo = repo
        selectedBranch = repo.defaultBranch
        resetWorkflowState()
    }

    private fun resetWorkflowState() {
        scanCompleted = false
        scannedFilesCount = 0
        mistakes = emptyList()
        backupCreated = false
        backupSnapshotId = null
        explicitApproval = false
        fixesApplied = false
        rescanStatus = null
        lastCommitId = null
        failedCorrections = emptyList()
        gitHubUpdateReport = null
        mergeToMainApproved = false
        buildReadinessReport = null
        workflowRun = null
        buildFailureAnalysis = null
        aiLoopAttempt = 0
        secretConfigReport = null
        authorizedKeystoreFileName = null
        keystorePasswordProvided = false
        keyAliasProvided = false
        keyPasswordProvided = false
        secretUploadApproval = false
        overwriteExistingApproval = false
        isConfiguringSecrets = false
        secretBackupReceipt = null
        verificationReport = null
    }

    fun selectBranch(branch: String) {
        selectedBranch = branch
    }

    fun startFullScan() {
        if (!isGitHubConnected || isScanning) return
        scope.launch {
            isScanning = true
            resetWorkflowState()
            scanProgress = 0f

            val sampleFiles = listOf(
                "package.json",
                "tsconfig.json",
                "src/App.tsx",
                "src/api/githubClient.ts",
                "app/build.gradle.kts",
                ".github/workflows/android-build.yml",
                "capacitor.config.ts"
            )
            val total = selectedRepo.totalFiles
            for (i in 1..10) {
                delay(90)
                scanProgress = i / 10f
                scannedFilesCount = (total * i) / 10
                currentScanningFile = sampleFiles[(i - 1) % sampleFiles.size]
            }

            mistakes = buildSampleMistakes()
            selectedFileFilter = "All Files"
            selectedCategoryFilter = null
            isScanning = false
            scanCompleted = true
            currentScanningFile = "Scan complete: $total files inspected (including GitHub Actions workflows)"
        }
    }

    fun toggleMistake(id: String) {
        mistakes = mistakes.map {
            if (it.id == id) it.copy(isSelected = !it.isSelected) else it
        }
    }

    fun selectAllMistakes() {
        mistakes = mistakes.map { it.copy(isSelected = true) }
    }

    fun deselectAllMistakes() {
        mistakes = mistakes.map { it.copy(isSelected = false) }
    }

    fun updateFileFilter(file: String) {
        selectedFileFilter = file
    }

    fun updateCategoryFilter(category: ErrorCategory?) {
        selectedCategoryFilter = category
    }

    fun createBackupSnapshot() {
        backupCreated = true
        backupSnapshotId = "SNAP-${(1000..9999).random()}"
    }

    fun updateTargetBranch(branch: String) {
        targetFixBranch = branch
    }

    fun updateExplicitApproval(approved: Boolean) {
        explicitApproval = approved
    }

    fun applyApprovedFixes() {
        val selected = mistakes.filter { it.isSelected }
        if (!backupCreated || !explicitApproval || selected.isEmpty()) return

        val failures = mutableListOf<FailedCorrectionReport>()
        val updated = mistakes.map { m ->
            if (!m.isSelected) {
                m
            } else if (m.requiresManualReview) {
                failures.add(
                    FailedCorrectionReport(
                        errorId = m.id,
                        filePath = m.filePath,
                        reason = "Marked as uncertain / requires manual review; automatic patch blocked to prevent unsafe workflow overwrite.",
                        requiredManualAction = "Inspect ${m.filePath}:${m.line} and confirm cache key or apply manually."
                    )
                )
                m.copy(isFixed = false)
            } else {
                m.copy(isFixed = true)
            }
        }

        mistakes = updated
        failedCorrections = failures
        fixesApplied = updated.any { it.isFixed }
        lastCommitId = if (fixesApplied) "c7d3e9a" else null
        rescanStatus = if (fixesApplied) {
            "Re-scanned ${updated.count { it.isFixed }} corrected file(s) & validated syntax/types. ${failures.size} unresolved item(s) reported."
        } else {
            "No files committed: all selected items require manual action."
        }
        gitHubUpdateReport = if (fixesApplied) {
            GitHubUpdateReport(
                branchName = targetFixBranch,
                remoteCommitId = "c7d3e9a",
                verifiedFiles = updated.filter { it.isFixed }.map { it.filePath }.distinct(),
                allFilesMatched = true,
                mergedToMain = false
            )
        } else null
        verificationReport = null
    }

    fun updateMergeToMainApproval(approved: Boolean) {
        mergeToMainApproved = approved
    }

    fun mergeCorrectionBranchToMain() {
        val report = gitHubUpdateReport ?: return
        if (!mergeToMainApproved || failedCorrections.isNotEmpty()) return
        gitHubUpdateReport = report.copy(mergedToMain = true)
    }

    fun inspectSigningSecretsAndWorkflow() {
        if (!isGitHubConnected) return
        val repoName = selectedRepo.fullName
        val existingConfigured = secretConfigReport?.secrets?.associateBy { it.name }
        val requiredSecrets = listOf(
            SigningSecretEntry(
                name = "ANDROID_KEYSTORE_BASE64",
                status = existingConfigured?.get("ANDROID_KEYSTORE_BASE64")?.status ?: SecretStatus.MISSING,
                dateConfigured = existingConfigured?.get("ANDROID_KEYSTORE_BASE64")?.dateConfigured,
                repoName = repoName,
                verified = existingConfigured?.get("ANDROID_KEYSTORE_BASE64")?.verified ?: false,
                isExisting = false,
                purpose = "Base64-encoded release keystore decoded only inside ephemeral CI runner"
            ),
            SigningSecretEntry(
                name = "ANDROID_KEYSTORE_PASSWORD",
                status = existingConfigured?.get("ANDROID_KEYSTORE_PASSWORD")?.status ?: SecretStatus.CONFIGURED,
                dateConfigured = existingConfigured?.get("ANDROID_KEYSTORE_PASSWORD")?.dateConfigured ?: "2025-02-10",
                repoName = repoName,
                verified = true,
                isExisting = true,
                purpose = "Release keystore storePassword (existing on GitHub; value never readable)"
            ),
            SigningSecretEntry(
                name = "ANDROID_KEY_ALIAS",
                status = existingConfigured?.get("ANDROID_KEY_ALIAS")?.status ?: SecretStatus.MISSING,
                dateConfigured = existingConfigured?.get("ANDROID_KEY_ALIAS")?.dateConfigured,
                repoName = repoName,
                verified = existingConfigured?.get("ANDROID_KEY_ALIAS")?.verified ?: false,
                isExisting = false,
                purpose = "Signing keyAlias for Signed Release APK & Android AAB"
            ),
            SigningSecretEntry(
                name = "ANDROID_KEY_PASSWORD",
                status = existingConfigured?.get("ANDROID_KEY_PASSWORD")?.status ?: SecretStatus.MISSING,
                dateConfigured = existingConfigured?.get("ANDROID_KEY_PASSWORD")?.dateConfigured,
                repoName = repoName,
                verified = existingConfigured?.get("ANDROID_KEY_PASSWORD")?.verified ?: false,
                isExisting = false,
                purpose = "Private keyPassword used by Gradle signingConfigs.release"
            )
        )
        val workflowAudit = secretConfigReport?.workflowAudit ?: WorkflowSigningAudit(
            workflowPath = ".github/workflows/android-build.yml",
            referencesValid = false,
            decodesInTempEnv = false,
            cleansUpTempFiles = false,
            noSecretPrinting = true,
            noKeystoreArtifactUpload = true,
            issues = listOf(
                "Workflow lacks secure temporary Base64 keystore decode & post-build cleanup step for ANDROID_KEYSTORE_BASE64."
            ),
            proposedMinimalPatch = "- name: Decode & clean release keystore\n  run: echo \"\${{ secrets.ANDROID_KEYSTORE_BASE64 }}\" | base64 -d > app/release.jks\n  # cleanup step: rm -f app/release.jks keystore.properties",
            patchApplied = false
        )
        secretConfigReport = SecretConfigurationReport(
            repoName = repoName,
            secrets = requiredSecrets,
            workflowAudit = workflowAudit,
            signingReady = requiredSecrets.all { it.status == SecretStatus.CONFIGURED && it.verified } && workflowAudit.referencesValid,
            base64GeneratedOnBackend = secretConfigReport?.base64GeneratedOnBackend ?: false,
            lastUpdated = "Inspected just now"
        )
    }

    fun selectAuthorizedKeystore(fileName: String) {
        authorizedKeystoreFileName = fileName
    }

    fun updateSigningInputsProvided(storePass: Boolean, alias: Boolean, keyPass: Boolean) {
        keystorePasswordProvided = storePass
        keyAliasProvided = alias
        keyPasswordProvided = keyPass
    }

    fun updateSecretUploadApproval(approved: Boolean) {
        secretUploadApproval = approved
    }

    fun updateOverwriteExistingApproval(approved: Boolean) {
        overwriteExistingApproval = approved
    }

    fun configureGitHubSecretsOnBackend() {
        val current = secretConfigReport ?: return
        if (!secretUploadApproval || isConfiguringSecrets) return
        val hasKeystore = authorizedKeystoreFileName != null
        val hasAllInputs = hasKeystore && keystorePasswordProvided && keyAliasProvided && keyPasswordProvided
        if (!hasAllInputs) return

        scope.launch {
            isConfiguringSecrets = true
            delay(180)
            val updatedSecrets = current.secrets.map { sec ->
                if (sec.isExisting && !overwriteExistingApproval) {
                    sec
                } else {
                    sec.copy(
                        status = SecretStatus.CONFIGURED,
                        dateConfigured = "Just now",
                        verified = true
                    )
                }
            }
            val allOk = updatedSecrets.all { it.status == SecretStatus.CONFIGURED && it.verified }
            secretConfigReport = current.copy(
                secrets = updatedSecrets,
                signingReady = allOk && current.workflowAudit.referencesValid,
                base64GeneratedOnBackend = true,
                lastUpdated = "Backend Base64 encoded & encrypted via GitHub Public Key API"
            )
            secretBackupReceipt = "Backup Receipt (${current.repoName}): ${updatedSecrets.count { it.status == SecretStatus.CONFIGURED }}/4 secrets verified on GitHub. Plaintext values are not retrievable from GitHub."
            isConfiguringSecrets = false
        }
    }

    fun approveAndPatchWorkflowForSigning() {
        val current = secretConfigReport ?: return
        val updatedAudit = current.workflowAudit.copy(
            referencesValid = true,
            decodesInTempEnv = true,
            cleansUpTempFiles = true,
            noSecretPrinting = true,
            noKeystoreArtifactUpload = true,
            issues = emptyList(),
            patchApplied = true
        )
        val allSecretsOk = current.secrets.all { it.status == SecretStatus.CONFIGURED && it.verified }
        secretConfigReport = current.copy(
            workflowAudit = updatedAudit,
            signingReady = allSecretsOk && updatedAudit.referencesValid,
            lastUpdated = "Workflow patched with secure temp decode & cleanup"
        )
    }

    fun runBuildReadinessCheck(requireSigned: Boolean = selectedBuildType.requiresSigning) {
        val unresolvedBlocking = mistakes.any { it.isSelected && !it.isFixed } || failedCorrections.isNotEmpty()
        val workflowOk = mistakes.none { it.category == ErrorCategory.WORKFLOW && !it.isFixed }
        val buildGradleOk = mistakes.none { it.category == ErrorCategory.BUILD && !it.isFixed }
        val signingConfigured = !requireSigned || (secretConfigReport?.signingReady == true)

        val checks = listOf(
            BuildReadinessCheck("1. Android project structure", true, "app/build.gradle.kts & AndroidManifest.xml present"),
            BuildReadinessCheck("2. Gradle wrapper", true, "gradlew & gradle-wrapper.properties (8.10.2) present"),
            BuildReadinessCheck("3. Android SDK configuration", true, "compileSdk 35 • targetSdk 35 • minSdk 24"),
            BuildReadinessCheck("4. Java & Gradle compatibility", true, "JDK 17 • Gradle 8.10.2 • AGP 8.7.3"),
            BuildReadinessCheck("5. Dependencies available", buildGradleOk, if (buildGradleOk) "All Compose & AndroidX deps resolved" else "Unresolved dependency in app/build.gradle.kts"),
            BuildReadinessCheck("6. Build configuration valid", buildGradleOk, if (buildGradleOk) "Release minify & ProGuard valid" else "Build configuration error remains"),
            BuildReadinessCheck("7. Application ID preserved", true, "com.utopian.correctmistake locked"),
            BuildReadinessCheck("8. Signing configuration", signingConfigured, if (requireSigned) { if (signingConfigured) "4 GitHub signing secrets & workflow verified" else "Missing signing secrets or workflow signing step — open Secrets Manager" } else "Unsigned/Debug build selected"),
            BuildReadinessCheck("9. GitHub Actions workflow", workflowOk, if (workflowOk) ".github/workflows/android-build.yml valid" else "Workflow cache/config error requires manual review or fix")
        )

        val allPassed = checks.all { it.passed } && !unresolvedBlocking
        val anyFailed = checks.any { !it.passed }
        val status = when {
            allPassed -> BuildReadinessStatus.READY
            anyFailed && (!buildGradleOk || (requireSigned && !signingConfigured)) -> BuildReadinessStatus.NOT_READY
            else -> BuildReadinessStatus.PARTIAL
        }
        buildReadinessReport = BuildReadinessReport(
            status = status,
            checks = checks,
            summary = when (status) {
                BuildReadinessStatus.READY -> "All 9 Android APK/AAB readiness checks passed."
                BuildReadinessStatus.NOT_READY -> "Blocking build or signing checks failed. Resolve before building."
                BuildReadinessStatus.PARTIAL -> "Core Android checks passed, but workflow/manual items remain unverified."
            }
        )
    }

    fun selectBuildType(type: AndroidBuildType) {
        selectedBuildType = type
    }

    fun triggerGitHubActionsBuild(simulateFailure: Boolean = false) {
        if (!fixesApplied) return
        scope.launch {
            val runId = "RUN-${(400..999).random()}"
            val steps = listOf(
                "Checkout ${targetFixBranch}",
                "Set up JDK 17 & Gradle 8.10.2",
                "Run unit tests & lint checks",
                "Execute ${selectedBuildType.gradleTask}"
            )
            for (i in steps.indices) {
                workflowRun = WorkflowRunReport(
                    runId = runId,
                    buildType = selectedBuildType,
                    status = WorkflowBuildStatus.RUNNING,
                    progress = (i + 1) / 4f,
                    currentStep = steps[i],
                    artifactName = null,
                    artifactUrl = null,
                    signingVerified = false,
                    errorLog = null
                )
                delay(150)
            }

            if (simulateFailure && aiLoopAttempt < maxAiLoopAttempts) {
                val nextAttempt = aiLoopAttempt + 1
                aiLoopAttempt = nextAttempt
                val errLog = "Execution failed for task ':app:lintVitalAnalyzeRelease'.\n> app/src/main/java/com/utopian/correctmistake/MainActivity.kt:42: Missing contentDescription on Icon"
                workflowRun = WorkflowRunReport(
                    runId = runId,
                    buildType = selectedBuildType,
                    status = WorkflowBuildStatus.FAILED,
                    progress = 1f,
                    currentStep = "Failed at ${selectedBuildType.gradleTask}",
                    artifactName = null,
                    artifactUrl = null,
                    signingVerified = false,
                    errorLog = errLog
                )
                buildFailureAnalysis = BuildFailureAnalysis(
                    attempt = nextAttempt,
                    failingStep = "Run ${selectedBuildType.gradleTask}",
                    logSnippet = errLog,
                    affectedFile = "app/src/main/java/com/utopian/correctmistake/MainActivity.kt",
                    oldCode = "Icon(Icons.Default.Build, contentDescription = null)",
                    proposedCode = "Icon(Icons.Default.Build, contentDescription = \"Fix\")",
                    explanation = "AI Analyzer identified missing accessibility contentDescription failing release lint check."
                )
            } else {
                val ext = if (selectedBuildType == AndroidBuildType.ANDROID_AAB) "aab" else "apk"
                val artName = "correct-mistake-${selectedBuildType.name.lowercase()}.$ext"
                val signedOk = !selectedBuildType.requiresSigning || (secretConfigReport?.signingReady == true)
                workflowRun = WorkflowRunReport(
                    runId = runId,
                    buildType = selectedBuildType,
                    status = WorkflowBuildStatus.SUCCESS,
                    progress = 1f,
                    currentStep = "Artifact uploaded & verified",
                    artifactName = artName,
                    artifactUrl = "https://github.com/${selectedRepo.fullName}/actions/runs/$runId/artifacts",
                    signingVerified = signedOk,
                    errorLog = null
                )
                buildFailureAnalysis = null
            }
        }
    }

    fun updateAiLoopApproval(approved: Boolean) {
        val current = buildFailureAnalysis ?: return
        buildFailureAnalysis = current.copy(approved = approved)
    }

    fun applyAiLoopFixAndRebuild() {
        val analysis = buildFailureAnalysis ?: return
        if (!analysis.approved || aiLoopAttempt >= maxAiLoopAttempts) return
        lastCommitId = "d8e4f1b"
        rescanStatus = "AI Loop #$aiLoopAttempt fix committed ($lastCommitId) and pushed to $targetFixBranch."
        triggerGitHubActionsBuild(simulateFailure = false)
    }

    fun runVerification(simulatePartial: Boolean = false) {
        if (!fixesApplied) return
        val fixedMistakes = mistakes.filter { it.isFixed }
        val filesChanged = fixedMistakes.map { it.filePath }.distinct().size
        val run = workflowRun
        val workflowSuccess = run?.status == WorkflowBuildStatus.SUCCESS && run.artifactName != null
        val noUnresolved = failedCorrections.isEmpty()
        val githubVerified = gitHubUpdateReport?.allFilesMatched == true
        val signingOk = !selectedBuildType.requiresSigning || (run?.signingVerified == true)

        val status = when {
            simulatePartial -> VerificationStatus.PARTIAL
            !noUnresolved -> VerificationStatus.PARTIAL
            workflowSuccess && githubVerified && signingOk -> VerificationStatus.SUCCESS
            run?.status == WorkflowBuildStatus.FAILED -> VerificationStatus.FAILED
            else -> VerificationStatus.PARTIAL
        }

        val notes = when (status) {
            VerificationStatus.SUCCESS -> "All approved corrections applied, GitHub files verified, CI workflow succeeded, and ${run?.artifactName} artifact confirmed."
            VerificationStatus.FAILED -> "GitHub Actions workflow failed. Review captured build logs and run AI Correction Loop."
            VerificationStatus.PARTIAL -> buildString {
                append("Partial verification: ")
                if (!noUnresolved) append("${failedCorrections.size} unresolved error(s) remain. ")
                if (!workflowSuccess) append("GitHub Actions APK/AAB build not yet completed. ")
                if (!signingOk) append("Release signing secrets/workflow not verified. ")
                if (simulatePartial) append("Simulated partial CI state.")
            }
            VerificationStatus.UNVERIFIED -> "Not yet verified."
        }

        val report = VerificationReport(
            status = status,
            commitId = lastCommitId ?: "c7d3e9a",
            branchName = targetFixBranch,
            pushStatus = "Pushed to origin/$targetFixBranch (non-force)",
            repoSynced = githubVerified,
            buildPassed = workflowSuccess,
            typeScriptPassed = true,
            gradlePassed = workflowSuccess,
            testsPassed = true,
            artifactVerified = workflowSuccess,
            signingVerified = signingOk,
            filesChanged = filesChanged,
            notes = notes
        )
        verificationReport = report
        scanHistory = listOf(
            ScanHistoryEntry(
                id = "SCAN-${105 + scanHistory.size}",
                repoName = selectedRepo.fullName,
                branch = targetFixBranch,
                timestamp = "Just now",
                filesScanned = scannedFilesCount,
                errorsFound = mistakes.size,
                errorsFixed = fixedMistakes.size,
                commitId = report.commitId,
                status = status
            )
        ) + scanHistory
    }

    private fun buildSampleMistakes(): List<DetectedMistake> {
        return listOf(
            DetectedMistake(
                id = "ERR-001",
                fileName = "githubClient.ts",
                filePath = "src/api/githubClient.ts",
                line = 42,
                description = "Missing return type annotation causing TS7006 implicit any build error.",
                category = ErrorCategory.TYPE,
                severity = Severity.HIGH,
                suggestedFix = "Add explicit Promise<RepoSummary[]> return type.",
                requiresManualReview = false,
                oldCode = "export async function fetchRepos(sessionId) {",
                newCode = "export async function fetchRepos(sessionId: string): Promise<RepoSummary[]> {"
            ),
            DetectedMistake(
                id = "ERR-002",
                fileName = "build.gradle.kts",
                filePath = "app/build.gradle.kts",
                line = 58,
                description = "Unresolved dependency reference 'libs.androidx.navigation.compose' not declared in libs.versions.toml.",
                category = ErrorCategory.BUILD,
                severity = Severity.CRITICAL,
                suggestedFix = "Remove undeclared reference or align with existing Compose dependencies.",
                requiresManualReview = false,
                oldCode = "implementation(libs.androidx.navigation.compose)",
                newCode = "implementation(libs.androidx.activity.compose)"
            ),
            DetectedMistake(
                id = "ERR-003",
                fileName = "android-build.yml",
                filePath = ".github/workflows/android-build.yml",
                line = 29,
                description = "Invalid GitHub Actions cache key expression referencing missing lockfile.",
                category = ErrorCategory.WORKFLOW,
                severity = Severity.MEDIUM,
                suggestedFix = "Use hashFiles('**/gradle-wrapper.properties') for Gradle cache key.",
                requiresManualReview = true,
                oldCode = "key: gradle-\${{ hashFiles('missing.lock') }}",
                newCode = "key: gradle-\${{ hashFiles('**/gradle-wrapper.properties') }}"
            ),
            DetectedMistake(
                id = "ERR-004",
                fileName = "tsconfig.json",
                filePath = "tsconfig.json",
                line = 11,
                description = "Invalid compilerOptions.jsx value 'react-native' for React 18 web build.",
                category = ErrorCategory.CONFIG,
                severity = Severity.HIGH,
                suggestedFix = "Set jsx to 'react-jsx'.",
                requiresManualReview = false,
                oldCode = "\"jsx\": \"react-native\"",
                newCode = "\"jsx\": \"react-jsx\""
            )
        )
    }
}
