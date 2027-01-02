# SharkLatan AirPlay 0.2.0

Native AirPlay integration for the original YouTube **21.30.216** and **21.35.448** APKs
(`com.google.android.youtube`), applied in one run alongside the official Morphe YouTube patches,
including Spoof video streams.

Changes:
- Adds support for YouTube 21.35.448 while keeping 21.30.216 working, in a single patch bundle.
- Detects the obfuscated seek entry points structurally from the DEX instead of hardcoding class
  and method names (`ao(J,Lbkgc;)Z` in 21.30.216, `an(J,Lbkca;)Z` in 21.35.448).
- Resolves UI resource IDs by name at runtime and probes the obfuscated bottom-sheet dialog class,
  so both versions share the same extension without version-specific code paths.
- Updates the build to Morphe Desktop 2.9.0.

Includes native playback controls, receiver volume, thumbnail display, autoplay and local playback
recovery. Seeking may reopen the receiver session. Tested receiver: Hisense 50A6NU. Additional
YouTube versions will be supported after their adaptations are completed and tested.

Keep your signing keystore in Morphe to retain APK update compatibility.
