# Chess X0R — Third-Party Notices & Open-Source Attributions

`KazeXor Chess X0R` is distributed under the **GNU General Public License v3.0 (GPL-3.0)** in compliance with all upstream Morphe and community Chess.com patch repositories.

## Upstream GPL-3.0 Chess.com Patch Repositories

1. **`ImNoammm/Noams-Morphe-Patches`** (GPL-3.0) — https://github.com/ImNoammm/Noams-Morphe-Patches
   - Core Chess.com Morphe patch architecture, AMOLED black, Accent color, Board colors, Customize Home/Bottom bar, Arrows in games, Blindfold mode, Lichess Puzzles, Unlimited Game Review, Stockfish analysis, Time controls under a minute, Arcade animations, Limits as toasts, No ads, No rating prompts, Hide Premium-only content, and Clone package.
2. **`hyzor/hyzor-morphe-patches`** (GPL-3.0) — https://github.com/hyzor/hyzor-morphe-patches
   - Chess.com `4.10.33-googleplay` bytecode fingerprint updates (PR #123), per-ABI Stockfish binary bundling (`arm64-v8a` & `x86_64`, PR #119), empty-keystore TLS trust fix (PR #121), and "Use app's board theme" customization.
3. **`PrathxmOp/Prathxm-Patches`** (GPL-3.0) — https://github.com/PrathxmOp/Prathxm-Patches
   - All-square coordinates, Keep screen on, Global Crash Handler, Move speech TTS, Stockfish Elo control concepts, Top-bar long-press Quick Menu, and `ONLINE_GAME_ACTIVITIES` live-match fair-play guard.
4. **`quwi26/Quwis-Patches`** (GPL-3.0) — https://github.com/quwi26/Quwis-Patches
   - Arrows in Game Review (`ArrowsBar`/`ArrowsChip`), Great and Brilliant moves local classification, Game Review on PC via LAN `sf-bridge` (`NetEngine`, `BridgeSettings`, `BridgeBenchmark`), LAN subnet auto-discovery (`BridgeDiscovery`), In-app logs (`AppLog`, `LogsActivity`), Opt-in Discord Rich Presence (`DiscordAuth` PKCE + Gateway), Fix EMUI adaptive launcher icon, and reflective `GameAnalysisPermissions` compatibility.
5. **`salmanbappi/Quwis-Patches`** (GPL-3.0) — https://github.com/salmanbappi/Quwis-Patches
   - Lichess Cloud Eval + Syzygy Endgame Tablebase + Chess-API / Stockfish Online failover engine (`ApiEngine`).
6. **`VenusIsJaded/Prathxm-Patches`** (GPL-3.0) — https://github.com/VenusIsJaded/Prathxm-Patches
   - Cross-verification baseline for Chess.com patch signatures.

## Upstream Engines & Datasets

- **Stockfish 19** (GPL-3.0) — https://github.com/official-stockfish/Stockfish — Bundled at patch time as `lib/<abi>/libstockfish.so` strictly for post-game / archived / standalone analysis and local Game Review.
- **Lichess Puzzle Database & Opening/Tablebase APIs** (CC0 1.0 Public Domain / AGPL-3.0 server APIs) — https://database.lichess.org/ / https://lichess.org/.

## Framework Notice

Compatible with **Morphe** (`MorpheApp/morphe-patcher`, GPL-3.0 with Section 7c Project Name Restriction). `KazeXor Patches` / `Chess X0R` is an independent derivative project and is not affiliated with, endorsed by, or authored by the Morphe project or Chess.com.
