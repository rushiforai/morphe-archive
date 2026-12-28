/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.feed.locketGalleryVideoPatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.widget.widgetUpdates
import app.zaxor.patches.locket.widget.widgetScope

private val build688 = Compatibility(
    name = "Locket Widget",
    packageName = LocketConstants.PACKAGE_LOCKET,
    appIconColor = 0xFFB800,
    targets = listOf(AppTarget(version = "2.6.2", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688), minSdk = 32)),
)

internal val cameraBinding = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installVolumeZoomHooks() }
}

private val historyBinding = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installHistoryBinding() }
}

private val reactions = bytecodePatch {
    dependsOn(historyBinding)
    execute { installReactions() }
}

private val widgetBinding = bytecodePatch {
    dependsOn(widgetUpdates, widgetScope, historyBinding)
    execute { installWidgetBinding() }
}

@Suppress("unused")
val locketCameraTorchHoldPatch = bytecodePatch(
    name = "Locket Camera Torch Hold",
    description = "Keep the torch on while the camera is visible.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_CAMERA)
    dependsOn(cameraBinding)
    execute {
        markLocketFeatureApplied(LocketFeatureId.KEEP_FLASH)
    }
}

@Suppress("unused")
val locketViewfinderToolsPatch = bytecodePatch(
    name = "Locket Viewfinder Tools",
    description = "Open camera controls from the viewfinder.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.VIEWFINDER_TOOLS)
    }
}

@Suppress("unused")
val locketSquareVideoImportPatch = bytecodePatch(
    name = "Locket Square Video Import",
    description = "Skip encoding compatible square videos.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_CAMERA)
    dependsOn(locketGalleryVideoPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SKIP_CROP)
    }
}

@Suppress("unused")
val locketMotionPhotoStillPatch = bytecodePatch(
    name = "Locket Motion Photo Still",
    description = "Import only the still frame of a Motion Photo.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_CAMERA)
    dependsOn(locketGalleryVideoPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.MOTION_STILL)
    }
}

@Suppress("unused")
val locketDoubleTapLikePatch = bytecodePatch(
    name = "Locket Double Tap Like",
    description = "Double tap a History photo to send a heart.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_FEED_GOLD)
    dependsOn(reactions)
    execute {
        installPhotoGesture()
        markLocketFeatureApplied(LocketFeatureId.FEED_LIKE)
    }
}

@Suppress("unused")
val locketHistorySearchandBookmarksPatch = bytecodePatch(
    name = "Locket History Search and Bookmarks",
    description = "Search loaded moments by friend or date and bookmark them.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_FEED_GOLD)
    dependsOn(historyBinding)
    execute {
        markLocketFeatureApplied(LocketFeatureId.HISTORY_LIBRARY)
    }
}

@Suppress("unused")
val locketWidgetDoubleTapLikePatch = bytecodePatch(
    name = "Locket Widget Double Tap Like",
    description = "Double tap a widget to send a heart for that moment.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_WIDGET)
    dependsOn(widgetBinding, reactions)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_LIKE)
    }
}

@Suppress("unused")
val locketWidgetFriendFilterPatch = bytecodePatch(
    name = "Locket Widget Friend Filter",
    description = "Show only selected friends on the widget.",
    default = true,
) {
    compatibleWith(build688)
    category(LocketConstants.CATEGORY_WIDGET)
    dependsOn(widgetBinding)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_FRIENDS)
    }
}
