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
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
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
val defaultVideoZoomPatch = bytecodePatch(
    name = "Default fill-screen video zoom",
    description = "Automatically enables crop-to-fill zoom on VideoViewContainer when playback starts to fill ultrawide phone displays; you can still pinch to zoom out anytime. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DEFAULT_VIDEO_ZOOM)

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
