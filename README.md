# Correct mistake

Android Jetpack Compose project generated and managed in **Utopian AI**.

- **Application ID:** `com.utopian.correctmistake`
- **Version:** `1.0.0` (versionCode `1`)
- **SDK:** `minSdk 24` · `targetSdk 35`
- **Toolchain:** JDK 17 · Gradle 8.10.2 · Android Gradle Plugin 8.7.3 · Kotlin 2.1.0

## Build Locally

```bash
# Build Debug APK
./gradlew assembleDebug

# Build Release APK & Signed/Unsigned AAB
./gradlew assembleRelease bundleRelease
```

## Automated GitHub Actions Build

Pushing to GitHub runs `.github/workflows/android-build.yml`, which compiles the project, runs unit checks, builds both APK and AAB artifacts, and uploads them as downloadable workflow artifacts.

> **Security Note:** Private keystores (`*.jks`, `*.keystore`), `keystore.properties`, `local.properties`, and API/GitHub tokens are excluded from ZIP exports and version control.
