<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/readme/contributing-banner-dark.svg">
  <img src=".github/readme/contributing-banner-light.svg" alt="Contributing to Jigar Morphe" width="820">
</picture>

<br/>

[![JDK 21](https://img.shields.io/badge/JDK-21-0ea5e9?style=for-the-badge&labelColor=0d1117)](https://adoptium.net/)
[![Spotless](https://img.shields.io/badge/headers-Spotless-8b5cf6?style=for-the-badge&labelColor=0d1117)](#copyright-headers-spotless)
[![Audit](https://img.shields.io/badge/gate-tools%2Faudit.py-14b8a6?style=for-the-badge&labelColor=0d1117)](#auditing--testing)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0%20%2B%20NOTICE-22c55e?style=for-the-badge&labelColor=0d1117)](LICENSE)

<br/>

[**Setup**](#development-setup) · [**Layout**](#repository-layout) · [**Patch Rules**](#patch-guidelines) · [**Spotless**](#copyright-headers-spotless) · [**Testing**](#auditing--testing) · [**Commits**](#commit-convention) · [**License**](#code-origin--licensing)

<br/><br/>

<img src=".github/readme/contributing-flow.svg" width="800" alt="Contribution workflow: Fork & Branch -> Write Patch -> Audit & Spotless -> CLI & Device -> Open PR">

</div>

> [!TIP]
> Using an AI coding agent to write or review code? Hand it this file first so every check (`tools/audit.py` + `./gradlew spotlessCheck`) passes on the first push.

&nbsp;

## <img src=".github/readme/icons/requests.svg" height="28" align="absmiddle" alt=""> Before you start

1. **Search first** — check [open issues](https://github.com/official-Arvind/Jigar-Morphe/issues) and [pull requests](https://github.com/official-Arvind/Jigar-Morphe/pulls) so work isn't duplicated.
2. **Discuss big changes** — open a [feature request](https://github.com/official-Arvind/Jigar-Morphe/issues/new/choose) before building a full patch set for a new app. Bug fixes and version bumps can go straight to a PR.
3. **Stay in scope** — client-side ad/tracker removal, UI/AMOLED upgrades, privacy controls, and local utilities are welcome. Server-enforced paywalls, cloud quotas, and copyrighted APKs are out of scope.

&nbsp;

## <img src=".github/readme/icons/install.svg" height="28" align="absmiddle" alt=""> Development setup

| Requirement | Notes |
|---|---|
| **JDK 21** | CI builds with Temurin Java 21 |
| **Android SDK** | Set `ANDROID_HOME` or `sdk.dir` in `local.properties` |
| **Python 3** | Runs `tools/audit.py` and README/docs generators |
| **GitHub Token (`read:packages`)** | Export `GITHUB_ACTOR` and `GITHUB_TOKEN` (Morphe artifacts live on GitHub Packages) |
| **[Morphe Desktop CLI](https://github.com/MorpheApp/morphe-desktop)** | For headless `--validate` and dry-run APK patching |

```bash
git clone https://github.com/official-Arvind/Jigar-Morphe.git
cd Jigar-Morphe
./gradlew :patches:buildAndroid
```

Compiled bundles are written to `patches/build/libs/patches-*.mpp`.

&nbsp;

## <img src=".github/readme/icons/apps.svg" height="28" align="absmiddle" alt=""> Repository layout

```text
Jigar-Morphe/
├── patches/src/main/kotlin/app/
│   ├── jigar/patches/universal/       # Shared & universal patches (menu, ads, clone, GmsCore)
│   └── <slug>/patches/
│       ├── shared/Constants.kt        # Target package, icon color & supported versions (max 2)
│       └── <feature>/*Patch.kt        # App-specific bytecode & resource patches
├── extensions/extension/src/main/java/app/
│   ├── jigar/extension/               # Shared extension runtime, MenuInfo.java, JigarLog.java
│   └── linkedin/extension/            # HostPages.java & unified Jigar Morphe menu engine
├── spotless/                          # GPL-3.0 + NOTICE copyright header templates & exemptions
├── assets/icons/<package>.png|svg     # 256×256 PNG or SVG app icon
├── docs/apps/<slug>.md                # Plain-English app docs + auto-generated patch table
├── apps.json                          # Master app catalog driving README & docs/apps/*.md
└── tools/audit.py                     # Automated repository integrity gate
```

&nbsp;

## <img src=".github/readme/icons/build.svg" height="28" align="absmiddle" alt=""> Patch guidelines

- **Disabled patches do nothing:** When a toggle is off in the Jigar Morphe menu, the app must behave identically to stock — zero UI changes, zero background work.
- **Clean fingerprints:** Never hardcode obfuscated class/method/field names when a string, literal, or structural filter works. Every fingerprint (except `matchAll()`) must match uniquely.
- **Max 2 versions per app:** Keep only the 2 newest verified targets in `Constants.kt` (`tools/audit.py` enforces this).
- **Root Mount safe:** Avoid relying solely on manifest additions for UI; use Dialog-mode fallback and `MenuInfo.flags(context)` so Root Mount installs work identically to Standard installs.
- **Concise metadata:** Patch descriptions must stay **≤ 150 characters**. Apps with **8+ patches** must group every patch under a category (no single-patch categories); apps with fewer than 8 patches stay flat.
- **Own-ads guard:** If an app has its own ad patch under `patches/ads/`, add its package name to `APPS_WITH_OWN_AD_REMOVAL` in `RemoveAdsAndTrackersPatch.kt`.
- **Java extension rules:** Stay `minSdk`-safe (`Collections.sort(...)`), copy neighbor `LayoutParams` + margins when injecting menu rows, register every `app.jigar.menu.<flag>` in `MenuInfo.java`, and use `JigarLog.note(...)` **only for failures** (`JigarLog.debug(...)` for routine paths).

### New app checklist

- [ ] `patches/src/main/kotlin/app/<slug>/patches/shared/Constants.kt` + feature patches
- [ ] Status row(s) in `MenuInfo.java` (and settings page in `HostPages.java` if needed)
- [ ] App icon at `assets/icons/<package>.png` (256×256) or `.svg`
- [ ] Entry in `apps.json` + app name added to `description` in `patches/build.gradle.kts`
- [ ] User-friendly app page at `docs/apps/<slug>.md` (plain English — no internal class or hook names!)

&nbsp;

## <img src=".github/readme/icons/license.svg" height="28" align="absmiddle" alt=""> Copyright headers (Spotless)

Every Kotlin (`.kt`) and Java (`.java`) source file carries an automatic **GPL-3.0 + Section 7 NOTICE** copyright header enforced in CI via **Spotless**:

```bash
# Check all source files
./gradlew spotlessCheck

# Automatically apply missing or outdated headers
./gradlew spotlessApply
```

- Header templates live in `spotless/copyright-kotlin.txt` and `spotless/copyright-block.txt`.
- If you port a file from another GPL-3.0 project and must keep its original upstream header intact, add its path to `spotless/header-exempt.txt` and credit the source in [`NOTICE`](NOTICE).

&nbsp;

## <img src=".github/readme/icons/menu.svg" height="28" align="absmiddle" alt=""> Auditing & testing

Run all checks before opening a PR:

```bash
# 1. Repository & bundle integrity audit (must print "audit: clean")
python3 tools/audit.py

# 2. Copyright header check
./gradlew spotlessCheck

# 3. Compile patch bundle
./gradlew :patches:buildAndroid

# 4. Headless CLI validation against target APK
java -Xmx2g -jar morphe-desktop-all.jar patch \
  --patches=patches/build/libs/patches-*.mpp \
  -e "<Patch Name>" --exclusive --unsigned \
  -o patched.apk base.apk
```

Then install and verify live on a real Android device, stating clearly in your PR what was CLI-patched and live-verified (Standard vs. Root Mount).

&nbsp;

## <img src=".github/readme/icons/faq.svg" height="28" align="absmiddle" alt=""> Commit convention

Commits follow **[Conventional Commits](https://www.conventionalcommits.org/)** and drive automated `semantic-release` versioning, `CHANGELOG.md`, and `.mpp` releases with GitHub build provenance:

| Prefix | Example | Release bump |
|---|---|---|
| `feat(<app>):` | `feat(chess): add opening book and PGN export` | **Minor** (`1.x.0`) |
| `fix(<app>):` | `fix(voidcaller): unlock lifetime tier` | **Patch** (`1.0.x`) |
| `perf(<app>):` | `perf(photos): reduce queue memory usage` | **Patch** (`1.0.x`) |
| `bump(<app>):` | `bump(linkedin): support 4.1.1283` | **Patch** (`1.0.x`) |
| `docs:` / `chore:` / `refactor:` | `docs: update README and contributing guide` | None (CI audit + build only) |

Do not hand-edit `CHANGELOG.md`, `patches-bundle.json`, `patches-list.json`, or the `version` in `gradle.properties` — CI regenerates them automatically on release.

&nbsp;

## <img src=".github/readme/icons/disclaimer.svg" height="28" align="absmiddle" alt=""> Code origin & licensing

- Submit only original work you hold rights to (or properly attributed GPL-3.0 compatible ports listed in [`NOTICE`](NOTICE) and `spotless/header-exempt.txt`).
- Output from AI or code-generation tools is treated as your own work — you are responsible for auditing and testing every line.
- By contributing, you agree your contributions are licensed under the **[GNU General Public License v3.0](LICENSE)** with the Additional Terms in **[`NOTICE`](NOTICE)** (Section 7(b) mandatory attribution, Section 7(c) anti-misrepresentation, and Section 7(e) trademark restrictions).
- Please follow our **[Code of Conduct](CODE_OF_CONDUCT.md)** and **[Security Policy](SECURITY.md)**.

---

<p align="center">
  <a href="README.md">← Back to README</a> ·
  <a href="SECURITY.md">Security</a> ·
  <a href="CODE_OF_CONDUCT.md">Code of Conduct</a> ·
  <a href="NOTICE">NOTICE</a>
</p>
