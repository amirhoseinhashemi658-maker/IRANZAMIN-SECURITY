# IRANZAMIN-SECURITY

**Iran Zamin Security** is a lightweight Android security-information application.

## Project decisions

- Main language: Java
- UI toolkit: Material Components for Android
- UI screens: built programmatically in Java (no XML layout files)
- Minimum Android version: Android 6.0 (API 23)
- Initial test device: Samsung Galaxy S5 running Android 10

AndroidManifest.xml and Gradle build files are required project configuration; they are not XML screen layouts.

## Current status

The repository contains an initial dashboard prototype and a GitHub Actions workflow that builds a debug APK. The dashboard is not a malware scanner yet. Security checks will be implemented and tested incrementally, with Android platform limitations clearly documented.

## Build

The GitHub Actions workflow runs on pushes to `main` and can also be started manually from the Actions tab. When a build succeeds, download the **IRANZAMIN-SECURITY-debug** artifact from that workflow run.

## Important

This project does not claim to detect all malware or provide system-wide protection. Do not store passwords, banking credentials, signing keys, or other secrets in this public repository.
