# 🧩 hexain99 Patches

Patches for use with [Morphe](https://github.com/MorpheApp/morphe-documentation), targeting
**Crack** (`com.wrtn.character`) and **NewX** (`com.twitter.android`).

> **Current status:** The latest published release is **[v2026.12.0](https://github.com/hexain99/morphe-patches/releases/tag/v2026.12.0)**,
> the first CalVer (`YYYY.MM.MICRO` in UTC) release and the first public release containing the
> **Crack** patches (17 selectable patches plus 3 automatic base patches) alongside the 3 **NewX**
> patches.

## ❓ About

### Crack (`com.wrtn.character`)

Standalone patches for Crack APKM (split APK) builds, targeting version `2.2.12` with experimental
support for other versions. Most features run as JavaScript plugins on the embedded Palace runtime
(`globalThis.palace`), backed by a native extension in `extensions/inject`.

Every Crack build automatically applies three base patches:

- skips PairIP's Google Play license check so a re-signed, sideloaded build can launch
- blocks analytics, crash reporting, and install attribution across Firebase, Mixpanel, Sentry,
  Airbridge, Facebook, and Wrtn's event gateway
- embeds the Palace runtime, native libraries, foreground background-task service, and the
  `Palace 정보` screen under Settings → 버전 정보

Patches that call LLMs share a single `AI 연결 설정` screen (`ai` plugin) supporting Gemini API
keys, DeepSeek, Anthropic API, OpenRouter, OpenAI-compatible servers, Firebase AI Logic, ChatGPT
(Codex), and Google Antigravity.

### NewX (`com.twitter.android`)

Companion patches applied alongside [Piko](https://github.com/crimera/piko)'s NewX patches in one
run. They target **NewX** (X Lite, the Compose rewrite of X), not old X (`12.19.1-release.0` and
earlier).

Piko's stable release (`v3.12.0`) includes NewX patches for `12.45.1-prod.01` through
`12.48.1-prod.01`. The versions this bundle currently targets (`12.50.0-prod.01` and
`12.53.0-prod.01`) are in Piko's pre-releases (`v3.13.0-dev.*`, from the `dev` branch;
`12.53.0-prod.01` needs `v3.13.0-dev.3` or later), so enable pre-releases for Piko until a stable
Piko release includes them.

### How to use these patches

Add this repository as a patch source in Morphe Manager, or use the URL
`https://github.com/hexain99/morphe-patches`:

<a href="https://morphe.software/add-source?github=hexain99/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

#### Crack

1. Add this repository as a patch source in Morphe Manager (no Piko bundle is required).
2. Patch the original Crack APKM (`2.2.12`, or another version experimentally).

With Morphe CLI or [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), use the `.mpp`
file from the [latest release](https://github.com/hexain99/morphe-patches/releases/latest) (or build
one locally; see **Building locally** below):

```sh
java -jar morphe-cli.jar patch -p hexain99.mpp Crack.apkm
```

#### NewX

1. Also add [Piko](https://morphe.software/add-source?github=crimera/piko) as a patch source in
   Morphe Manager, and enable pre-releases for Piko so Manager picks a `v3.13.0-dev.*` build that
   supports `12.53.0-prod.01`.
2. Patch the original NewX APKM from APKMirror, selecting patches from both Piko and this bundle.

With Morphe CLI, pass both bundles. Each `-e` enables a patch from the `-p` bundle before it, so
list each bundle's patches right after that bundle:

```sh
java -jar morphe-cli.jar patch -p piko.mpp -e "NewX: Hide new posts pill" -p hexain99.mpp -e "NewX: Custom account order" X.apkm
```

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v2026.12.3](https://github.com/hexain99/morphe-patches/releases/tag/v2026.12.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;22 patches total
<details open>
<summary>📦 Crack&nbsp;&nbsp;•&nbsp;&nbsp;19 patches</summary>
<br>

**Package name:** `com.wrtn.character`

**🎯 Supported versions:**

| 2.2.12 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Collapsible code blocks](#collapsible-code-blocks) | Makes AI reply code blocks collapsible, with a setting for their default state. |  |
| [Disable hot updates](#disable-hot-updates) | Blocks over-the-air JS updates and runs the APK bundle (or the pinned one). |  |
| [External image gallery](#external-image-gallery) | Adds "외부 이미지" to chat settings: a gallery of a story's externally hosted images from a URL template, which your AI connection can draft from the author's pinned comment and replies. |  |
| [Extract chat text](#extract-chat-text) | Adds "대화 텍스트 추출" to story chat settings to save chats as txt files. |  |
| [Extract native libraries](#extract-native-libraries) | Unpacks native libraries at install for arm64-translating x86_64 emulators. |  |
| [Fill cut-off footers](#fill-cut-off-footers) | Uses your AI connection to finish cut-off reply footers, such as status panels. Off by default per chat. |  |
| [Hide adult story chats in Recents](#hide-adult-story-chats-in-recents) | Adds "성인 스토리 최근 앱 화면 가리기" to blank adult story chats in Recents; screenshots still work. |  |
| [Hyperthymesia](#hyperthymesia) | Adds a memory plugin with rules, reminders, and background AI learning. Opt-in per chat. | • Encoder packs URL |
| [Image cache size](#image-cache-size) | Sets how much storage and memory Crack uses to keep images it has loaded. | • Disk cache size (MB)<br>• Memory cache size (MB) |
| [Inject JavaScript](#inject-javascript) | Runs a custom JS or Hermes bundle from a URL or file before Crack's bundle. | • Bundle URL<br>• Embedded bundle file |
| [Install plugins from URLs](#install-plugins-from-urls) | Adds "플러그인 관리" to Settings to install auto-updating plugins from URLs. Only install trusted ones. |  |
| [Lore injector](#lore-injector) | Adds an AI-extracted lorebook injected into chat messages, synced with 에리의 크랙 로어 인젝터. |  |
| [Pin last-known-good bundle](#pin-last-known-good-bundle) | Pins Crack to the latest verified hot update bundle for its version. | • Last-known-good bundle |
| [Quality of life](#quality-of-life) | Stops the 홈 tab from switching homes, puts 내 작품 in place of the 쿠지 tab, shows the unsafety badge on story pages, opens story thumbnails, opens the Cracker shop on the web, and keeps the default app icon. Each has a switch in the app's settings. |  |
| [Show developer tools](#show-developer-tools) | Adds the internal "개발자 도구" menu and Storybook to Settings. |  |
| [Show reply details](#show-reply-details) | Shows the turn number, letter count, time, and crackers spent under each reply in story chats. On by default, with a switch per chat. |  |
| [Spending statistics](#spending-statistics) | Adds a page to MY that charts the crackers and money you spent, with your top stories, chat modes, and extras. |  |
| [Spoof package name](#spoof-package-name) | Reports com.wrtn.character to servers even when installed under another package name. |  |
| [User note AI](#user-note-ai) | Adds AI compression and review under the user note using your own API key. |  |

</details>

<details open>
<summary>📦 NewX&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.twitter.android`

**🎯 Supported versions:**

| 12.50.0-prod.01 | 12.53.0-prod.01 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [NewX: Custom account order](#newx-custom-account-order) | Lets you reorder your logged-in accounts in the account switcher, the side menu, and the post composer's account picker. Change the order in Piko Settings > Accounts. Requires Piko's NewX patches. |  |
| [NewX: Example patch](#newx-example-patch) | Loads this bundle's extension, which logs a message when the app starts. |  |
| [NewX: Fix composer account switcher](#newx-fix-composer-account-switcher) | Fixes the composer's account switcher opening empty when the app was opened straight into a post from a link or notification. |  |

</details>

<!-- PATCHES_END -->

The block above is generated from `patches-list.json` when a release runs, so it reflects
**[v2026.12.0](https://github.com/hexain99/morphe-patches/releases/tag/v2026.12.0)**. The
generated table omits patch defaults, categories, and Crack's experimental target for other
versions:

- Crack supports `2.2.12` and experimentally supports other versions. Five selectable patches are
  off by default (`Extract native libraries`, `Fill cut-off footers`, `Hyperthymesia`,
  `Inject JavaScript`, and `Show developer tools`), and the other 12 are on by default.
  `Disable hot updates` and `Pin last-known-good bundle` are in the `Hot updates` category.
- NewX enables `NewX: Fix composer account switcher` by default, while `NewX: Custom account order`
  and `NewX: Example patch` are off by default.

### 🛠️ Building locally

Requirements:

- JDK 21
- Android SDK (`platforms;android-36` and `build-tools;36.0.0`)
- Node.js
- NDK `27.1.12297006` and CMake `3.22.1`, installed by `.agents/bin/install-crack-toolchain`, and
  the Rust toolchain pinned in `rust-toolchain.toml`, to build the Inject extension's native libraries

Build command:

```sh
./gradlew :patches:buildAndroid
```

This outputs `patches/build/libs/patches-*.mpp` and runs `checkAndroidApi` (AnimalSniffer against
Android API 26). The Gradle plugin in `palace-gradle-plugin` runs `npm ci` from
`crack/plugins/package-lock.json` (which pins `hermes-compiler` and its `hermesc`), compiles the
Palace runtime and plugins to Hermes bytecode, and packs `crack/hot-updates/lkg.json`.

Patch the resulting `.mpp` file with Morphe CLI or
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

### 🔄 Crack upstream sync & releases

The Crack patches are developed in a separate repository and synced every 3 hours
(`cron: '17 */3 * * *'`) by the `Sync Crack patches` workflow (`.github/workflows/sync_crack.yml`),
which can also be run manually. It runs `.github/scripts/sync-crack` with
[Josh](https://github.com/josh-project/josh) and the filter in `.github/crack.josh`, records the
upstream commit in `.github/crack.HEAD`, adds or rewrites Changie fragments with
`.github/scripts/crack-change-fragments.py` (a [uv](https://docs.astral.sh/uv/) script), verifies
`./gradlew :patches:buildAndroid`, pushes to `sync/crack`, opens or updates a pull request to
`main`, and runs the `Release` workflow on `sync/crack` to validate the PR without publishing.
The workflow reads the upstream URL from `CRACK_SOURCE_URL` and the OpenRouter key from
`OPENROUTER_API_KEY`.

Each run that brings changes uploads its conversation with the model as the `crack-transcript`
artifact, encrypted with [age](https://age-encryption.org) to the public key in the repository
secret `TRANSCRIPT_AGE_RECIPIENT`. To read one, run
`gh run download <run ID> -n crack-transcript` and
`age -d -i <private key file> crack-transcript.json.age`.

The filter brings `patches/src`, `extensions`, `palace-gradle-plugin`, `crack/hot-updates`
(`lkg.json` and `*/lkg.json`), and `crack/plugins` (excluding tests, scripts, `probe/`, and
`README.md` files). Do not edit those synced Crack files here; change them upstream or the next
sync will overwrite them.

Releases are managed with Changie fragments in `.changes/unreleased` and published manually by
running the `Release` workflow on `main`. See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

hexain99 Patches are licensed under the [GNU General Public License v3.0](LICENSE). See
[NOTICE](NOTICE) for project-name restrictions covering references to Morphe.
