package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.*

@Suppress("unused")
val locketCountdownStickerPatch = locketActivityHookPatch(
    name = "Countdown / Milestone Sticker",
    description = "Adds a draggable date sticker to photos on the review screen.",
    category = LocketCategories.CAMERA,
    markMethod = "markCountdownStickerPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/camera/LocketCountdownSticker;",
    extraDependencies = listOf(locketCaptureBridgePatch),
)
