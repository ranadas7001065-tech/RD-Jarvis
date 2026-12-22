# RD-Jarvis

A starter Android application project for RD-Jarvis.

## Build a debug APK locally

Requirements: JDK 17 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Automatic APK builds

GitHub Actions runs the **Android APK Build** workflow on pushes and pull requests to `main`, or manually from the Actions tab using **Run workflow**. Download the `RD-Jarvis-debug-apk` artifact from a successful run.

This is a starter app scaffold. Device pairing, accounts, remote sync, and product features are not implemented yet.
