<div align="center">

<h1>Showshin's Patches</h1>

<p>
  <strong>Morphe patches for Chess.com Android (4.10.40+)</strong><br>
  Faster offline Stockfish 19 · CAPS2 Accuracy &amp; Game Rating · Tactical Coach · AMOLED Black · 10 Languages
</p>

<p>
  <a href="https://github.com/Showshin/Showshin-Patches/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/Showshin/Showshin-Patches?style=flat&amp;label=Release&amp;labelColor=2A2825&amp;color=81B64C&amp;logo=chessdotcom&amp;logoColor=81B64C"></a>
  <a href="https://github.com/Showshin/Showshin-Patches/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/Showshin/Showshin-Patches/total?style=flat&amp;label=Downloads&amp;labelColor=2A2825&amp;color=3A3733&amp;logo=github&amp;logoColor=A5A29C"></a>
  <a href="https://github.com/Showshin/Showshin-Patches/commits/main"><img alt="Updated" src="https://img.shields.io/github/last-commit/Showshin/Showshin-Patches?style=flat&amp;label=Updated&amp;labelColor=2A2825&amp;color=3A3733"></a>
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/github/license/Showshin/Showshin-Patches?style=flat&amp;label=License&amp;labelColor=2A2825&amp;color=3A3733"></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=Showshin/Showshin-Patches"><img alt="Add to Morphe — One-Click Install" src="https://img.shields.io/badge/Morphe-One--Click%20Install-81B64C?style=for-the-badge&amp;labelColor=2A2825&amp;logo=android&amp;logoColor=81B64C"></a>
  <a href="https://github.com/Showshin/Showshin-Patches/releases/latest"><img alt="Releases & Changelog" src="https://img.shields.io/badge/GitHub-Releases%20%26%20Changelog-3A3733?style=for-the-badge&amp;labelColor=2A2825&amp;logo=github&amp;logoColor=FFFFFF"></a>
</p>

</div>

| Engine | Game Review | Coach & Puzzles | Look & Feel |
| :---: | :---: | :---: | :---: |
| **Stockfish 19** Full + Lite (~2 MB) | **6 Sources** · CAPS2 · Game Rating | **Offline Coach** (10 langs) + Lichess Puzzles | **AMOLED Black** + Custom Highlights + Arcade |

---

## Install

<p>
  <a href="https://morphe.software/add-source?github=Showshin/Showshin-Patches"><img alt="Add to Morphe Manager" src="https://img.shields.io/badge/Add%20to%20Morphe-One--Click%20Install-81B64C?style=flat&amp;labelColor=2A2825&amp;logo=android&amp;logoColor=81B64C"></a>
  <a href="https://github.com/Showshin/Showshin-Patches/releases/latest"><img alt="Latest Release" src="https://img.shields.io/badge/GitHub-Latest%20Release-3A3733?style=flat&amp;labelColor=2A2825&amp;logo=github&amp;logoColor=FFFFFF"></a>
  <a href="CHANGELOG.md"><img alt="Changelog" src="https://img.shields.io/badge/Docs-Changelog-3A3733?style=flat&amp;labelColor=2A2825&amp;logo=readthedocs&amp;logoColor=A5A29C"></a>
</p>

