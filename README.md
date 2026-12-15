# DiPlay — Xingrui E02 fork

DiPlay is an independent CarPlay receiver for Android head units. This fork targets the Geely Xingrui E02 / Flyme Auto platform and keeps the existing Xingrui car badge, vehicle name and connection choices in this checkout. It is based on the upstream [DiPlay](https://github.com/shihabal3amri/DiPlay) and [xcertplay](https://github.com/shilapi/xcertplay) projects.

## Features

- Wired USB and wireless CarPlay. Wireless backends include Wi-Fi Direct, the head unit hotspot and an existing Wi-Fi network on the same LAN; support depends on the head unit's Android and Wi-Fi implementation.
- CarPlay media, navigation, microphone and call audio paths.
- Optional vehicle integrations such as steering-wheel controls, instrument display output and head-unit lifecycle handling where compatible APIs are available.
- Localization, diagnostics and display controls inherited from DiPlay.

The target Xingrui E02 runs Android 9 / API 28. The fork is under adaptation; upstream feature support and automated builds do not establish that each feature works on this head unit. Check the [compatibility notes](docs/COMPATIBILITY.md) and release notes for known limits and device evidence. A source-only build does not contain runtime CarPlay authentication assets and cannot connect to an iPhone by itself.

## Technology

Kotlin, Java, C/C++, Jetpack Compose, AndroidX and Gradle. The receiver targets Android 7.0 (API 24) and later. Native audio components are built with Android NDK.

## Install and build

Install the `mobile` app on the Android head unit, not on the iPhone. Use the same application ID and Android signing certificate as an existing installation when updating it in place. The release application ID is `com.shihab.diplay`.

For a source-only debug build, install JDK 25, Android SDK Platform 37, Build Tools 36.0.0 and NDK 28.2.13676358, then run:

```sh
./gradlew :mobile:assembleDebug
```

On Windows, use `gradlew.bat :mobile:assembleDebug`. The output is `mobile/build/outputs/apk/debug/mobile-debug.apk`. Run the source checks with:

```sh
./gradlew :shared:testDebugUnitTest :common:testDebugUnitTest :home:testDebugUnitTest \
  :mobile:lintDebug :automotive:lintDebug :home:lintDebug :maphost:lintDebug \
  :mobile:assembleDebug :automotive:assembleDebug :home:assembleDebug :maphost:assembleDebug
```

See [Build DiPlay](docs/BUILD.md) for Android Studio, standalone-car and signed-release instructions. Release signing credentials and runtime authentication assets are supplied to GitHub Actions as repository secrets; source builds do not receive them. The public standalone beta APK contains the separately licensed, extractable runtime identity. See the [Android verification](.github/workflows/android.yml) and [beta release](.github/workflows/release.yml) workflows for the required secrets and checks.

## License and notices

The combined DiPlay E02 project is distributed under the GNU Affero General Public License, version 3.0 (AGPL-3.0-only); see [LICENSE](LICENSE). Upstream attribution and separately licensed code, artwork and runtime authentication data are listed in [Third-Party Notices](docs/THIRD_PARTY_NOTICES.md). The license on one component does not relicense the other listed materials.
