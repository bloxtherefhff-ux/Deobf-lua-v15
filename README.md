# AmongUs Toolkit
Native Android Java utility for Among Us installation detection, read-only root diagnostics, and local cosmetic color previews.

## Scope
- Does not inject code into Among Us.
- Does not modify game files or online matches.
- Does not unlock paid cosmetics.
- Root access is checked only after the user taps CHECK ROOT.
- Krizygisk status must be verified in the root manager; this app does not claim that injection is active.

## Build
Requires JDK 17 and Gradle 8.11.1.
Run: gradle assembleDebug
APK: app/build/outputs/apk/debug/app-debug.apk

GitHub Actions builds on pushes to main/master and manual workflow dispatch.