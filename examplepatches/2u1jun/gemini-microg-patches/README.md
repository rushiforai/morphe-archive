# Gemini microG patches

> [!WARNING]
> **End of Updates / Discontinued (December 2026)**
>
> This repository is **no longer maintained or updated**. **`v0.4.5`** (Google `17.76.14.ve.arm64` / Gemini `1.0.1009090390`) is the **final release** — no future version updates, bug fixes, or new patches are planned. Existing releases remain available as-is. For an actively maintained alternative, you can check the upstream project [ryuya0124/gemini-microg-patches](https://github.com/ryuya0124/gemini-microg-patches).
>
> **업데이트 중단 안내 (2026년 12월)**
>
> 본 저장소의 **모든 업데이트 및 유지보수가 중단**되었습니다. **`v0.4.5`**(Google `17.76.14.ve.arm64` / Gemini `1.0.1009090390`)가 **최종 버전**이며, 이후 버전 대응·버그 수정·신규 패치는 제공되지 않습니다. 기존 릴리스는 그대로 유지되며, 계속 업데이트되는 대안이 필요한 경우 상위 저장소 [ryuya0124/gemini-microg-patches](https://github.com/ryuya0124/gemini-microg-patches)를 참고하세요.

Morphe patches for running an isolated Gemini + Google app clone (`com.google.android.apps.bard.morphe` / `com.google.android.googlequicksearchbox.morphe`) with **microG**, allowing a completely separate Google account from the system Google app on Android (User 0, Work Profile, and Samsung Secure Folder).

시스템 Google 앱 계정과 분리된 별도 계정을 microG 기반으로 사용하기 위한 Gemini / Google 앱 Morphe 패치 저장소입니다.

> **Final verified target (`v0.4.5` — Discontinued):** Google `17.76.14.ve.arm64` (`301838050`) + Gemini `1.0.1009090390` (`353`) — live-verified on Android User 0 with microG RE `7.5.0` (hybrid Google Drive file attachment, multi-account switching, OAuth token issuance, login, chatting with Location permission enabled, model picker upsell lock, thinking level selector, Chat/Task toggle, left drawer + Customize/Discover/Connectors/Skills, Schedules, full Chat + Task-mode conversation history persistence, and generated GIF/video playback & sharing).

---

## Add to Morphe Manager / Morphe에 추가

- **One-click Remote Source:** [Add source to Morphe](https://morphe.software/add-source?github=2u1jun/gemini-microg-patches)
- **Manual Remote URL:** `https://github.com/2u1jun/gemini-microg-patches` (metadata served via root `patches-bundle.json`)
- **Local `.mpp` Bundle:** Download `gemini-microg-patches-0.4.5.mpp` from [Latest Release](https://github.com/2u1jun/gemini-microg-patches/releases/latest) and import under **Sources → Local**.

Keep the **default patch selection** (`Automatic Clone Setup`, `Restore Gemini UI Flags (microG)`, `Bypass Managed Profile Check (900009)`, `Unlock Update-Required Chats`, etc.). Official Clone app, Expert mode, and custom options are unnecessary for standard patching. Do **not** enable the three legacy disabled account experiments. See [docs/setup-en.md](docs/setup-en.md) for input APK variant guidelines.

> Both the patched **Google app** (`com.google.android.googlequicksearchbox.morphe`), the patched **Gemini launcher** (`com.google.android.apps.bard.morphe`), and **microG** (`app.revanced.android.gms`) must be installed in the same Android user/profile.

---

## Highlights in `v0.4.5`

- **Hybrid Google Drive File Picker (`GmsCore Signature and Availability Bypass`, `Google App Manifest Tweaks`)**
  - Fixes tapping `+` → **Drive** doing nothing because stock Google Drive's `GetMetadataActivity` rejects re-signed callers via `GoogleSignatureVerifier`.
  - Uses stock Google Drive's public `ACTION_GET_CONTENT` picker by default and transparently resolves the chosen file's `ResourceId` / metadata via official Drive REST API v3 using the active microG account, while automatically falling back to a built-in 20-language microG Drive picker (`Recent`, `My Drive`, `Shared with me`, `Starred`, search, folders) when stock Drive isn't installed or doesn't have the microG account signed in.

- **Multi-Account Switching under microG (`MicroG Account Permissions`)**
  - Syncs Android 8+ `AccountManager` visibility for all microG (`app.revanced`) accounts via microG's `IAuthManagerService.requestGoogleAccountsAccess(packageName)` on `MainActivity.onCreate` and activity resume across all supported Google versions (`17.54.18`–`17.76.14`).
  - Fixes switching to secondary or newly added accounts only changing the UI header/avatar while keeping the original account's session, subscription tier, models, and identity active.

- **MicroG RE `7.5.0+` OAuth Compatibility (`Google App Manifest Tweaks`)**
  - Writes `app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE` as uppercase hex (`38918A45...`) across all supported Google versions to bypass MicroG RE `7.5.0`'s case-sensitive `GMS_PACKAGE_SIGNATURE_SHA1` check (which otherwise rewrites `app=com.google.android.gms` and breaks Gemini OAuth scopes with `RESTRICTED_CLIENT` / gRPC error `14`), while keeping hex byte parsing and lowercase `client_sig` auth requests identical.
  - **Upgrade note for MicroG RE `7.5.0` users:** Because MicroG caches spoofed package signatures in process memory, force-stop microG RE once (or reboot) after updating the patched Google app so the updated manifest metadata takes effect immediately.
- **GMS `LocationServices.API` Native Fallback (`GmsCore Signature and Availability Bypass`)**
  - Bundles `LocationFallback` in `extensions/location-fallback.bin` and hooks `FusedLocationProviderClient` (`Ldiur;`, `GMS_LOCATION_FALLBACK`) to fall back to Android's native `LocationManager.getLastKnownLocation` (or `null`), preventing `API_UNAVAILABLE (17)` from aborting Gemini message sending when Location permission is granted under microG RE.
- **Task-Mode (Remy Agent) Thread List Persistence (`Restore Gemini UI Flags (microG)`)**
  - Bundles `AgentTasksMerger` in `extensions/mendel-flag-overrides.bin` and hooks `Laoem;->g` (`AGENT_TASKS_HISTORY_MERGE`) to merge `RobinService/ListRemyGoals` into the drawer thread list after NonPinned `ListConversations` completes, restoring Task-mode threads (title, pinned state, timestamp ordering, status, unread indicator, and filter support) across app restarts without GMS Phenotype server tokens.
- **Google `17.76.14.ve.arm64` & Gemini `1.0.1009090390` Support**
  - Exact version-verified DEX hooks, including split device-compliance method (`Ldvde;->c()Z`) and `CONST_STRING_JUMBO`-safe package rewrites.
- **Official Gemini UI & Media Parity under microG (`Restore Gemini UI Flags (microG)`)**
  - Bundles `MendelFlagOverrides` (`extensions/mendel-flag-overrides.bin`) and hooks the centralized Mendel reader (`Lgbqe;->a`) to restore legitimate UI & server-capability flags that default off without GMS Phenotype sync (does **not** unlock paid plans):
    - Model picker upsell/lock badges (e.g. locked Carbon on Pro) & thinking level selector
    - Zero-state Chat / Task mode toggle, `@` connector hint, and top-bar profile avatar
    - Updated left drawer (top-right search, Images, `... More` → Customize / Videos) and Customize screen (`Discover` / `Connectors` / `Skills`)
    - Generated GIF & video rendering, playback, sharing, and download capability flags (`45773888` + media-gen flags)
  - Preserves the NonPinned `ListConversations` fallback in `Laoem;->g` so full conversation history loads without GMS Phenotype experiment tokens.
- **Generated GIF/Video `FileProvider` Isolation**
  - Rewrites 14 hardcoded DEX `RobinFileProvider` authority strings (`com.google.android.apps.search.assistant.surfaces.voice.robin.fileprovider`) to match the cloned manifest authority (`com.google.android.googlequicksearchbox.morphe_...`).
- **Work Profile, Punt Card & Localization Improvements**
  - Added `Bypass Managed Profile Check (900009)` and `Unlock Update-Required Chats`.
  - Added null-safety guard in `ProcessNameSanitizePatch` and Korean (`ko`) localization in `MicrogPermissions`.

---

## Supported App Versions

Exact `versionName` and `versionCode` matching is enforced by `VersionHookRegistry`; unverified versions fail fast instead of silently mispatching. See [docs/versions/README.md](docs/versions/README.md) for generated JSON hook records and SHA-256 hashes.

| App | Version Name | Version Code | Definition |
| --- | --- | --- | --- |
| Google (AGSA) | `17.76.14.ve.arm64` | `301838050` | [Google_17_76_14.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_76_14.kt) |
| Gemini | `1.0.1009090390` | `353` | [Gemini_1_0_1009090390.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_1009090390.kt) |
| Google (AGSA) | `17.72.17.ve.arm64` | `301830519` | [Google_17_72_17.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_72_17.kt) |
| Google (AGSA) | `17.70.11.ve.arm64` | `301825702` | [Google_17_70_11.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_70_11.kt) |
| Gemini | `1.0.995038376` | `347` | [Gemini_1_0_995038376.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_995038376.kt) |
| Google (AGSA) | `17.54.18.ve.arm64` | `301800642` | [Google_17_54_18.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_54_18.kt) |
| Gemini | `1.0.958859967` | `332` | [Gemini_1_0_958859967.kt](src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_958859967.kt) |

---

## Building from Source

Requires macOS / Linux, JDK 21, Python 3, Bash, and Android SDK `platforms;android-36` (plus Build Tools `36.0.0` / `platform-tools` for signing & ADB installation).

```sh
git clone https://github.com/2u1jun/gemini-microg-patches.git
cd gemini-microg-patches
scripts/setup-tools.sh
scripts/check-repo.sh
scripts/build-mpp.sh
scripts/check-hook-profiles.sh
```

To patch local APKs directly, place the matching base/split APKs in `inputs/` (see [inputs/README.md](inputs/README.md) and `config/inputs.sha256`), then run:

```sh
scripts/check-inputs.sh
scripts/build-all.sh
cp .env.example .env
# Configure keystore path, alias, and passwords in .env
scripts/create-keystore.sh  # First time only
scripts/sign-apks.sh
ADB_SERIAL=<device> scripts/install-device.sh
```

| Command | Purpose |
| --- | --- |
| `scripts/setup-tools.sh` | Download & SHA-256 verify pinned tools (Morphe Desktop, Kotlinc, R8/D8) |
| `scripts/check-repo.sh` | Bash syntax, ShellCheck, and repository hygiene checks |
| `scripts/compile-patches.sh` | Compile runtime DEX extensions (`MicrogPermissions`, `MendelFlagOverrides`, `AgentTasksMerger`, `LocationFallback`) + patches JAR |
| `scripts/build-mpp.sh` | Build & verify dual JVM/Android `.mpp` bundle (`VerifyMpp.kt` + `list-patches`) |
| `scripts/check-hook-profiles.sh` | Verify version profiles, `config/inputs.sha256`, and generated JSON records |
| `scripts/build-all.sh` | Patch Google, Gemini launcher, and density split APKs from `inputs/` |

---

## GitHub Actions

- **CI (`.github/workflows/ci.yml`):** Runs `check-repo.sh`, `setup-tools.sh`, `build-mpp.sh`, `check-hook-profiles.sh`, compiles all `scripts/kotlin/*.kt` verifiers, and uploads `build/release/*` artifacts.
- **Release patch bundle (`.github/workflows/release.yml`):** Triggered on `v*` tags; verifies `patches-bundle.json` and `docs/releases/v*.md`, builds `.mpp`, and publishes `.mpp`, `patches-bundle.json`, and `SHA256SUMS` to GitHub Releases.

---

## Credits & Upstream Projects

- Built upon [ryuya0124/gemini-microg-patches](https://github.com/ryuya0124/gemini-microg-patches) (core microG login, runtime permissions, clone isolation, and verification architecture).
- Includes Work Profile managed-profile check bypass & update-required chat unlock adapted from [Johannes7k75/gemini-work-profile-patches](https://github.com/Johannes7k75/gemini-work-profile-patches) (GPLv3).
- Powered by [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), [Morphe patches](https://github.com/MorpheApp/morphe-patches), and [microG](https://github.com/microg/GmsCore).

This repository does **not** include original Google/Gemini APKs, signing keystores, or personal logs.
