# Publish checklist (before the first push)

Status 2026-12-12: all items done in this tree; build OK (`patches-1.0.mpp`). Not yet tested on a phone.

Source: the private development tree, path `maps-ev/patches/patch`.
Assemble with `scripts/assemble.sh <path>/maps-ev/patches/patch`, then go through every item.

- [x] **(a) Token and receiver**
  - Patch option `token`: **no default value**, `required = true`; build fails/patch refuses if empty.
  - `EV_STATE` receiver: accepted only if `intent.getPackage()` is the patched package (explicit broadcast)
    and the token matches (constant-time `MessageDigest.isEqual`). Signature permission not used: the companion
    app is signed with a different key. Unpatched sentinel `__MAPS_EV_TOKEN_UNSET__` refuses everything.
  - No token, key or identifier from the private repo left in code, tests or resources (`grep -ri token`).
- [x] **(b) `EvBridge.init()` off the main thread**
  - SharedPreferences, Base64, proto parsing and `ShortcutManager.addDynamicShortcuts` run on a background executor.
  - `init()` (Application.onCreate, also run for BOOT_COMPLETED) only registers the receiver and lifecycle callbacks on the main thread; the model is applied back on the main thread after parsing.
- [x] **(c) Diagnostics**
  - Logcat is shared **only after an explicit confirmation dialog**.
  - Filtered to the app's own tags/PID; no account names, e-mails, coordinates, addresses, VIN, plate, phone numbers.
- [x] **(d) No static Activity references**
  - No `static`/`object`/companion fields holding `Activity` or `View`; use `WeakReference` or `applicationContext`.
- [x] **(e) `chosenWh`**
  - Timestamps compared datetime-to-datetime (same type/unit/time zone, e.g. both `Instant` or both epoch ms), never against a formatted string or a different unit.
- [x] **(f) Metadata**
  - `patches/build.gradle.kts` `about {}`: name `Maps EV`, EV description,
    source `https://github.com/BatteryPlug/maps-ev-patches`, author `BatteryPlug`,
    contact = GitHub issues URL, website = repo URL, license `GPL-3.0`.
  - `gradle.properties`: `version = 1.0` (release tag `v1.0`).
- [x] **(g) Nothing private**
  - No `.apk`, `.apks`, `.xapk`, keystores, `local.properties`, `.env`, `build/`, `.gradle/`, logs.
  - No real names, phone numbers, e-mails, car data or customer data in code, comments, tests or git history
    (the public repo starts with a fresh history, never pushed from `smart-jeep`).
  - Original copyright headers of upstream files kept (GPL-3.0).
- [x] Behaviour unchanged: battery on arrival, charging stops, preferred network, manual battery, Android Auto.
- [x] `./gradlew :patches:buildAndroid` → `patches/build/libs/patches-*.mpp` exists.
