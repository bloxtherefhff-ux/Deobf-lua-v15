# AmongUs Toolkit (Android / Java)

A native Android companion app for local crewmate color previews, official Among Us package detection/launching, and read-only root/module diagnostics.

## Safety and scope

This project does **not** modify Among Us, inject code, hook game processes, bypass anti-cheat, change match state, automate gameplay, or unlock paid cosmetics. The color preview is local to this companion app and is not written into the game.

Root diagnostics run only after the user taps **RUN ROOT CHECKS** and approves the root-manager prompt. The command is read-only: it calls `id`, reads Android properties, checks whether `ksud` is on the root shell PATH, and reads module metadata files. It does not install, remove, enable, disable, or patch modules.

## Project details

- Language: Java 17
- Android Gradle Plugin: 9.6.0
- Gradle: 9.7.1 (used by the GitHub Actions workflow)
- Compile SDK: 37
- Target SDK: 35
- Minimum SDK: 23
- Application ID: `com.carter.amongustoolkit`
- Among Us Android package checked: `com.innersloth.spacemafia`

AGP 9.6.0 supports compile API 37 and requires Gradle 9.7.1 and JDK 17. See the official [AGP 9.6.0 release notes](https://developer.android.com/build/releases/agp-9-6-0-release-notes).

## Build on GitHub (phone-friendly)

1. Create a new GitHub repository.
2. Upload the contents of this folder to the repository root (not the enclosing ZIP folder).
3. Open **Actions** and run **Build AmongUs Toolkit APK**.
4. Download the `AmongUsToolkit-debug-apk` artifact from the completed workflow run.
5. Install the APK on your Android device. Android may ask you to allow installation from the browser or file manager you used.

The workflow builds the app in GitHub Actions; no Android SDK installation is needed on your phone.

## Build locally

Open this folder in Android Studio with JDK 17 selected and Android SDK Platform 37 installed, then run the `assembleDebug` Gradle task. The debug APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.

## Main source files

- `MainActivity.java` — dashboard, color picker, game launch, and diagnostics UI
- `CrewmatePreviewView.java` — local canvas-based crewmate preview
- `GameDetector.java` — installed-package detection and launch helper
- `RootDiagnostics.java` — read-only `su` diagnostics
