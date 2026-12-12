# Official Stock APK Source Verification & 16 KB ELF Audit (`APK_SOURCE_VERIFICATION.md`)

> **Verification Date:** `2026-12-08 (UTC+7)`  
> **Verification Toolchain:** Android SDK Build Tools `36.0.0` (`aapt2.exe`, `apksigner.bat`, `dexdump.exe`), Python ELF64 `PT_LOAD` alignment verifier (`p_align >= 16384`), SHA-256 cryptographic hashing.  
> **Policy:** Original stock baselines are stored strictly separately from patched outputs and verified before patching. Automated acquisition strictly respects Cloudflare Turnstile / anti-bot gates (zero CAPTCHA bypasses attempted).

---

## 1. Verified Stock Baselines (All 14 Active Applications + Bundled Native Libraries)

| # | Application | Package Name | Verified Version (`versionCode`) | `minSdk` / `targetSdk` | Verified ABIs | 64-bit ELF 16 KB Alignment | Signing Verification | Stock Archive SHA-256 |
|---|---|---|---|---|---|---:|---|---|
| 1 | **Messenger** | `com.facebook.orca` | `589.0.0.118.98` (`347826165`) | `28` / `37` | `arm64-v8a` | **14 / 14 (100%)** | `apksigner RC=0` (Meta) | `8C47C0B71841075E076FBD46998017914DFCDC5472A57FBBDCFECDB1EA4CE97E` |
| 2 | **Zalo** | `com.zing.zalo` | `26.12.01` (`261201901`) | `26` (base) / `37` | `arm64-v8a`, `armeabi-v7a` | **44 / 44 (100%)** | `apksigner RC=0` (`CN=zingtalk`, `d86efe15...25df`) | `108086EF62E9BD4CB9D656E71358F67A4557D0D7CA58ECD132E3619E2B16EAE5` |
| 3 | **Locket Widget** | `com.locket.Locket` | `1.247.3` (`636`) | `27` / `36` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | **88 / 88 (100%)** | `apksigner RC=0` (Play App Signing `f7dd2c75...cb16`) | `229432CD9F76F7387D19C9FC6DA8D89B5756D26F893469EFC088EE0D561532BA` |
| 4 | **Google Maps** | `com.google.android.apps.maps` | `26.49.00.1032234246` (`1068916962`) · Compat: `26.47.00` | `29` / `37` | Universal 4-ABI (`arm64-v8a`+) | **38 / 38 (100%)** | `apksigner RC=0` (Google) | `E36B7A731FD804A60E282AE5946BAE6517A5C1F468784205A4C9D2F454008133` |
| 5 | **Instagram** | `com.instagram.android` | `457.0.0.55.73` (`386314341`) | `28` / `37` | `arm64-v8a` | **14 / 14 (100%)** | `apksigner RC=0` (Meta) | `2B6654E7D42779742A5A203F477A5790F5B2ED40B0C49474685000E8F9DC5BD1` |
| 6 | **SoundCloud** | `com.soundcloud.android` | `2026.12.03-release` (`384050`) | `29` / `37` | `arm64-v8a` | **7 / 7 (100%)** | `apksigner RC=0` (`CN=Jon Schmidt`, `aff930d6...39d2`) | `CEFD78A60F5EF0191E0AC297AC8A99647FC49EDB2F9E1789DF434172ED85A4BC` |
| 7 | **Netflix** | `com.netflix.mediaclient` | `9.95.0 build 3 74918` (`74918`) | `28` / `37` | `arm64-v8a` | **12 / 12 (100%)** | `apksigner RC=0` (Netflix) | `CFF08A3063AE3D018F3E393B7EE6A8D44F0BA38B5960C6BFCE6B8FFA9023B362` |
| 8 | **Threads** | `com.instagram.barcelona` | `457.0.0.57.74` (`512708498` / `512708510`) | `28` / `37` | `arm64-v8a` & `x86_64` | **88 / 88 ELF (100%)** *(note 1)* | `apksigner RC=0` (Meta) | ARM64: `2FC689721FA6754EE7EAF50A1314E8F3493AE398AA6C367C971531FBF8DF9464`<br>x86_64: `D801002D09FA812A413BB0E602D332E63A04945FB2ECFFF0189400B3DB368334` |
| 9 | **Chess.com** | `com.chess` | `4.10.33-googleplay` (`280151`) | `28` / `36` | `arm64-v8a` | **32 / 32 (100%)** | `apksigner RC=0` (`O=Jetmind`, `aa8c9ff9...bfc3`) | `9429FB19BE003C2A6BEF07ABA3E49A7E5E792929330577EA1BC843E027CB103B` |
| 10 | **Spotify** | `com.spotify.music` | `9.2.6.2785` (`149179431`) | **`24`** / `37` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | **24 / 24 (100%)** | `apksigner RC=0` (`O=Spotify`, `6505b181...8ffd`) | `C046380C5CF0C069CD6AC13E645B99BD808CA59996C07BA3559762B217E465DE` |
| 11 | **Tinder** | `com.tinder` | **`17.46.1` (`17460123`)** · Compat: `17.45.0` (`17450019`) | `32` / `36` | `arm64-v8a` | **17 / 17 (100%)** | `apksigner RC=0` (`O=Tinder`, `8ab14fd7...4da1b`) | `83FFCE09CC7AC4BED3CA0E125F49975544267D06A4B16D959E4378F4189B64FE` |
| 12 | **Discord** | `com.discord` | `356.11 - Stable` (`356011`) | `26` / `36` | `arm64-v8a` | **45 / 45 (100%)** | `apksigner RC=0` (Discord Inc.) | `694C2B8A844AECAB24344A15775A6F5405C5FECC3E21F255A413E862278C4876` |
| 13 | **Google Photos** | `com.google.android.apps.photos` | `8.4.0.1038368332` (`52841751`) · Compat: `8.3.0.1035852144` (`52801740`) | `24` / `37` | `arm64-v8a` (`nodpi`) & Universal 4-ABI | **10 / 10 (`8.4.0` ARM64, 100%)** · **44 / 44 (`8.3.0` 4-ABI)** | `apksigner RC=0` (Google `5aad2bee...` / `3d7a1223...`) | `8.4.0`: `7AE6A0CF7006E3CB819551E151ACA7D5315839938452DF2ABFBB130880640A2F`<br>`8.3.0`: `581BBEBC6F99754A9406AB3F73BF10DBA8D0294539AB7300A37F478CD67F7249` |
| 14 | **Facebook** | `com.facebook.katana` | `589.0.0.103.55` (`707827228`) | `26` / `37` | `arm64-v8a` | **15 / 15 (100%)** | `apksigner RC=0` (Meta Platforms Inc.) | `D590E91D8ABF4A41F7FE5D3331F6D3EADB5757CE6B44E81187CF182C1402E200` |
| *Bundled* | **Netflix Clean-Room Native Guard** | `patches/src/main/resources/netflix/native/arm64-v8a/libkxguard.so` (`native/kxguard/`) | — | Android 15–18 16 KB | `arm64-v8a` | **3 / 3 `PT_LOAD` (`16384`)** | Repository-tracked binary (`portfolio_quality_gate.py` & `build_kxguard.py` gated) | Verified via ELF64 `PT_LOAD` check (`[16384, 16384, 16384]`, BTI/PAC/RELRO/W^X) |

