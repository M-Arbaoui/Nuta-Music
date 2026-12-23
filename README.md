<div align="center">

# Nuta Music

A YouTube Music client for Android and Windows.

</div>

## What this is

Nuta Music is an independent project built on [Metrolist](https://github.com/MetrolistGroup/Metrolist), a free and open source YouTube Music client for Android, iOS and desktop. The name, launcher icon and in-app logo are ours; the app itself is Metrolist's, with its own look, features and settings left as they ship.

It is not affiliated with YouTube, Google or Metrolist.

## Credits and licence

This project is a fork of Metrolist, which is licensed under the GNU General Public License v3.0. Metrolist itself continues the work of InnerTune and OuterTune; that lineage and its authors are credited here too.

- Metrolist: https://github.com/MetrolistGroup/Metrolist (GPL-3.0)
- InnerTune: https://github.com/z-huang/InnerTune (GPL-3.0)

Nuta Music is distributed under the same licence, GPL-3.0. See [LICENSE](LICENSE). If you redistribute it, keep this attribution and the licence intact.

## Building

Android and Windows are the supported targets here. iOS is not built at the moment.

```
./gradlew :androidApp:assembleDebug     # Android APK
./gradlew :desktopApp:packageMsi        # Windows installer (run on Windows)
```

The build needs JDK 25 and the Android SDK with platform 37.2 and build-tools 37.0.0. Pushing to `main` runs both builds in GitHub Actions and uploads the APK and the installer as artifacts.
