# DiPlay 0.2.23-beta — Xingrui E02 adaptation preview

This beta begins the Xingrui E02 / Flyme Auto adaptation. The source changes and automated Android builds do not establish that the receiver, vehicle APIs, steering keys, instrument display or call audio work on the target car; those paths still need an in-car check.

## Changes

- Retains the existing wired and wireless connection backends, vehicle branding and iPhone selection flow.
- Simplifies Settings to connection setup, diagnostics, language and About. Display, vehicle and advanced tuning controls are hidden from the normal driver interface.
- Applies an E02 first-run profile with 60 FPS, usage-based audio routing and audio focus enabled.
- Routes CarPlay media, navigation, assistant speech and telephony to their corresponding Android audio usages. Enables the existing call media-output fallback and echo cancellation to address silent call downlink and improve duplex call behavior.
- Keeps phone pairing and hotspot credentials when applying the first-run profile.

## Known validation limits

- The target head unit has not yet been verified to deliver steering-wheel media events to DiPlay. Standard media buttons rely on Android's active MediaSession routing; the optional accessibility-based key path is not proof of E02 compatibility.
- Actual 60 FPS rendering, audio focus behavior between navigation and music, and WeChat/phone call audio in both directions require testing on the car.
- A source-only APK contains no runtime CarPlay authentication identity. A standalone beta APK requires the separately provisioned MFi runtime identity, which becomes extractable from the distributed APK, and the DiPlay Android release signing keystore.
- This is an independent community adaptation. It is not an Apple-certified product and does not imply Apple or Geely endorsement.
