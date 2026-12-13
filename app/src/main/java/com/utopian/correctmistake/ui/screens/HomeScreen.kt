package com.utopian.correctmistake.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
            text = "PROJECT: CORRECT MISTAKE

Build a complete, professional, personal-use application named Correct Mistake.

1. Main Purpose

This application is a GitHub Repository Code Auditor, Error Detector, Code Fixer, and Verification System.

Its purpose is to connect to my personal GitHub account, inspect an entire project, identify coding errors, allow me to select specific errors, fix only the selected errors, save approved changes to GitHub, and verify that everything was successfully saved.

This is an existing-project maintenance application, NOT a project generator.

2. GitHub OAuth Connection

Implement secure GitHub OAuth authentication.

Requirements:

- Connect to my personal GitHub account.
- Never expose OAuth tokens in the frontend, logs, repository files, or browser storage.
- Use a secure backend to manage access tokens.
- Request only the minimum GitHub permissions required.
- Allow repository selection.
- Display repository name, branch, and connection status.
- Allow disconnecting GitHub.
- Never modify a repository without explicit authorization.

3. Four Main Tools

TOOL 1: CHECK ALL FILES

Name: Check All Files

Scan the complete selected GitHub repository.

Inspect:

- Source code files.
- TypeScript and JavaScript.
- React components.
- JSON configuration files.
- Android project files.
- Gradle configuration.
- GitHub Actions workflows.
- Package dependencies.
- Build configuration.
- Capacitor configuration.
- Other relevant project files.

Detect:

- Syntax errors.
- Type errors.
- Compilation errors.
- Build errors.
- Invalid imports.
- Missing dependencies.
- Incorrect configuration.
- Broken references.
- Invalid GitHub workflow configuration.
- Other verifiable coding problems.

Do not label suggestions or style preferences as actual errors.

Display scan progress and a complete scan report.

TOOL 2: SELECT MISTAKES

Name: Select Mistakes

After scanning, display only detected errors.

For each error show:

- Error ID.
- File name.
- Exact file location.
- Error description.
- Error category.
- Severity: Critical, High, Medium, Low.
- Suggested correction.
- Whether the error is confirmed or requires manual review.

Provide:

- Individual error selection.
- Select All.
- Deselect All.
- File-based filtering.
- Error category filtering.

Do not automatically select or modify any files.

TOOL 3: CORRECT & UPDATE

Name: Correct & Update

Fix only the errors explicitly selected and approved by the user.

Mandatory safety requirements:

1. Create a complete backup or recoverable snapshot before modifications.
2. Preserve all existing project files and user data.
3. Never delete existing features.
4. Never change the Android application ID or package name.
5. Never change release signing keys or passwords.
6. Never modify unrelated code.
7. Show a preview of every proposed change.
8. Display old code and proposed new code.
9. Require explicit approval before applying changes.
10. Use a separate Git branch for proposed corrections.
11. Never force-push.
12. Never overwrite existing user work.
13. If a correction is uncertain, stop and request manual review.

After approval:

- Apply the selected corrections.
- Run relevant checks.
- Generate a clear change report.
- Commit the approved changes.
- Push to the selected GitHub branch only after explicit confirmation.

TOOL 4: VERIFY & CONFIRM

Name: Verify & Confirm

After corrections, independently verify the result.

Check:

- GitHub commit status.
- Latest commit ID.
- Changed files.
- GitHub push result.
- Repository synchronization.
- Build result.
- TypeScript result.
- Available automated test results.

For Android projects:

- Verify Gradle configuration.
- Run Android build checks when supported.
- Verify APK/AAB generation when possible.

Show three possible statuses:

SUCCESS: Changes saved and verified.

FAILED: Changes could not be saved or verification failed.

PARTIAL: Some checks passed, but others remain unverified.

Never display SUCCESS without actual verification.

Provide a final report showing:

- Total files scanned.
- Errors found.
- Errors selected.
- Errors corrected.
- Files changed.
- Commit ID.
- GitHub push status.
- Build verification status.

4. Interface Design

Create a premium, professional, clean dashboard.

Application name: Correct Mistake.

Design:

- Dark green and white theme.
- Professional coding dashboard.
- Responsive Android mobile interface.
- Responsive desktop interface.
- Clear typography.
- Simple navigation.
- Progress indicators.
- Error badges.
- Confirmation dialogs.
- Detailed activity history.

Main dashboard:

1. GitHub Connection.
2. Repository Information.
3. Check All Files.
4. Select Mistakes.
5. Correct & Update.
6. Verify & Confirm.
7. Scan History.

5. Important Data Protection Rules

This application will be used for my personal GitHub projects.

Never:

- Delete an entire repository.
- Delete user records or application data.
- Replace complete project files unnecessarily.
- Change project identity.
- Change Android package identifiers.
- Change signing configuration.
- Remove working features.
- Push unapproved changes.

Always:

- Make backups.
- Show proposed changes.
- Ask for approval.
- Keep a detailed audit log.
- Verify every applied correction.

6. Technical Requirements

Build a real working application, not a static UI demo.

Use:

- React and TypeScript frontend.
- Secure backend API.
- GitHub OAuth.
- GitHub REST API.
- Git operations through a secure backend.
- Suitable static analysis tools.
- Language-specific compilers and build tools.
- Persistent scan and correction history.

Keep GitHub credentials on the server only.

Never pretend that a scan, correction, build, or GitHub push succeeded if it was not actually performed.

7. Development Instructions

First inspect the complete project structure.

If an existing project is provided:

- Continue using that project.
- Preserve existing files.
- Do not create a duplicate project.
- Do not replace working configuration.
- Make changes incrementally.

Build and test each major feature.

Deliver a complete working application with all four tools operational.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onOpenDetails) {
            Text("Explore Workspace")
        }
    }
}
