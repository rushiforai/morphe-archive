/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.shared.misc.pairip

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.chineseskill.shared.ChineseSkillConstants.COMPATIBILITY_CHINESE_SKILL
import com.nth.patches.pitchtrainer.shared.PitchTrainerConstants.COMPATIBILITY_PITCH_TRAINER
import com.nth.patches.snaptranslate.shared.SnapTranslateConstants.COMPATIBILITY_SNAP_TRANSLATE
import com.nth.patches.playlingo.shared.PlayLingoConstants.COMPATIBILITY_PLAYLINGO
import com.nth.patches.chesspatterns.shared.ChessPatternsConstants.COMPATIBILITY_CHESS_PATTERNS
import com.nth.patches.chillwallpaper.shared.ChillWallpaperConstants.COMPATIBILITY_CHILL_WALLPAPER
import com.nth.patches.expressiveisland.shared.ExpressiveIslandConstants.COMPATIBILITY_EXPRESSIVE_ISLAND

@Suppress("unused")
val removePairipProtectionPatch: Patch = patch(
    name = "Remove PairIP Protection",
    description = "Removes Google PairIP license verification checks and prevents startup paywall/error triggers.",
) {
    compatibleWith(
        COMPATIBILITY_CHINESE_SKILL,
        COMPATIBILITY_PITCH_TRAINER,
        COMPATIBILITY_SNAP_TRANSLATE,
        COMPATIBILITY_PLAYLINGO,
        COMPATIBILITY_CHILL_WALLPAPER,
        COMPATIBILITY_CHESS_PATTERNS,
        COMPATIBILITY_EXPRESSIVE_ISLAND
    )

    execute {
        if (classDefByOrNull(LICENSE_CLIENT_CLASS) == null) return@execute
        InitializeLicenseCheckFingerprint.method.returnEarly()
    }
}