> **Note 1 (Threads `.so` audit):** Threads `457.0.0.57.74` contains `89` files ending in `.so` per architecture: `88 / 88` actual 64-bit ELF shared libraries are 100% 16 KB page-aligned (`p_align >= 16384`), while the 89th file (`lib/arm64-v8a/libbase.soloader-manifest.so`, `3,374` bytes, header `01 00 58 00 ...`) is Meta's non-ELF SoLoader binary dependency manifest table.

---

## 2. Version Selection & Newer Upstream Release Dispositions

Per project stability policy, a verified known-good release is never replaced with an unverified or partially failing candidate:

1. **Tinder `17.46.1` (`vc 17460123`, `arm64-v8a`, `133.7 MB`, `17/17` 16 KB ELF, exact `O=Tinder` signing cert `8ab14fd7...4da1b`, SHA-256 `83FFCE09...B64FE`):** Promoted to primary verified target in **Wave L** ahead of retained `17.45.0` (`vc 17450019`). Forensically verified Tinder `17.46.1` DEX removed the legacy `MyLikesUpsellDialog` XML layout completely (no Compose replacement); `TinderAdsAndUpsellPatches` cleanly skips Surface 1 when absent while remaining fail-loud when present (17.45.0) and keeping Surfaces 2–5 mandatory. Both `17.46.1` (Stock & Clone `com.tinder.x0r`) and `17.45.0` passed `--validate`, `13/13` DEX, and dual-device E2E.
2. **Threads `458.0.0.54.164` (`vc 512814858`, `arm64-v8a`, `159.6 MB`, `92/92` 16 KB ELF, SHA-256 `1DE2A128...1F3F`, `apksigner RC=0` Meta lineage):** Locally evaluated against all 69 Threads patches; Meta's `457 → 458` Redex/Bloks refactor breaks `17` core patches (upstream `HushThreads` also remains on `457.0.0.57.74`). Honestly retained verified **`457.0.0.57.74`** per Section 5.
3. **Google Maps `26.49.00.1032234246` (`vc 1068916962`, Universal 4-ABI, `38/38` 16 KB ELF, SHA-256 `E36B7A73...08133`):** Promoted to full verified support in Wave J (`v1.61.0`) alongside retained **`26.47.00.1022347503`** (`100%` verified).
4. **Spotify `9.2.8.2978` (observed `2026-12-06`):** Automated download is gated by Cloudflare Turnstile / anti-bot controls (strictly respected; zero bypass attempted). Retained locally verified **`9.2.6.2785`** (plus `9.2.4.2659`).
5. **Target SDK Readiness:** **10 of 14** verified stock baselines already declare `targetSdk = 37` (Android 17) and **14 of 14** declare `targetSdk >= 36` (Android 16+), with **100% 16 KB ELF alignment** verified across every single native library in all 14 stock baselines + bundled `libnfkill.so`. Note: Meta (`Facebook 589`) and VNG (`Zalo 26.12.01`) ship both `minAPI26` universal/Play builds and higher-minSdk ARM64 splits (`minAPI30` / `minAPI32`), so `AppTarget.minSdk = 26` intentionally stays open for Android 8–11 installs on universal variants.
