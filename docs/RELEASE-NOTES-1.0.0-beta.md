# DiPlay 1.0.0-beta — first Xingrui E02 release

This is the first 1.0.0 beta release of the DiPlay Xingrui E02 adaptation. It packages the mobile application and a separate Android Automotive application under distinct package IDs.

## Changes

- Keeps the existing wired and wireless connection backends, vehicle branding and iPhone selection flow.
- Applies an E02 first-run profile with 60 FPS, usage-based audio routing and audio focus enabled.
- Routes CarPlay media, navigation, assistant speech and telephony to their corresponding Android audio usages.
- Includes the explicitly provisioned MFi runtime identity in the standalone mobile APK.

## Known validation limits

- The target head unit has not been verified to deliver steering-wheel media events to DiPlay. Standard media buttons rely on Android's active MediaSession routing; the optional accessibility key path is not proof of E02 compatibility.
- Actual 60 FPS rendering, audio focus behavior between navigation and music, and call audio in both directions still require testing on the car.
- The MFi identity is embedded in the published mobile APK and can be extracted from it. Install this build only where that identity is intended to be used.
- This is an independent community adaptation. It is not an Apple-certified product and does not imply Apple or Geely endorsement.
