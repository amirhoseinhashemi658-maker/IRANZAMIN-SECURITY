# IRANZAMIN-SECURITY

**IRANZAMIN Launcher** — an Android home-screen and app-drawer prototype maintained in this repository.

## Current direction

The project has been redirected from a security dashboard to an Android launcher.

- Main language: Java
- UI toolkit: Material Components for Android
- UI screens: built programmatically in Java (no XML layout files)
- Minimum Android version: Android 6.0 (API 23)
- Primary test device: Samsung Galaxy S5 running Android 10

AndroidManifest.xml and Gradle files remain necessary configuration; they are not XML screen layouts.

## Current prototype

- Home screen with clock and date
- App drawer with installed launchable apps
- Five-column app grid
- App search
- Basic launcher settings/about dialog
- HOME intent filter so Android can offer it as a default launcher

Widgets, wallpaper selection, icon customization, and multi-page home-screen editing are not implemented yet. They will be added after the core launcher is tested on the Galaxy S5.

## Build

GitHub Actions builds a debug APK on pushes to `main`. Download the **IRANZAMIN-SECURITY-debug** artifact from the Actions run.

## Safety and scope

This is a launcher, not a security scanner. It does not claim to detect malware or provide system-wide protection.
