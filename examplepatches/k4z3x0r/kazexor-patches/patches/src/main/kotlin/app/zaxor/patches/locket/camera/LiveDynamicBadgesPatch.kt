/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LiveDynamicBadgesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live Photo Badges (Battery %, Love Counter & Mini Music Pill)

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_BADGE_POSITIONS = setOf("top_right", "top_left", "bottom_left", "bottom_right")

/**
 * Burns crisp glassmorphic live phone Battery %, Love/Anniversary Day Counter (D+), and Mini
 * Now-Playing Music pills onto captured snapshots inside `LocketPhotoProcessor` so both iOS and
 * Android friends view them cleanly without server support.
 */
@Suppress("unused")
val liveDynamicBadgesPatch = patch(
    name = "Live photo badges (Battery, Love Counter & Music)",
    description = "Burns glassmorphic live phone Battery %, Love/Anniversary day counter (D+), and Mini Music pills directly onto captured photos with an interactive Live Badges Studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val showBatteryBadge by booleanOption(
        key = "showBatteryBadge",
        default = false,
        title = "Imprint live Battery % badge",
        description = "Draws your phone's real-time battery % pill onto captured photos by default.",
        required = false,
    )

    val showLoveCounterBadge by booleanOption(
        key = "showLoveCounterBadge",
        default = false,
        title = "Imprint Love / Anniversary day counter",
        description = "Draws an automatic D+xxx day counter pill configured in Live Badges Studio.",
        required = false,
    )

    val showMiniMusicBadge by booleanOption(
        key = "showMiniMusicBadge",
        default = false,
        title = "Imprint Mini Music pill",
        description = "Draws a compact glass music pill synced with your Music Spoofer Studio track.",
        required = false,
    )

    val badgeCornerPosition by stringOption(
        key = "badgeCornerPosition",
        default = "top_right",
        values = mapOf(
            "Top Right (Default)" to "top_right",
            "Top Left" to "top_left",
            "Bottom Left" to "bottom_left",
            "Bottom Right" to "bottom_right",
        ),
        title = "Live badge corner",
        description = "Caption-safe photo corner where dynamic badges stack cleanly.",
        required = false,
    ) { value -> value in ALLOWED_BADGE_POSITIONS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.LIVE_DYNAMIC_BADGES)

        val resolvedPos = (badgeCornerPosition ?: "top_right")
            .takeIf { it in ALLOWED_BADGE_POSITIONS } ?: "top_right"
        applyPatchDefaultInMainApplication(PatchOptionId.BADGE_SHOW_BATTERY, (showBatteryBadge ?: false).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.BADGE_SHOW_LOVE_DAYS, (showLoveCounterBadge ?: false).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.BADGE_SHOW_MINI_MUSIC, (showMiniMusicBadge ?: false).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.BADGE_POSITION, resolvedPos)
    }
}
