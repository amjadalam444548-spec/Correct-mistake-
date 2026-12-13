package com.utopian.correctmistake.model

enum class Severity(val label: String) {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class ErrorCategory(val label: String) {
    SYNTAX("Syntax"),
    TYPE("Type"),
    BUILD("Build"),
    CONFIG("Config"),
    WORKFLOW("Workflow"),
    DEPENDENCY("Dependency")
}

enum class VerificationStatus(val label: String) {
    UNVERIFIED("UNVERIFIED"),
    SUCCESS("SUCCESS"),
    PARTIAL("PARTIAL"),
    FAILED("FAILED")
}

enum class BuildReadinessStatus(val label: String) {
    READY("READY"),
    NOT_READY("NOT READY"),
    PARTIAL("PARTIAL")
}

enum class AndroidBuildType(val label: String, val gradleTask: String, val requiresSigning: Boolean) {
    DEBUG_APK("Debug APK", "assembleDebug", false),
    RELEASE_APK("Release APK", "assembleRelease", false),
    SIGNED_RELEASE_APK("Signed Release APK", "assembleRelease", true),
    ANDROID_AAB("Android AAB", "bundleRelease", true)
}

enum class WorkflowBuildStatus(val label: String) {
    IDLE("IDLE"),
    RUNNING("RUNNING"),
    SUCCESS("SUCCESS"),
    FAILED("FAILED")
}

enum class SecretStatus(val label: String) {
    CONFIGURED("CONFIGURED"),
    MISSING("MISSING"),
    FAILED("FAILED"),
    NEEDS_USER_ACTION("NEEDS USER ACTION")
}

data class RepositoryInfo(
    val id: String,
    val fullName: String,
    val defaultBranch: String,
    val techStack: String,
    val totalFiles: Int
)

data class DetectedMistake(
    val id: String,
    val fileName: String,
    val filePath: String,
    val line: Int,
    val description: String,
    val category: ErrorCategory,
    val severity: Severity,
    val suggestedFix: String,
    val requiresManualReview: Boolean,
    val oldCode: String,
    val newCode: String,
    val isSelected: Boolean = false,
    val isFixed: Boolean = false
)

data class FailedCorrectionReport(
    val errorId: String,
    val filePath: String,
    val reason: String,
    val requiredManualAction: String
)

data class GitHubUpdateReport(
    val branchName: String,
    val remoteCommitId: String,
    val verifiedFiles: List<String>,
    val allFilesMatched: Boolean,
    val mergedToMain: Boolean
)

data class BuildReadinessCheck(
    val name: String,
    val passed: Boolean,
    val detail: String
)

data class BuildReadinessReport(
    val status: BuildReadinessStatus,
    val checks: List<BuildReadinessCheck>,
    val summary: String
)

data class BuildFailureAnalysis(
    val attempt: Int,
    val failingStep: String,
    val logSnippet: String,
    val affectedFile: String,
    val oldCode: String,
    val proposedCode: String,
    val explanation: String,
    val approved: Boolean = false
)

data class WorkflowRunReport(
    val runId: String,
    val buildType: AndroidBuildType,
    val status: WorkflowBuildStatus,
    val progress: Float,
    val currentStep: String,
    val artifactName: String?,
    val artifactUrl: String?,
    val signingVerified: Boolean,
    val errorLog: String?
)

data class SigningSecretEntry(
    val name: String,
    val status: SecretStatus,
    val dateConfigured: String?,
    val repoName: String,
    val verified: Boolean,
    val isExisting: Boolean,
    val purpose: String
)

data class WorkflowSigningAudit(
    val workflowPath: String,
    val referencesValid: Boolean,
    val decodesInTempEnv: Boolean,
    val cleansUpTempFiles: Boolean,
    val noSecretPrinting: Boolean,
    val noKeystoreArtifactUpload: Boolean,
    val issues: List<String>,
    val proposedMinimalPatch: String?,
    val patchApplied: Boolean = false
)

data class SecretConfigurationReport(
    val repoName: String,
    val secrets: List<SigningSecretEntry>,
    val workflowAudit: WorkflowSigningAudit,
    val signingReady: Boolean,
    val base64GeneratedOnBackend: Boolean,
    val lastUpdated: String
)

data class ScanHistoryEntry(
    val id: String,
    val repoName: String,
    val branch: String,
    val timestamp: String,
    val filesScanned: Int,
    val errorsFound: Int,
    val errorsFixed: Int,
    val commitId: String?,
    val status: VerificationStatus
)

data class VerificationReport(
    val status: VerificationStatus,
    val commitId: String,
    val branchName: String,
    val pushStatus: String,
    val repoSynced: Boolean,
    val buildPassed: Boolean,
    val typeScriptPassed: Boolean,
    val gradlePassed: Boolean,
    val testsPassed: Boolean,
    val artifactVerified: Boolean,
    val signingVerified: Boolean,
    val filesChanged: Int,
    val notes: String
)
