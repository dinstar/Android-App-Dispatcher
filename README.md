# Android-App-Dispatcher

Minimal Android app that handles links in this form:

`dispatcher://open/com.spotify.music`

It extracts the package name and launches that package's launcher activity. It does not keep a background service running.

## Build locally

Requirements: JDK 17, Android SDK Platform 35, Android Build Tools 35.0.0, Gradle 8.9.

From the project root:

```sh
gradle --no-daemon assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Build with GitHub Actions

The workflow at `.github/workflows/build-apk.yml` builds the debug APK:

- automatically on every push to `main`;
- manually from **Actions → Build Android APK → Run workflow**.

After a successful run, open the workflow run and download the `Android-App-Dispatcher-debug-apk` artifact.

## Install and test

Install the APK, then open:

`dispatcher://open/com.spotify.music`

For ADB testing:

```sh
adb shell am start -a android.intent.action.VIEW -d 'dispatcher://open/com.spotify.music'
```

Android may show an app chooser the first time a custom scheme is opened. Select Android-App-Dispatcher and choose Always if offered.

## Notes

- `QUERY_ALL_PACKAGES` is used because the dispatcher must look up arbitrary package names. Google Play restricts this permission; this project is intended for direct installation/sideloading unless a Play policy-approved use case is established.
- The app launches the target app's launcher activity. It does not invoke a private or app-specific deep-link route inside the target app.
- This first version does not pass extra arguments or provide a configuration UI.
