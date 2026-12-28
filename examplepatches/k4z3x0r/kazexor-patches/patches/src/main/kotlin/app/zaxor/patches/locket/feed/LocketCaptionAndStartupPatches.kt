/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CAMERA
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_FEED_GOLD
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installAccentColourHook
import app.zaxor.patches.locket.shared.installDefaultBackCameraHook
import app.zaxor.patches.locket.shared.installStreakDisplayHook
import app.zaxor.patches.locket.shared.installTimeCaptionHook
import app.zaxor.patches.locket.shared.installUploadNoticeHook
import app.zaxor.patches.locket.shared.installWeatherLocationHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketDefaultBackCameraPatch = bytecodePatch(
    name = "Locket Default Back Camera",
    description = "Open the camera facing away from you.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DEFAULT_BACK_CAMERA)
        installDefaultBackCameraHook()
    }
}

@Suppress("unused")
val locketBatteryTimeCaptionPatch = bytecodePatch(
    name = "Locket Battery Time Caption",
    description = "Add the battery level to the time caption.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.BATTERY_CAPTION)
        installTimeCaptionHook()
    }
}

@Suppress("unused")
val locketTimeCaptionOffsetPatch = bytecodePatch(
    name = "Locket Time Caption Offset",
    description = "Shift the time caption by the minutes you set.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TIME_OFFSET)
        installTimeCaptionHook()
    }
}

@Suppress("unused")
val locketWeatherLocationPatch = bytecodePatch(
    name = "Locket Weather Location Override",
    description = "Use the coordinates you set for weather captions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WEATHER_LOCATION)
        installWeatherLocationHook()
    }
}

@Suppress("unused")
val locketUploadFailureNoticePatch = bytecodePatch(
    name = "Locket Upload Failure Notice",
    description = "Show a notification when a send fails.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.UPLOAD_NOTICE)
        installUploadNoticeHook()
    }
}

@Suppress("unused")
val locketAccentColourPatch = bytecodePatch(
    name = "Locket Custom Accent Colour",
    description = "Replace the yellow accent with your colour.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_ACCENT)
        installAccentColourHook()
    }
}

@Suppress("unused")
val locketStreakDisplayPatch = bytecodePatch(
    name = "Locket Local Streak Number",
    description = "Change the streak shown on your send screen only.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.STREAK_DISPLAY)
        installStreakDisplayHook()
    }
}
