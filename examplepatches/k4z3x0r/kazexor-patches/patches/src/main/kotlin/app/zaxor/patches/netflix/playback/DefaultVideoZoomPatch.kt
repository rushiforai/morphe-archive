/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DefaultVideoZoomPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Default fill-screen crop-to-fill video zoom

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.indexAfterSuperCall
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants

@Suppress("unused")
val defaultVideoZoomPatch = patch(
    name = "Default Fill-Screen Video Zoom",
    description = "Sets granular default video zoom (100%–135% and Fill-Screen crop-to-fill).",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DEFAULT_VIDEO_ZOOM)
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_ASPECT_ZOOM)
        applyDisablePostPlayShrink()

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasTag = cls.methods.any { "VideoViewContainer" in it.stringConstants() }
            if (!hasTag) return@classDefForEach
            val hasSetZoom = cls.methods.any {
                it.name == "setZoom" && it.paramTypeStrings() == listOf("Z") && it.returnType == "V"
            }
            if (!hasSetZoom) return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)
            val onViewAdded = mutCls.methods.firstOrNull {
                it.name == "onViewAdded" &&
                    it.paramTypeStrings() == listOf("Landroid/view/View;") &&
                    it.returnType == "V" &&
                    it.implementation != null
            } ?: return@classDefForEach

            onViewAdded.addInstruction(
                onViewAdded.indexAfterSuperCall("onViewAdded"),
                "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onVideoViewAdded(Ljava/lang/Object;Landroid/view/View;)V",
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Netflix VideoViewContainer.onViewAdded / setZoom not found")
        }
    }
}
