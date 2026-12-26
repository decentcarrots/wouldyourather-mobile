# Would You Rather for Android

The Android client opens [wouldurather.org](https://wouldurather.org/) in a WebView. It uses the live questions and voting service and requires internet access. Progress is stored separately from your browser. This repository contains only the Android client.

## Install

Download the [signed Android 1.6 APK](releases/WouldYouRather-1.6.apk) and open it on Android 8 or newer. Use a current Android System WebView. To check the file from the repository root, run `sha256sum -c releases/SHA256SUMS`.

## Build on Linux

Install a JDK with keytool, OpenSSL, zip, Android SDK Platform 36 and Build Tools 36.1.0. Set `ANDROID_HOME` to the SDK directory if it differs from `$HOME/Android`.

```sh
bash android/build.sh
```

The build creates and verifies `WouldYouRather.apk` in the project root. The script creates a signing key in `~/.config/wyr/android` on first use. Keep that directory private and back it up securely. Only the original key can sign updates to the distributed APK. A new key produces an independent build that cannot install over the existing app.

## Maintenance

The production URL and navigation handling are in `android/Main.java`. Increment the version code and name in `android/AndroidManifest.xml` before distributing an update. Website content changes take effect without a new APK.
