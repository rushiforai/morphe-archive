# KazeXor TITAN — Active Blockers & External Boundaries (`BLOCKERS.md`)

> Updated: `2026-12-11T23:52:28Z`. Zero local compilation, unit-test, bytecode-safety, static-gate, or 5-APK Morphe CLI blockers remain.

## B01 — Rooted Physical Device Limitation (`49d8c506`)
- **Type:** `TEST_ENVIRONMENT_LIMITATION`
- **Detail:** Physical device testing ran on Xiaomi `22081212G` (Android 15 / SDK 35 / `arm64-v8a` / KernelSU) using isolated clone packages (`com.google.android.apps.maps.x0r.qa84`, and earlier `com.google.android.apps.photos.x0r.qa840`) while preserving stock production apps. Per `AGENTS.md` Rule 15 & TITAN Section 17, rooted-device testing does not independently prove behavior on unrooted OEM devices or Android 17 (`SM-S928B`); non-clone Locket `2.2.3` and Netflix `9.95.0` installs were not pushed over stock apps on `49d8c506` (verified via Morphe CLI, `dexdump -c`, `zipalign`, and `apksigner verify`).

## B02 — Release Tooling `npm audit` Advisories (`0` Critical, `2` High, `24` Moderate)
- **Type:** `UPSTREAM_TOOLCHAIN_ADVISORY` (non-blocking CI warning)
- **Detail:** `scripts/npm_security_gate.py` reports `critical=0, high=2, moderate=24, low=0` in dev-only `semantic-release` transitive npm tooling (zero Android APK runtime exposure).

## B03 — Pending User Confirmation on Previously Fixed Community Issues (`#77`, `#78`, `#82`, `#83`, `#88`)
- **Type:** `EXTERNAL_REPORTER_CONFIRMATION`
- **Detail:** Fixes for Zalo (`#77`, `#78`, `#82`) and Locket (`#83`, `#88`) already shipped in `v1.106.2`–`v1.111.0`; per `AGENTS.md` Rule 31 & TITAN Section 30, issues remain open until reporters verify on their devices. Issues `#84` and `#85` will receive verified release comments once the TITAN release is published and confirmed live.
