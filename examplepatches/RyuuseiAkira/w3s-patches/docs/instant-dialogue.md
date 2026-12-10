# Instant dialogue

- **Patch name:** `Instant dialogue`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`instantDialogue`, off by default in Settings)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`InstantDialoguePatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/InstantDialoguePatch.kt)

## What It Does

Renders Lynx mascot speech bubbles, lesson intros, and Advent activity dialogues immediately at full length instead of waiting for character-by-character typewriter animation and punctuation pauses.

## How It Works

Guards the `enabled` flag passed into the `TypewriterDialog` hook (`6f8c31883e603a78.js` on `1.0.11`, `af71f25df3e2a809.js` on `1.0.8`) with `!AkiraRuntime.enabledExpr("instantDialogue") && ...`, causing the hook's built-in non-animated path to display the full dialogue string on initial mount.
