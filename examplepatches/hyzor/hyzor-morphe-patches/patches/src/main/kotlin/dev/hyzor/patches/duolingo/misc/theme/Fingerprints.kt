/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches:
 * https://github.com/hxreborn/morphe-patches
 * patches/src/main/kotlin/app/morphe/patches/duolingo/misc/theme/Fingerprints.kt
 */
package dev.hyzor.patches.duolingo.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal

private const val OPAQUE = 0xff000000L
private const val SCRIM = 0xcc000000L
private const val CARD_TINT = 0x66000000L
private const val DARK_PAGE_RGB = 0x131f22L
private const val DARK_CARD_RGB = 0x202f36L
private const val DARK_BORDER_RGB = 0x37464fL
private const val DARK_INACTIVE_RGB = 0x52656dL
private const val DAY_PAGE_ARGB = 0xfffffffdL
private const val PALETTE_NEXT_COLOR_WINDOW = 6
private const val PAGE_PAIR_WINDOW = 3

// The dark palette literals live in one <clinit> (`Lo0m;` in 6.107.4), wrapped in `ppl.d(…)`
// calls. The four colours are consecutive, three instructions apart, so each next literal is
// pinned with a small window; no other <clinit> holds this sequence.
internal object DarkPaletteFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        literal(OPAQUE or DARK_PAGE_RGB),
        literal(OPAQUE or DARK_CARD_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
        literal(OPAQUE or DARK_BORDER_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
        literal(OPAQUE or DARK_INACTIVE_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
    ),
)

// The dark scrim colours live in a second <clinit> (`Lse5;` in 6.107.4), same `ppl.d/ppl.c(…)`
// wrapping and the same consecutive shape.
internal object DarkScrimFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        literal(SCRIM or DARK_PAGE_RGB),
        literal(CARD_TINT or DARK_CARD_RGB, location = MatchAfterWithin(PALETTE_NEXT_COLOR_WINDOW)),
    ),
)

// The dark/light page colour pair chosen by `ppl.L(…)` (Compose remember caches in
// `Lhe90;` / `Lq3e;` in 6.107.4): a 32-bit dark page literal with the day literal
// (`#fffffffd`) three instructions later. Exactly two call sites ship.
internal object DarkOrLightPageFingerprint : Fingerprint(
    filters = listOf(
        literal((OPAQUE or DARK_PAGE_RGB).toInt()),
        literal(DAY_PAGE_ARGB.toInt(), location = MatchAfterWithin(PAGE_PAIR_WINDOW)),
    ),
)
