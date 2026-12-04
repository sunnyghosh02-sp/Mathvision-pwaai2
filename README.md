# MATHVISION AI — Android native starter

This is an **Android Studio/Gradle starter project**, not a finished APK.

## What is present
- Native Android project structure.
- Android MediaProjection consent flow.
- Foreground service declaration and screen capture VirtualDisplay.
- Android overlay permission flow and a basic floating panel.
- ML Kit text-recognition dependency.
- GitHub Actions workflow to compile a debug APK in the cloud.

## What is not finished
- OCR frame listener and text extraction are TODOs.
- Mathematical expression parsing and answer engine are not connected.
- Overlay is not yet updated with detected answers.
- Full question/diagram vision AI backend is not included.
- This source has not been compiled or device-tested; do not treat it as a working solver APK.

## Build
Use Android Studio with JDK 17 and Android SDK 35, then build `:app:assembleDebug`.
Alternatively, upload the project to a GitHub repository and run the included Actions workflow. The resulting debug APK is for testing, not Play Store release.

## Device behavior
Android requires the user to approve screen capture each session. The app must show a foreground notification while capturing. Overlay permission is separately granted in Android Settings. Capture must be stopped visibly by the user.

## Important implementation note
Before production use, implement the ImageReader listener with proper frame throttling and ML Kit TextRecognizer, then connect a tested expression parser. OCR can misread mathematical symbols, so the app should not present uncertain results as verified answers. Add a secure backend for any cloud vision model; never embed API keys in the APK.
