/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramWave5SignatureExclusivePatches.kt
// Kotlin / Morphe Patcher / 5 Original KazeXor Signature Exclusive Instagram patches (100% Clean-Room)

package app.zaxor.patches.instagram.power

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramFlipToHidePanicPatch = bytecodePatch(
    name = "Instagram Flip-to-Hide Panic Shield",
    description = "Instantly mutes media, blacks out the screen, and arms PIN lock within 0.2s whenever you flip your phone face-down using the hardware accelerometer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val instagramDmContactCrmNotesPatch = bytecodePatch(
    name = "Instagram Offline DM Contact Notes & Tags",
    description = "Attach private color-coded tags and personal notes to any @username completely offline on-device with instant search inside Aurora Hub. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_CONTACT_CRM_NOTES)
    }
}

@Suppress("unused")
val instagramCreatorSafeZoneGuidePatch = bytecodePatch(
    name = "Instagram Creator 9:16 Safe-Zone Guide",
    description = "Renders a touch-transparent 9:16 Reels and Story safe-zone canvas overlay so captions, text, and subjects never get covered by Instagram UI buttons. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CREATOR_SAFE_ZONE_GUIDE)
    }
}

@Suppress("unused")
val instagramCircadianWarmBurnInGuardPatch = bytecodePatch(
    name = "Instagram Circadian Eye Shield & OLED Pixel-Shift",
    description = "Automatically ramps blue-light warmth from 20:00 to 00:00 while periodically micro-shifting fixed HUD chrome by +-1.5dp to prevent OLED burn-in. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CIRCADIAN_WARM_BURN_IN_GUARD)
    }
}

@Suppress("unused")
val instagramMediaForensicQuoteInspectorPatch = bytecodePatch(
    name = "Instagram Media Forensic & Quote Inspector",
    description = "Passively observes loaded Instagram CDN media URLs so you can inspect CDN origin, copy clean tracking-free URLs, and save quotes offline in 1 tap. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MEDIA_FORENSIC_QUOTE_INSPECTOR)
        ensureInstagramTigonFilterHook()
    }
}
