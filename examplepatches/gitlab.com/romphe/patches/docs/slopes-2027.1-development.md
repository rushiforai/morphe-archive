# Slopes 2027.1 port notes

Working notes for the 2027.1/4228 target. Historical/development record;
current support state lives in the README and the patch sources.

## Input identity

- `com.consumedbycode.slopes`, versionName `2027.1`, versionCode `4228`
- Pulled from the maintainer's device with `scripts/pull_from_device.sh
  com.consumedbycode.slopes --open-aurora --wait` (Aurora anonymous session)
- minSdk 32, targetSdk 36 (compileSdk 37)
- Base APK, single split set merged by the pull script
- SHA-256 (clean original):
  `ec1990087578b1f142e14c10549b39f6322003261d9e21f10d21a7c737171f66`
- APKPure only lists up to `2026.19`; APKMirror RSS reports `2027.1`
  (https://www.apkmirror.com/apk/breakpoint-studio/slopes-ski-snowboard/slopes-ski-snowboard-2027-1-release/)

## Port result

Slopes switched from monthly year-based versioning (`2026.x`) to calendar
versioning (`2027.1`) after 2026.23. Both patches target it without
fingerprint changes: the structural anchors (ordered `java.time.Instant`
and Moshi calls for the license gates, the notification command strings for
the pause builder) survive the obfuscation reshuffle.

- `Unlock premium`: `Lz2;` keeps the 2026.21+ shape. All three gates resolve
  and receive the inserted early returns (`true`, and a ~63-year
  `Instant.now().plusSeconds(2000000000)` expiry).
- `Remove notification pause action`: the builder keeps the same 6-instruction
  pause sequence (`command_pause` + action call + `ArrayList.add`), verified
  register-for-register by the patch's structural checks.
- Target list trimmed to the latest three per policy: 2026.22/4091,
  2026.23/4131, 2027.1/4228 (2026.21/3915 dropped when 2027.1 was added).

## Verified locally

- Applied the `1.7.1-dev.1` bundle with Morphe Desktop 2.6.3:
  `Remove notification pause action` + `Unlock premium` both applied,
  2 of 15,320 classes changed (`Lz2;`, `Lz67;`).
- Smali diff against the clean original: only the three inserted early
  returns in `Lz2;` and the removed pause sequence in `Lz67;`.
- Mismatch gate: 2026.21-era inputs outside the target list apply zero
  patches pre-`execute`.
- Patched output SHA-256:
  `da8ab4a91dc1bf5cf8500bc5649d36c8b5d3133121f7edccc27f3bb7941368e9`

## Limits

Static validation plus device validation: the patched 2027.1 was installed
via the `1.7.1-dev.1` prerelease and confirmed working on the maintainer's
device on 2027-01-01. Local premium status is not a genuine purchase or
server entitlement.