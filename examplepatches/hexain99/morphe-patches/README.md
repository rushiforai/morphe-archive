# 🧩 hexain99 Patches

Patches for use with [Morphe](https://github.com/MorpheApp/morphe-documentation), targeting
**Crack** (`com.wrtn.character`) and **NewX** (`com.twitter.android`).

## ❓ About

### Crack (`com.wrtn.character`)

Standalone patches for Crack APKM (split APK) builds, targeting the version in the
[patches list](#-patches-list) with experimental support for other versions. Most features run as
JavaScript plugins on the embedded Palace runtime (`globalThis.palace`), backed by a native
extension in `extensions/inject`.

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

Piko must also support the NewX version you patch. If its stable release doesn't support a version
in the [patches list](#-patches-list) yet, enable pre-releases for Piko.

### How to use these patches

Add this repository as a patch source in Morphe Manager, or use the URL
`https://github.com/hexain99/morphe-patches`:

<a href="https://morphe.software/add-source?github=hexain99/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

#### Crack

1. Add this repository as a patch source in Morphe Manager (no Piko bundle is required).
2. Patch the original Crack APKM in the version from the [patches list](#-patches-list), or another
   version experimentally.

With Morphe CLI or [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), use the `.mpp`
file from the [latest release](https://github.com/hexain99/morphe-patches/releases/latest) (or build
one locally; see **Building locally** below):

```sh
java -jar morphe-cli.jar patch -p hexain99.mpp Crack.apkm
```

#### NewX

1. Also add [Piko](https://morphe.software/add-source?github=crimera/piko) as a patch source in
   Morphe Manager, with pre-releases enabled if its stable release doesn't support your NewX version.
2. Patch the original NewX APKM from APKMirror, selecting patches from both Piko and this bundle.

With Morphe CLI, pass both bundles. Each `-e` enables a patch from the `-p` bundle before it, so
list each bundle's patches right after that bundle:

```sh
java -jar morphe-cli.jar patch -p piko.mpp -e "NewX: Hide new posts pill" -p hexain99.mpp -e "NewX: Custom account order" X.apkm
```

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v2026.12.11](https://github.com/hexain99/morphe-patches/releases/tag/v2026.12.11)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;26 patches total
<details open>
<summary>📦 Crack&nbsp;&nbsp;•&nbsp;&nbsp;24 patches</summary>
<br>

**Package name:** `com.wrtn.character`

**🎯 Supported versions:**

| 2.2.13 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [C4 · Crack Chat arChiving Cabinet](#c4-crack-chat-archiving-cabinet) | A port of the C4 userscript. Adds "대화 HTML로 보관" to chat settings to save a chat, with its pictures and memory, as an HTML file that reads offline. |  |
| [Chat mode prompts](#chat-mode-prompts) | Adds a prompt you write for each chat mode to messages sent in that mode, then removes it from the chat. |  |
| [Collapsible code blocks](#collapsible-code-blocks) | Makes AI reply code blocks collapsible, with a setting for their default state. |  |
| [Disable hot updates](#disable-hot-updates) | Blocks over-the-air JS updates and forced Google Play updates, and runs the APK bundle (or the pinned one). |  |
| [Disable native memory](#disable-native-memory) | Adds a switch to story chats' 요약 메모리 screen that turns Crack's own summary memory off, by wiping it every time Crack updates it. On until you turn it off in a chat. |  |
| [External image gallery](#external-image-gallery) | Adds "외부 이미지" to chat settings and the menu of a story's page: a gallery of a story's externally hosted images from a URL template, which your AI connection can draft from the author's pinned comment and replies. |  |
| [Extract chat text](#extract-chat-text) | Adds "대화 텍스트 추출" to story chat settings to save chats as txt files. |  |
| [Extract native libraries](#extract-native-libraries) | Unpacks native libraries at install for arm64-translating x86_64 emulators. |  |
| [Fill cut-off footers](#fill-cut-off-footers) | Uses your AI connection to finish cut-off reply footers, such as status panels. Off by default per chat. |  |
| [Hide adult story chats in Recents](#hide-adult-story-chats-in-recents) | Adds "성인 스토리 최근 앱 화면 가리기" to blank adult story chats in Recents; screenshots still work. |  |
| [Hyperthymesia](#hyperthymesia) | Adds a memory plugin with rules, reminders, and background AI learning. Opt-in per chat. | • Encoder packs URL |
| [Image cache size](#image-cache-size) | Adds "이미지 캐시" to the app's settings to choose how much storage Crack uses to keep images it has loaded and to clear them, and sets how much memory it uses. | • Memory cache size (MB) |
| [Inject JavaScript](#inject-javascript) | Runs a custom JS or Hermes bundle from a URL or file before Crack's bundle. | • Bundle URL<br>• Embedded bundle file |
| [Install plugins from URLs](#install-plugins-from-urls) | Adds "플러그인 관리" to Settings to install auto-updating plugins from URLs. Only install trusted ones. |  |
| [Lore injector](#lore-injector) | Adds an AI-extracted lorebook injected into chat messages, synced with 에리의 크랙 로어 인젝터. |  |
| [Pin last-known-good bundle](#pin-last-known-good-bundle) | Pins Crack to the latest verified hot update bundle for its version. | • Last-known-good bundle |
| [Quality of life](#quality-of-life) | Makes small improvements across Crack, with settings under "편의 기능" in the app's settings. |  |
| [RE-Member](#re-member) | Gives the AI the long-term memories that fit your message, and uses your AI connection to rewrite Crack's chat summaries. Off by default. |  |
| [Show developer tools](#show-developer-tools) | Adds the internal "개발자 도구" menu and Storybook to Settings. |  |
| [Show reply details](#show-reply-details) | Shows the turn number, letter count, time, and crackers spent under each reply in story chats. On by default, with a switch per chat. |  |
| [Spending statistics](#spending-statistics) | Adds a page to MY that charts the crackers and money you spent, with your top stories, chat modes, and extras, and lists when the crackers you have left expire. |  |
| [Spoof package name](#spoof-package-name) | Reports com.wrtn.character to servers even when installed under another package name. |  |
| [User note AI](#user-note-ai) | Adds AI compression and review under the user note using your own API key. |  |
| [Wiki index](#wiki-index) | Gives the AI the parts of a story's wiki that fit your message, in the chats where you turn it on. |  |

</details>

<details open>
<summary>📦 NewX&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.twitter.android`

**🎯 Supported versions:**

| 12.50.0-prod.01 | 12.53.0-prod.01 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [NewX: Custom account order](#newx-custom-account-order) | Lets you reorder your logged-in accounts in the account switcher, the side menu, and the post composer's account picker. Change the order in Piko Settings > Accounts. Requires Piko's NewX patches. |  |
| [NewX: Fix composer account switcher](#newx-fix-composer-account-switcher) | Fixes the composer's account switcher opening empty when the app was opened straight into a post from a link or notification. |  |

</details>

<!-- PATCHES_END -->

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
