# Universal SDK patches

Date: 2026-12-07. Branch: `feat/universal-sdk-patches`.

**Update, 2026-12-10.** The per-SDK patches were merged into patches named for what they do: Block attribution trackers (AppsFlyer, Adjust, Kochava), Hide marketing pop-ups (Braze, Airship), and Reject cookie consent (OneTrust, Sourcepoint). An app without the SDK is now left unchanged instead of refused, because a refusal stopped the whole patch run and users could not tell which SDKs an app bundles. A patch still stops when the SDK is present but its hook is not found. The "Refused" cells below now mean "left unchanged", and the table is kept as a record of which app bundles which SDK.

**Update, 2026-12-11.** Block attribution trackers and Hide Google Play rating prompt were removed. Block analytics & tracking already stops AppsFlyer, Adjust, and Kochava in every app it supports, and Hide rating prompt already covers the apps that ask for a rating. The universal patches moved to `patches/universal/` and are listed under the Universal category.

Six patches that work on any app bundling an SDK, built like Reject OneTrust consent: the hook goes in the SDK's own public classes, whose names apps keep because they call the SDK as a library.

## Verdict

Every patch applied to every build that has its SDK and refused every build that does not, with a message naming the SDK. The patched bytecode was read back for Braze in two builds. None of the patches has been tested on a phone yet, so all ship experimental.

## Method

Stock builds from Google Play for a Pixel 9a, pulled on 2026-12-07. "Applied" means the Morphe CLI 2.6.3 run with only that patch enabled reported `Applied`. Play would not serve Bumble, Movies Anywhere, or Pluto TV to the download account, so they are not in the table.

## Results

| App | Version | Braze | Airship | Rating | AppsFlyer | Adjust | Kochava |
|-----|---------|-------|---------|--------|-----------|--------|---------|
| The Wall Street Journal | 15.14.0.44975 | Applied | Applied | Applied | Applied | | |
| Reuters | 8.1.0 | Applied | Refused | Applied | Refused | | Refused |
| Fox Local | 7.24.0 | Applied | | | Applied | | |
| Max | 22.1.0.340 | Applied | | | Applied | | |
| MGM+ | 243.0 | Applied | | | | | Applied |
| Fox News | 5.52.0 | Applied | | Applied | Applied | | |
| CNN | 26.24.0 | Refused | | Refused | Applied | | |
| The Washington Post | 7.21.1 | | Applied | | | | |
| The Economist | 4.116.0 | | Applied | | | | |
| CNBC | 8.8.2 | | Refused (push only) | | | | Applied |
| theScore | 26.17.0 | | Refused | | | | |
| Tubi | 10.48.0 | | | | | Applied | |
| Truth Social | 1.29.0 | | | | | Applied | |
| JustWatch | 26.48.1 | | | | | Refused | |
| NewsBreak | 26.49.0 | | | | | Refused | |
| NPR | 7.11.0 | | | | | Refused | |
| Plex | 2026.23.1 | | | | | | Applied |
| NBA | 1.4.2 | | | | | | Applied |
| Paramount+ | 17.5.0 | | | | | | Applied (Measurement SDK) |

A blank cell was not tried. Every "Refused" was checked against the build: the SDK is absent, or (CNBC) Airship is present without its in-app module.

## Notes per SDK

**Braze.** `BrazeInAppMessageManager.requestDisplayInAppMessage()` asks the registered listener, then a separate control-group listener, and switches on the answer. Each build has exactly these two call sites. In WSJ and Reuters the patched code reads `beforeInAppMessageDisplayed` → `move-result-object` → `BrazeInAppMessages.override` → `move-result-object` → `check-cast`. WSJ's own listener calls Braze's default with `invoke-super`; that call is outside the manager and is left alone.

**Kochava.** R8 renames Kochava's public start method in MGM+ (`Tracker.a(Context, String)`, Kochava 5.7.1), so the patch matches the only `(Context, String)` void instance method on `Tracker`. Paramount+ uses Kochava's newer Measurement SDK 7.0.0, which starts the same way on `Measurement.e(Context, String)`. Both were confirmed as the start method by their version string and "already started" check.

**Airship.** CNBC bundles Airship for push, actions, and analytics only, with no in-app module, so there is nothing to hide.

**Adjust.** JustWatch, NewsBreak, and NPR were listed because their patches mention Adjust's hosts in the shared blocklist; none bundles the SDK.

## Device test, still to do

On a phone, with only one patch enabled each time:

- WSJ (custom Braze listener) and Reuters (default listener): no Braze pop-up; `adb logcat -s MSP-UNIVERSAL` shows "Braze in-app message discarded"; push alerts still arrive.
- The Washington Post: no Airship pop-up; breaking-news push still arrives.
- Tubi (Adjust), Plex (Kochava), Fox News (AppsFlyer): the app starts, signs in, and plays; no requests to the SDK's hosts.
- Fox News: the rating sheet never appears.

## Existing per-app patches these could replace

Moved over one app at a time, during each app's next update test:

| App | Patch | Notes |
|-----|-------|-------|
| WSJ | Hide marketing pop-ups (Braze part) | Same result, from the manager instead of the app's listener |
| Reuters | Hide promotions (Braze part) | Same result |
| Fox Local | Hide pop-ups and rating prompts (Braze part) | Fox Local blocks the display request, so its listener never runs; the shared hook keeps the listener |
| Movies Anywhere | Hide prompts and pop-ups | No: the app's listener needs to show some command messages. Keep the app patch |
