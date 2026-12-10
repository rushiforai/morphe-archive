# Default start tab

- **Patch name:** `Default start tab`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Option:**
  - `startTab` (`String`, default `"/home"`, values `/home` Home, `/duel` Code Duel, `/daily-quests` Daily Quests, `/league` League, `/profile` Profile, `/advent` Advent) — Initial cold-start destination for authenticated sessions; also configurable inside **Settings → Akira patches** (`defaultStartTab.route`).
- **Runtime toggle:** Settings → Akira patches (`defaultStartTab` + start route selector; applies on cold app launch / reload)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`DefaultStartTabPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/DefaultStartTabPatch.kt)

## What It Does

Lets you choose which tab W3Schools opens on when launching while signed in—jumping straight into **Code Duel** (`/duel`), **Daily Quests** (`/daily-quests`), **League** (`/league`), **Profile** (`/profile`), **Advent** (`/advent`), or **Home** (`/home`). Unauthenticated welcome and sign-in flows are left completely untouched.

## How It Works

1. Targets the cold-start index route chunk (`e5aa368ba25039f6.js`, identical on both `1.0.11` and `1.0.8`), where `fetchAuthSession()` redirects authenticated sessions via `e.replace("/home")`.
2. Replaces `e.replace("/home")` with a runtime-checked redirect gated by `AkiraRuntime.enabledExpr(KEY_DEFAULT_START_TAB, true)` that reads `defaultStartTab.route` via `AkiraRuntime.stringExpr(...)`.
3. Validates the resolved route against an inline allowlist (`{"/home", "/duel", "/daily-quests", "/league", "/profile", "/advent"}`), safely falling back to `"/home"` if an invalid route string is ever imported via JSON settings backup.
