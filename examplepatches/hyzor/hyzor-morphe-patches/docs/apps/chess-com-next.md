# Chess.com: next additions

Backlog after *Arrows in games* and *Arrows in reviews*. Ordered by payoff against effort for the
single `4.10.42-googleplay` target. Everything here is client-side; see the
[handbook](chess-com.md) for the current hooks and port notes.

## Do next

| Addition | Why | Size | Notes |
|---|---|---|---|
| **Stockfish 19 Lite** | Cuts the patch-time 80 MB engine download and the APK size; faster and lighter for phone reviews. | Medium | Do not ship Showshin's binaries; rebuild SmallNet from Stockfish 19 with the NDK, pin the archive/engine hashes in `Engines.kt`, add an engine choice, and decide whether x86_64 gets a Lite build too. |
| **Great/Brilliant/Tricky moves** | Closest thing to chess.com's paid Game Review: `!`, `!!` and `!?` marks on top of the existing local Stockfish review. | Large | Needs MultiPV 2 in `LocalAnalysisFlow`, sacrifice/trap checks, and `ReviewData`/`LichessMath` integration. Do it together with CAPS2 accuracy and Game Rating or not at all. |

## Bigger, only if wanted

- **Game Review on your computer + network finder.** Offload review to `sf-bridge` over Wi-Fi. A second
  Node.js project, LAN discovery, tokens and benchmarks; high maintenance. Keep the phone engine as the
  default.
- **Chessigma / ChessBird review sources.** In-app WebViews around external sites; more login-free
  sources, but they break when the sites change and cannot work with root mounting.
- **Offline Tactical Coach + translated settings.** Strong feature, but several hundred lines of
  commentary logic and 10 language tables to keep current; port only if translation upkeep is acceptable.

## Deliberately not worth porting

- **Discord Rich Presence** — OAuth PKCE and a websocket in a chess app; niche.
- **Account switcher** — ~1,300 lines of Keystore vault, and Chess.com's terms discourage multi-account.
- **Global Crash Handler / App logs** — support tooling with root-mount caveats; add logs only if bug
  triage becomes a real problem.
- **Levy blunder avatar** — a bundled meme drawable and Compose avatar hook; not a feature.
- **Board move-dot and highlight customization** — fights the existing board-colors / stock-theme split.

## Ground rules for each addition

1. Port Showshin-shaped work into this repo's single-target style; no `runCatching` version fallbacks.
2. Keep the patch thin and put behavior, settings and state in `extensions/chesscom`.
3. Add the `Features` marker and settings row in the same change, or the switch silently disappears.
4. Record hooks, limits and device checks in [chess-com.md](chess-com.md); add or update the device flow.
5. Credit Showshin (GPL-3.0) in file headers, `NOTICE` and `docs/credits.md` for anything ported.
