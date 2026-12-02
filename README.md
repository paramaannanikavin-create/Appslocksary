# Temporary Private Gallery

A personal, offline Android gallery for viewing photos and videos **without copying them**.
Package: `com.personal.tempgallery` · minSdk 29 (Android 10) · targetSdk 34 · Kotlin, no extra media libraries.

## Build the APK

Needs a computer with internet (once, to download the Android SDK and Gradle libraries).

**Option A – Android Studio (easiest)**
1. Install Android Studio, then choose *File > Open* and select this folder.
2. Let Gradle sync finish (it downloads the SDK pieces it needs).
3. *Build > Build Bundle(s) / APK(s) > Build APK(s)*.
4. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

**Option B – command line** (Android SDK installed, `ANDROID_HOME` set, JDK 17)
```
./gradlew assembleDebug
```

**Install:** copy `app-debug.apk` to the phone and open it (allow "install unknown apps" for your file manager),
or with USB debugging on: `adb install app-debug.apk`.

## How it meets the requirements

| Requirement | How |
|---|---|
| Choose photos / videos | System **Photo Picker** (`PickMultipleVisualMedia`), separate buttons for images and videos |
| No permanent copies | Only the `content://` URI of each original is kept, in memory. Bytes are decoded straight from the original into RAM |
| Original files untouched | The app only ever opens them for reading; no delete/edit code exists |
| Temporary viewing | URI list, thumbnails and decoded images live in memory only. URI access is never made persistent, so it ends when the app closes |
| Cache cleanup | On closing the app (`MainActivity.onDestroy` when finishing) the list, thumbnail cache and `cacheDir` / `externalCacheDir` are wiped. They are also wiped at every app start, which covers the case where Android kills the app after you swipe it away. Thumbnails are also dropped when the app goes to the background |
| 100% offline | `INTERNET` and `ACCESS_NETWORK_STATE` permissions are explicitly removed in the manifest, so the app cannot reach the network at all |
| Privacy | No login, accounts, sharing, messaging or database. Backup is disabled. The only exported component is the launcher screen, so other apps can't read what you imported |
| Design | Dark Material 3 theme, Photos / Videos tabs, thumbnail grid, full-screen swipeable photo viewer, video player with play/pause, seek bar and fullscreen button |

## About permissions and RAM

Android always needs working memory (RAM) to show an image or play a video, and the Photo Picker
gives the app temporary read access to just the items you pick. This app uses no storage permission.
Decoded images and thumbnails exist only in RAM and are released when you leave a screen or close the app.

## Status

Written to build with the Android Gradle Plugin 8.5.2 / Gradle 8.7 / compileSdk 34.
It has **not been compiled or run on a device yet** (no Android SDK was available where it was written), so please run through this checklist after your first install:

1. Add photos, then swipe left/right in the full-screen viewer.
2. Add a video: play, pause, drag the seek bar, tap fullscreen, rotate the phone.
3. Turn on airplane mode, confirm everything still works.
4. Close the app from recents, reopen: the galleries must be empty.
5. Confirm the originals are still in your normal Gallery, unchanged.
