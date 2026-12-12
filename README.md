# IRANZAMIN-SECURITY

**IRANZAMIN Launcher** — an Android launcher prototype.

## Project
- Main language: Java
- UI toolkit: Material Components
- Programmatic Java UI; no XML layout files
- Minimum Android: 6.0 (API 23)
- Primary test device: Samsung Galaxy S5, Android 10

## Implemented in the current prototype
- Home screen with clock and date
- Installed-app drawer with five columns and search
- Drag an app from the drawer to pin it on the home screen
- Long-press a pinned app to remove it
- Native Android AppWidgetHost flow to choose, bind, configure and display installed widgets
- Basic launcher settings and About page
- Android HOME intent filter

## Not yet implemented / not yet verified
- Multiple home pages and page rearrangement
- Wallpaper picker and icon-size customization
- Full persistence/restore testing for widget host IDs after reboot
- APK installation and runtime testing on the Galaxy S5

This is a launcher, not a security scanner. No malware-detection or system-protection claims are made.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Download the **IRANZAMIN-LAUNCHER-debug** artifact from the Actions run.
