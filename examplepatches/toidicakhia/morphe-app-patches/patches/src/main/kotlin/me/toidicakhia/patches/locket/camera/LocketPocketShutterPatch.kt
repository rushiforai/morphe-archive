package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketActivityHookPatch
private const val POCKET = "Lme/toidicakhia/extension/locket/camera/LocketPocketShutter;"

@Suppress("unused")
val locketPocketShutterPatch = locketActivityHookPatch(
    name = "Pocket shutter protection",
    description = "Blocks accidental camera captures while the proximity sensor is covered. Enable it in Locket Extra.",
    category = LocketCategories.CAMERA,
    markMethod = "markPocketShutterPatchApplied",
    helperClass = POCKET,
    extraDependencies = listOf(locketCameraTimerPatch),
)
