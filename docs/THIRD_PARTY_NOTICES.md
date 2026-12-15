# Credits and license notices

## Project license

This repository is an aggregate of components with different copyright holders and
licenses. The project-level license for the combined DiPlay E02 fork is **GNU Affero
General Public License version 3.0, AGPL-3.0-only**, provided in the repository root as
`LICENSE`. This follows the AGPL-licensed DiAuto-derived application UI and website
that are distributed as part of the project. It does not change the license of an
upstream component, dependency, artwork file or authentication material.

The receiver code is based on GPL-3.0 xcertplay. Code that remains under that upstream
license keeps its original GPL-3.0 terms. The DiAuto-derived UI remains AGPL-3.0-only.
The two licenses should not be described as a single GPL-3.0-only license for every
file in this repository. New code contributed specifically to this fork is offered
under AGPL-3.0-only unless its file states another license. Copyright notices and
SPDX identifiers must remain with the files they describe.

## Receiver

DiPlay is a modified version of [xcertplay by shilapi](https://github.com/shilapi/xcertplay). The upstream receiver remains under GNU GPL version 3; its full license text is included as [`xcertplay-GPL-3.0.txt`](licenses/xcertplay-GPL-3.0.txt), and its attribution and original README are retained in `docs/UPSTREAM-README.md`. The repository-root `LICENSE` describes the combined fork under AGPL-3.0-only and does not replace the receiver's original license.

Upstream credits [LIVI](https://github.com/f-io/LIVI) and [Showcase](https://github.com/amineross/showcase) for protocol research. Existing source comments and attribution are preserved.

## Home and settings UI

`common/src/main/java/com/shilapi/xcertplay/DiPlayActivity.kt` adapts the palette, visual arrangement and interface copy of the [DiAuto project](https://github.com/shihabal3amri/DiAuto). DiAuto's source is licensed under AGPL version 3. The UI file is marked AGPL-3.0-only; its license text is included in `docs/licenses/DiAuto-AGPL-3.0.txt`.

## CarPlay icon

The unmodified icon was obtained from Apple's developer site at:

https://developer.apple.com/assets/elements/icons/carplay/carplay-96x96_2x.png

CarPlay and the CarPlay icon are Apple Inc. marks/assets. This asset is not covered by the project's open-source code license. Its use here does not imply Apple approval or certification.

## Runtime dependencies

- AndroidX and Jetpack Compose — Android Open Source Project; Apache License 2.0.
- Kotlin standard library — JetBrains; Apache License 2.0.
- Bouncy Castle 1.79 — The Legion of the Bouncy Castle Inc.; Bouncy Castle license (MIT-style).
- JmDNS 3.6.3 — JmDNS contributors; Apache License 2.0.
- SLF4J — QOS.ch; MIT license.

Gradle dependency declarations and version catalog accompany the source. License files available in the resolved artifacts are included under `docs/licenses/dependencies/`.

## Native call echo cancellation

DiPlay vendors a subset of [SpeexDSP 1.2.1](https://github.com/xiph/speexdsp/tree/SpeexDSP-1.2.1) from Xiph.org Foundation and its contributors, including the acoustic echo canceller, preprocessor and FFT/filterbank support. It is compiled into `libspeex_echo.so` for the optional experimental **Call echo cancellation** feature.

SpeexDSP uses a BSD-style three-clause license. The full copyright notices, redistribution conditions and disclaimer are retained in [the vendored COPYING file](../shared/src/main/jni/speexdsp/COPYING). Component source headers retain their additional notices, including KISS FFT's Mark Borgerding attribution. The [vendoring notes](../shared/src/main/jni/speexdsp/README.md) identify the source version and build configuration.

## Software Opus microphone encoder

DiPlay vendors [Concentus](https://github.com/lostromb/concentus), Logan Stromberg's pure-Java port of the Opus reference library from Xiph.Org Foundation, Skype Limited, Microsoft Corporation and other contributors. It encodes the CarPlay microphone on head units whose Android has no MediaCodec Opus encoder.

Concentus uses the Opus BSD-style license. The full copyright notices, redistribution conditions and disclaimer are retained in [the vendored LICENSE file](../shared/src/main/java/org/concentus/LICENSE). The [vendoring notes](../shared/src/main/java/org/concentus/README.md) identify the source commit.

## Experimental authentication data

Runtime accessory authentication data are not project source code and are not covered by AGPL-3.0. The source tree and source-only CI builds exclude these files. The release workflow accepts them only through the separate `DIPLAY_MFI_IDENTITY_PK8_BASE64` and `DIPLAY_MFI_CERTIFICATE_P7B_BASE64` repository Actions secrets; it does not read the developer's local `asset/offline-mfi` directory. If explicitly provisioned, the resulting APK contains an extractable authentication identity. Its provenance, continued acceptance by iOS and suitability for general distribution are unresolved; it is not an Apple-issued identity for this project. The Android APK-signing key is separate and is never packaged.

## Download website

The static site layout, CSS and generator adapt DiAuto (AGPL-3.0). The AGPL license text is included with the source.

## BYD HUD maneuver icons

Required Notice: Copyright AndyShaman (https://github.com/AndyShaman/BYDMate)

The maneuver PNGs under `shared/src/main/assets/byd-hud-icons` were imported from BYDMate. Its PolyForm Noncommercial 1.0.0 terms and required notice are included alongside the assets. These files are separate from the project code license; upstream describes them as donor assets and their original provenance is not independently established. The validated DiLink5.1 windshield path uses factory turn codes rather than these images.
