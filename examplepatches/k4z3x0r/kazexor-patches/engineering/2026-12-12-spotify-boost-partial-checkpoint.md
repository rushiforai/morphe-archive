# Spotify 9.2.8.2987 /boost checkpoint (2026-12-13, final for this pass)

Target: `com.spotify.music` 9.2.8.2987 (APKMirror single APK, SHA-256 `E1E2008E305724928F16DB980CCE2FDEA03B6BC4AD3A4747C1CA89C60D7FCD9F`, signer SHA-256 `6505b181...e28ffd`). Single universal APK: no `.apkm` handling needed.
Evidence dir (outside Git): `C:\Users\KazeLAB\.kazexor\qa-spotify-20261213\` (validate.log, patch.log, logcat-*.txt, ui-*.xml, build.ps1).

## Artifacts (SHA-256)
| Artifact | SHA-256 |
| :-- | :-- |
| `spotify-x0r-signed.apk` (clone `com.spotify.music.x0r`, zipalign -p 4, apksigner v2+v3 verified, test key `kazexor-local-test`) | `B3AD886BD557B3BFEB5BDC793735E65CC43C5D8753B8A360AFCCE8C6055825E1` |
| `patches-1.119.0-dev.1.mpp` (local build, contains 6 Spotify patches + `extensions/spotify.mpe`) | `ED0E2C7D50DC0ECA6C5BA9E6BEE34E7C6E0C004944A9E5830C628C4AE621F59E` |
| `extensions/spotify.mpe` | `4488CD940EF448B44DE994A98F6137A13206E0BAF3D004AF56320A1097829DD3` |

## Work done
- A. Registration: `:patches:generatePatchesList -x test` regenerated `patches-list.json` (368 patches, 6 Spotify). Bundle description in `patches/build.gradle.kts` now names Spotify (the old "5 apps" count removed, Messenger is also present). `docs/compatibility/version-sources.json` gained Spotify. `patches-bundle.json` is a CI-published release artifact and was NOT hand-edited. Gates: provenance `--strict` PASS (0 errors), portfolio quality PASS, bytecode safety PASS, feature-gap PASS, compatibility report: Spotify OK, remaining error is Messenger (`com.facebook.orca`) version source = other workstream. `:patches:test` full suite has a pre-existing, non-Spotify failure (`PatchNameOriginalityTest`, Messenger names) so the list was generated with `-x test`; Spotify tests run separately.
- B. Added `spotify/setup/SpotifyClonePackagePatch.kt` (manifest-only clone: package, own permissions, all app-owned provider authorities incl. `@string` ones, outside `<queries>`; `default=false`). Fixed `HomePullToRefreshPatch` which FAILED on the real APK (`Pull-to-refresh flag getter not found`): flag is read by `invoke-virtual p.uc5.l()Z`, and the androidx `SwipeRefreshLayout.<init>` itself matched. Morphe CLI 2.7.0-dev.5: `--validate` all 6 patches applied, then real patch run, 0 failures.
- C. Device 49d8c506 (rooted, Android 15): stock `com.spotify.music` untouched (same install path, lastUpdateTime 2026-12-10). First install failed `INSTALL_FAILED_CONFLICTING_PROVIDER` (`com.spotify.mobile.android.mediaapi`) -> fixed in patch -> reinstall PASS -> cold launch: process alive, `LoginActivity` focused, no FATAL/AndroidRuntime/VerifyError for the clone in logcat.

## Matrix
| Feature | Static / build | Device | Status |
| :-- | :-- | :-- | :-- |
| Clone package (`com.spotify.music.x0r`) | unit tests + Morphe applied | installs beside stock, launches to login | INSTALLATION PASSED, NON-ROOT: PARTIALLY VERIFIED (rooted device only) |
| Home pull to refresh | Morphe applied (after fix) | needs login | BUILD PASSED; MANUAL_TEST_REQUIRED |
| Empty Esperanto ad queue (opt-in) | Morphe applied | needs login + ad-supported account | BUILD PASSED; MANUAL_TEST_REQUIRED; does not claim to stop audio ads |
| Hide Premium tab and upsell | Morphe applied | needs login | BUILD PASSED; MANUAL_TEST_REQUIRED |
| Raise Your Library pin limit | Morphe applied + 4 extension tests | needs login | BUILD PASSED; MANUAL_TEST_REQUIRED (server may still cap) |
| OLED black theme (opt-in) | Morphe applied | login screen only, not visually judged | BUILD PASSED; MANUAL_TEST_REQUIRED |
| D. Home scroll restore | Spotify already saves/restores (`p.y230.serialize()` -> `p.d330.e()`; restore via pre-draw listener `p.c330`) | Home is login-gated, no runtime evidence obtainable | BLOCKED (needs logged-in back-navigation repro; no patch written to avoid guessing) |

## Manual steps for the user (clone `com.spotify.music.x0r`)
1. Log in (own account). 2. Home: pull down -> refresh spinner must appear. 3. Check bottom bar/Home for no Premium tab/upsell. 4. Library: pin more than the stock limit. 5. Dark screens are true black (OLED). 6. Ads patch: free account, observe banners; then `adb logcat -d | findstr /i "AndroidRuntime FATAL"`.
