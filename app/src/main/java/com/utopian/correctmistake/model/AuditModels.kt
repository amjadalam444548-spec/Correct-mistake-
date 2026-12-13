package com.utopian.correctmistake.model

enum class Severity(val label: String) {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class AuditSeverity(val label: String) {
    CRITICAL("CRITICAL"),
    HIGH("HIGH"),
    MEDIUM("MEDIUM"),
    LOW("LOW"),
    WARNING("WARNING")
}

enum class StageStatus(val label: String) {
    NOT_STARTED("NOT STARTED"),
    IN_PROGRESS("IN PROGRESS"),
    REVIEW_REQUIRED("REVIEW REQUIRED"),
    APPROVED("APPROVED"),
    DONE("DONE"),
    FAILED("FAILED")
}

enum class WorkflowStage(val stepNumber: Int, val title: String, val screenName: String) {
    GITHUB_CONNECT(1, "GitHub Connect", "GitHubConnect"),
    PROJECT_FILE_ANALYSIS(2, "Project File Analysis", "ProjectFileAnalysis"),
    CODE_AUDIT_JUDGMENT(3, "Code Audit & Judgment", "CodeAuditJudgment"),
    CORRECT_MISTAKES(4, "Correct Mistakes", "CorrectMistakes"),
    UPDATE_PROJECT(5, "Update Project", "UpdateProject"),
    PUSH_TO_GITHUB(6, "Push to GitHub", "PushToGitHub"),
    VERIFY_GITHUB(7, "Verify GitHub", "VerifyGitHub"),
    BUILD_ANDROID(8, "Build APK / AAB", "BuildAndroid"),
    FINAL_VERIFICATION(9, "Final Verification", "FinalVerification")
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

enum class ReadinessCheckState(val label: String) {
    PASSED("PASSED"),
    FAILED("FAILED"),
    UNTESTED("UNTESTED")
}

enum class FeatureAuditStatus(val label: String) {
    WORKING("WORKING"),
    BROKEN("BROKEN"),
    INCOMPLETE("INCOMPLETE"),
    UNTESTED("UNTESTED")
}

data class RepositoryInfo(
    val id: String,
    val fullName: String,
    val defaultBranch: String,
    val techStack: String,
    val totalFiles: Int
)

data class FileAnalysisReport(
    val repoFullName: String,
    val branch: String,
    val totalDiscovered: Int,
    val filesDownloaded: Int,
    val filesAnalyzed: Int,
    val missingFiles: List<String>,
    val unsupportedFiles: List<String>,
    val retrievalErrors: List<String>,
    val fileTree: List<String>,
    val completeAnalysis: Boolean
)

data class CodeAuditIssue(
    val id: String,
    val fileName: String,
    val location: String,
    val description: String,
    val severity: AuditSeverity,
    val whyItOccurs: String,
    val recommendedCorrection: String,
    val expectedResult: String,
    val oldCode: String,
    val newCode: String,
    val isSelected: Boolean = false,
    val isApproved: Boolean = false,
    val isApplied: Boolean = false,
    val validationNote: String? = null
)

data class ProjectUpdateSummary(
    val applicationIdPreserved: Boolean,
    val packageNamePreserved: Boolean,
    val signingConfigPreserved: Boolean,
    val modifiedFiles: List<String>,
    val createdFiles: List<String>,
    val deletedFiles: List<String>,
    val summaryText: String
)

data class GitHubPushReport(
    val repoName: String,
    val branchName: String,
    val commitMessage: String,
    val commitHash: String,
    val pushResult: String,
    val changedFileCount: Int,
    val conflictDetected: Boolean,
    val conflictDetail: String?
)

data class GitHubVerifyReport(
    val latestRemoteCommit: String,
    val localCommit: String,
    val fileSynchronized: Boolean,
    val branchSynchronized: Boolean,
    val changedFiles: List<String>,
    val actionsStatus: String,
    val verified: Boolean
)

data class ArtifactVerificationItem(
    val kind: String,
    val fileName: String,
    val exists: Boolean,
    val sizeBytes: Long,
    val taskCompleted: Boolean,
    val applicationIdValid: Boolean,
    val versionValid: Boolean,
    val signatureValid: Boolean,
    val downloadUrl: String?
)

data class FinalBuildVerificationReport(
    val apkResult: ArtifactVerificationItem?,
    val aabResult: ArtifactVerificationItem?,
    val overallPassed: Boolean,
    val notes: String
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

data class SecurityRiskItem(
    val id: String,
    val checkName: String,
    val filePath: String,
    val severity: Severity,
    val state: ReadinessCheckState,
    val detail: String,
    val recommendedFix: String
)

data class SecurityAuditReport(
    val securityScorePercent: Int,
    val filesInspected: Int,
    val criticalCount: Int,
    val highCount: Int,
    val mediumCount: Int,
    val lowCount: Int,
    val passedChecks: Int,
    val totalApplicableChecks: Int,
    val untestedCount: Int,
    val items: List<SecurityRiskItem>,
    val disclaimer: String
)

data class UpdateAuditCheck(
    val name: String,
    val state: ReadinessCheckState,
    val detail: String,
    val requiredCorrection: String?
)

data class UpdateAuditReport(
    val compatibilityPercent: Int,
    val canUpdateWithoutUninstall: Boolean,
    val updateReadinessStatus: String,
    val passedCount: Int,
    val failedCount: Int,
    val untestedCount: Int,
    val checks: List<UpdateAuditCheck>,
    val blockingProblems: List<String>,
    val dataPreservationNote: String
)

data class AppFeatureAuditItem(
    val area: String,
    val status: FeatureAuditStatus,
    val detail: String,
    val runtimeVerified: Boolean
)

data class ApplicationAuditReport(
    val workingCount: Int,
    val brokenCount: Int,
    val incompleteCount: Int,
    val untestedCount: Int,
    val items: List<AppFeatureAuditItem>,
    val runtimeVerificationNote: String
)

data class ReadinessCategoryResult(
    val index: Int,
    val name: String,
    val state: ReadinessCheckState,
    val detail: String
)

data class TargetReadinessItem(
    val targetName: String,
    val ready: Boolean,
    val statusLabel: String,
    val detail: String
)

data class DetectedMissingIssue(
    val id: String,
    val title: String,
    val affectedFile: String,
    val whyItMatters: String,
    val recommendedCorrection: String,
    val expectedResult: String,
    val oldCode: String?,
    val newCode: String?,
    val autoFixable: Boolean,
    val selectedForFix: Boolean = true
)

data class ReleaseReadinessReport(
    val readinessPercent: Int,
    val passedCount: Int,
    val failedCount: Int,
    val untestedCount: Int,
    val categories: List<ReadinessCategoryResult>,
    val targetResults: List<TargetReadinessItem>,
    val missingIssues: List<DetectedMissingIssue>,
    val aiFixesPrepared: Boolean,
    val aiFixesApplied: Boolean,
    val summaryNote: String
)
