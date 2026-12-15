/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramPowerSuitePatches.kt
// Kotlin / Morphe Patcher / 5 Clean-Room Flagship Instagram Power Patches (HD Saver, Reels Speed/Story Freeze, Action Guard, Copy/Translate, Recalled DM Vault)

package app.zaxor.patches.instagram.power

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramRecalledDmSqliteHook
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramHdMediaAvatarSaverPatch = bytecodePatch(
    name = "Instagram HD Media, Reels, Story & Avatar Saver",
    description = "Adds a clean-room scoped-storage HD downloader for Instagram photos, Reels, Stories, and profile avatars directly into Pictures/InstagramX0R and Movies/InstagramX0R. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.HD_MEDIA_AVATAR_SAVER) }
}

@Suppress("unused")
val instagramReelsSpeedStoryFreezePatch = bytecodePatch(
    name = "Instagram Reels Seekbar, Speed (0.5x–2.5x) & Story Freeze",
    description = "Adds custom Reels playback speed presets (0.5x–2.5x), scrub seekbar control, and Disable Story Auto-Advance so Stories never skip automatically while reading. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.REELS_SPEED_STORY_FREEZE) }
}

@Suppress("unused")
val instagramAccidentalActionGuardPatch = bytecodePatch(
    name = "Instagram Accidental Like, Follow & Call Guard",
    description = "Adds configurable confirmation prompts before accidental Likes, Follows/Unfollows, and DM Audio/Video calls while scrolling. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.ACCIDENTAL_ACTION_GUARD) }
}

@Suppress("unused")
val instagramCopyAndTranslatePatch = bytecodePatch(
    name = "Instagram Bio, Comment Copy & Inline Translator",
    description = "Unlocks clean 1-tap copying for profile Bios, captions, and comments plus quick inline translation support. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.COPY_TRANSLATE_STUDIO) }
}

@Suppress("unused")
val instagramRecalledDmViewOnceVaultPatch = bytecodePatch(
    name = "Instagram Recalled DM Vault & View-Once Archive",
    description = "Preserves recalled/unsent Direct Messages and View-Once media metadata locally on-device (capped at 500 entries) with 1-tap inspection inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.RECALLED_DM_VIEWONCE_VAULT)
        ensureInstagramRecalledDmSqliteHook()
        ensureInstagramTigonFilterHook()
    }
}