1. **Add source** to [Morphe](https://morphe.software) Manager using the badge above, or paste into **Sources**:
   ```text
   https://raw.githubusercontent.com/Showshin/Showshin-Patches/main/patches-bundle.json
   ```
2. **Patch Chess.com `4.10.40-googleplay`** (or newer supported builds) using a full/universal APK or `.apkm` bundle containing `lib/arm64-v8a` (or `lib/armeabi-v7a` on 32-bit devices).
3. **Sign in** with email/username and password, or with Google via **MicroG-RE** (see [Notes](#notes)).

> [!IMPORTANT]
> Do not patch a standalone split `base.apk` without native libraries (`lib/arm64-v8a` / `lib/armeabi-v7a`).

---

## Game Review — 6 Sources, One Screen

Pick which sources appear under **More → Showshin's Patches → Game Review**. Selecting a single source opens it directly without the chooser dialog; reviews are saved locally for instant reopening.

| Source | Runs | Move Marks | Accuracy & Rating | Login |
|---|---|---|---|---|
| **Phone Stockfish 19** *(Lite / Full)* | 100% Offline | `!!` `!` `!?` `★` `✓` `?!` `?` `✕` `??` | **CAPS2 all-Elo** + native **Game Rating** | None |
| **PC Stockfish 19** *(`sf-bridge`)* | LAN / Remote Host | `!!` `!` `!?` `★` `✓` `?!` `?` `✕` `??` | **CAPS2 all-Elo** + native **Game Rating** | Bridge token |
| **Lichess** | Server / Analysis Board | Lichess (`?!` `?` `??` + `✕` / Book) | Lichess scale | Optional |
| **Chessigma** | Full-screen WebView | Chessigma | Chessigma | None |
| **ChessBird** | Full-screen WebView *(SF 18 WASM)* | ChessBird | ChessBird | None |
| **Chess.com** | Official Server | Native | Native | Chess.com |

### Chess.com-Aligned Accuracy, Game Rating & Move Labels

Designed to match Chess.com's official Game Review as closely as possible — offline on your phone or over `sf-bridge` on PC:

| Metric / Mark | How it works |
|---|---|
| **CAPS2-Aligned Accuracy** | Elo-scaled Expected Points + power mean (`p = 0.5`), skipping forced moves — calibrated across **368–3401 Elo** to stay within **~2–3% of Chess.com's official accuracy**. |
| **Native Game Rating (Elo)** | Fills Chess.com's own built-in **Game Rating** row per time control (`bullet` / `blitz` / `rapid` / `daily`), anchored to player Elo when present and rounded to the nearest `50`. |
| **`!!` Brilliant** | Pin-aware SEE sacrifice check + 4-ply PV short-trade filter + Pass 2 `600k`-node confirmation; excludes trapped pieces and promotions while keeping true attacking, declined, and mating sacrifices. |
| **`!` Great** | MultiPV 2 only-move gap + losing→equal `outcomeFlip`, only-refutation & narrow check-escape detection; excludes M1, forced moves, recaptures, simple retreats, and non-saving free captures. |
| **`!?` Tricky *(Beta)*** | Strictly `Good / Inaccuracy` (`0.02–0.10` EP loss, matching Chess.com's Dec 15, 2026 release) with parallel 4-motif trap verification (poisoned bait, narrow-defense fork, mate threat, hidden trap) and quiet-defense weighting. |
| **`✕` Miss & Core Marks** | Full Chess.com Expected Points bands for **Best**, **Excellent**, **Good**, **Book**, **Inaccuracy**, **Mistake**, **Miss** *(missing opponent blunder punishments or unique winning moves while staying playable)*, and **Blunder**. |

**Local Stockfish 19 Engine & Offline Coach:**
- **Stockfish 19 Lite (~2 MB SmallNet) + Full:** bundled together on `arm64-v8a`; Lite auto-scales up to **6 parallel workers** with **Guided Backward Chunking**, a **60s warm engine pool** (`0 ms` repeat start), warm transposition table, `0 ms` forced-move shortcuts, and pipelined **Lichess Cloud Eval** with in-memory LRU cache.
- **Offline Tactical Coach:** built directly into Game Review (`< 1 ms/game`), covering 20+ tactical motifs, board highlights, and all **13 native animated expressions** in **10 languages**.

---

## Patches (34)

Everything is configurable under **More → Showshin's Patches** with live 10-language switching (**Auto**, EN, VI, RU, ES, ZH, PT, FR, DE, HI, ID).

### Analysis, Training & Accounts

| Patch | Highlights | Mode |
|---|---|---|
| **Unlimited Game Review** | 6 sources, local cache, CAPS2 accuracy, native Game Rating, Offline Tactical Coach | `Offline / Online` |
| **Great & Brilliant Moves** | `!!` Brilliant, `!` Great, `!?` Tricky (Beta), saved brilliant list | `MultiPV 2 + SEE` |
| **Stockfish Analysis** | Custom-color & opacity multi-PV arrows, eval bar, and opt-in **Show against bots** (player-turn filtered) | `Offline · Fair-play gated` |
| **PC Stockfish & Network Scan** | Offload to PC / Node.js host ([`bridge/`](bridge/README.md)), `batch 1` WAN chunking, subnet discovery & benchmark | `LAN / Remote` |
| **Lichess Puzzles + Sync Elo** | Millions of offline puzzles in Chess.com's UI, local Glicko-2, Lichess login & one-tap Elo sync | `Offline packs` |
| **Account Switcher** | Long-press Home avatar to switch local accounts · **Android Keystore AES-256-GCM** · no passwords saved · 24h check | `100% Local` |
| **Google Sign-in (MicroG-RE)** | Restores Google login on non-root patched/cloned installs; untouched on root mounts | `Non-root` |

### Theme, Board & Visuals

| Patch | Highlights | Default |
|---|---|---|
| **AMOLED Black** | Pure `#000000` black across Chess.com and every Showshin's Patches screen | `Off` *(Board & Look)* |
| **Arcade Animations** | Full web-matched Arcade effects, legal-move dots & capture rings (incl. `v2` Rated Puzzles), per-square outlines | `On` |
| **All-Square Coordinates** | Subtle `a1–h8` notation on all 64 squares underneath pieces; flips live with board | `Off` *(Board & Look)* |
| **Arrows in Games, Puzzles & Reviews** | Draw arrows & highlights in live, bot/coach, puzzles (Rated/Lichess, Daily, Learning, Battle), and review/analysis boards | `On` |
| **Board, Accent & Themes** | **Unlock all themes**, custom accent & board colors *(Off by default)*, **Move highlights** (Last move / Selected / Check), and **Legal-move dots** | `Configurable` |
| **Custom Home & Bottom Bar** | Reorder/hide Home sections and customize bottom navigation tabs | `Configurable` |

### Unlocks, Privacy & Utilities

| Category | Included Patches |
|---|---|
| **Unlocks** | **Unlock all bots** · **Unlimited Play Coach** · **Unlock Premium content** · **Time controls under a minute** (down to 10s) · **Clone Chess.com** (`com.chess.showshin`) |
| **Network & Privacy** | **Prefer IPv4** (fixes 10–50s broken-IPv6 stalls) · **Disable telemetry** (AppsFlyer, Facebook AppEvents, Firebase Analytics/Performance/Crashlytics) · **Disable `FLAG_SECURE`** (screenshots) · **No ads** · **No rating prompts** · **Hide Premium clutter** · **Limits as toasts** |
| **Social & Tools** | **Discord Rich Presence** (on-device OAuth2 + PKCE) · **Global Crash Handler** · **App logs** · In-app **Report a bug / Request a feature** with auto-attached logs |

---

## Notes

> [!NOTE]
> **Fair play:** This bundle is strictly for post-game analysis (Game Review, analysis boards, finished games) and offline training. It adds no engine assistance during live games against human opponents; a fair-play gate blocks analysis while a live game is on screen.

<details>
<summary><strong>Signing in after patching</strong></summary>

Non-root patched and cloned installs use a new APK signature, so Google/Facebook/Apple native sign-in won't authenticate directly unless you root-mount over the stock APK or use **MicroG-RE**:
- **Email / Password:** Add a password to your Chess.com account once at [chess.com](https://www.chess.com) (**Settings → Account**), then log in with email/username and password.
- **Google Sign-in:** Works on non-root builds with **MicroG-RE** installed (via the included `Google sign-in` patch).
- **Root mount:** Leaves native Google Play Services sign-in untouched automatically.

</details>

<details>
<summary><strong>Account Switcher ToS notice</strong></summary>

Chess.com's Terms of Service allow **one account per person** unless approved; keeping or switching between many accounts is strongly discouraged. Sessions stay 100% local in `no_backup` encrypted with **Android Keystore (AES-256-GCM)**, and passwords (`pref_password`) are never saved.

</details>

<details>
<summary><strong>Root mount limitations</strong></summary>

Android keeps the stock app's manifest on a root mount, so **Showshin's Patches** and Lichess login open in a dialog there. Separate screens (App logs, Crash screen, Discord login, and Lichess/Chessigma/ChessBird in-app WebViews) require a normal non-root install.

</details>

---

## Build & Testing

Requires **JDK 17**, **Android SDK** (`ANDROID_HOME`), and GitHub Packages credentials with `read:packages` (`gpr.user`/`gpr.key` in `~/.gradle/gradle.properties` or `GITHUB_ACTOR`/`GITHUB_TOKEN` environment variables):

```bash
./gradlew :patches:clean :patches:buildAndroid :patches:generatePatchesList
```

The built bundle is written to `patches/build/libs/patches-<version>.mpp` and updates `patches-list.json`.

> [!TIP]
> **Testing on Soalth** &nbsp;<a href="https://github.com/Showshin/Soalth"><img alt="Soalth" src="https://img.shields.io/badge/Soalth-Android%20Emulator%20Studio-81B64C?style=flat&amp;labelColor=2A2825&amp;logo=rust&amp;logoColor=FFFFFF"></a><br>
> Runtime UI, patch verification, and regression testing are built and tested on [**Soalth**](https://github.com/Showshin/Soalth) — my minimalist, high-performance Android Emulator Studio built with Rust, Tauri 2, and React.

---

## Contributing

Bug reports, translations, and pull requests are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md) for build/verification steps and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for community guidelines. Use [GitHub Issues](https://github.com/Showshin/Showshin-Patches/issues) (or **More → Showshin's Patches → Report a bug** in-app to auto-attach logs).

---

## License

This project is open source and licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

If you fork, redistribute, or reuse code from **Showshin's Patches**, you must:
- Credit **Showshin** and link back to [Showshin/Showshin-Patches](https://github.com/Showshin/Showshin-Patches).
- Keep the original copyright and license notices intact.
- Distribute your modified or derivative work under the same **GPL-3.0** license with full source code available.

## Credits

- Built upon [Quwi's Patches](https://github.com/quwi26/Quwis-Patches) (GPL-3.0) and [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches) (GPL-3.0).
- Includes contributions originally ported from [Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0), [hyzor-morphe-patches](https://github.com/hyzor/hyzor-morphe-patches) (GPL-3.0), and [ArchiveTune](https://github.com/rukamori/ArchiveTune) (GPL-3.0).
- Uses official [Stockfish 19](https://stockfishchess.org/) binaries verified by SHA-256, [Chessigma](https://www.chessigma.com/) public API, and [ChessBird](https://www.chessbird.online/) for in-app reviews.
