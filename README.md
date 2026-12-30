# DevKeys

DevKeys is an Android programming keyboard with a companion customization app.

## Project status

- Original Google Stitch designs have been received and reviewed locally.
- This repository is being prepared for the native Android implementation.
- The current design package contains nine HTML screens, preview images, a design system, and implementation notes.
- Native keyboard behavior, offline speech recognition, persistent clipboard storage, and RGB effects must be implemented and tested on Android; design prototypes alone do not provide these capabilities.

## Planned architecture

- `app`: Android companion application.
- `InputMethodService`: the system keyboard service.
- `design/stitch`: original Stitch screens and visual references.
- `.github/workflows`: automated Android builds.

## Build

The Android project will use Gradle and Android SDK. A successful GitHub Actions build will publish a debug APK as a workflow artifact.

## Privacy

Clipboard history and snippets are intended to remain on-device. Password and other sensitive input fields must not be collected by the keyboard.


Android builds generate `app/src/main/assets/stitch/tailwind.css` from the local Stitch HTML sources before packaging. The app pages use this bundled stylesheet instead of loading Tailwind from a CDN.
