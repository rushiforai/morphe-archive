/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PlayerGesturesSuitePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Consolidated player gestures, seek & touch lock

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

@Suppress("unused")
val playerGesturesSuitePatch = patch(
    name = "MX Brightness/Volume Swipes, Seek & Touch Lock",
    description = "Vertical brightness/volume swipes, horizontal swipe-to-seek, custom double-tap & volume-key seek, and 1-tap child touch lock.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val playerCls = mutableClassDefByOrNull("Lcom/netflix/mediaclient/ui/player/PlayerActivity;")
        if (playerCls != null) {
            val motionEvent = "Landroid/view/MotionEvent;"
            val existing = playerCls.methods.firstOrNull {
                it.name == "dispatchTouchEvent" &&
                    it.returnType == "Z" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(motionEvent)
            }
            if (existing != null && (existing.implementation?.registerCount ?: 0) >= 3) {
                existing.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0, p1}, $RUNTIME_CLASS->onPlayerTouchEvent(Landroid/app/Activity;$motionEvent)Z
                        move-result v0
                        if-eqz v0, :kazexor_stock_touch
                        const/4 v0, 0x1
                        return v0
                        :kazexor_stock_touch
                        nop
                    """.trimIndent(),
                )
            } else if (existing == null) {
                val superCls = playerCls.superclass ?: "Landroid/app/Activity;"
                // R8 marks the inherited method final in some builds; overriding it then throws LinkageError at launch.
                var ancestor = mutableClassDefByOrNull(superCls)
                while (ancestor != null) {
                    ancestor.methods
                        .filter { it.name == "dispatchTouchEvent" && it.parameterTypes.map { p -> p.toString() } == listOf(motionEvent) }
                        .forEach { it.accessFlags = it.accessFlags and AccessFlags.FINAL.value.inv() }
                    ancestor = ancestor.superclass?.let { mutableClassDefByOrNull(it) }
                }
                val method = ImmutableMethod(
                    playerCls.type,
                    "dispatchTouchEvent",
                    listOf(ImmutableMethodParameter(motionEvent, null, null)),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    MutableMethodImplementation(3),
                ).toMutable()
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0, p1}, $RUNTIME_CLASS->onPlayerTouchEvent(Landroid/app/Activity;$motionEvent)Z
                        move-result v0
                        if-eqz v0, :kazexor_super_touch
                        const/4 v0, 0x1
                        return v0
                        :kazexor_super_touch
                        invoke-super {p0, p1}, $superCls->dispatchTouchEvent($motionEvent)Z
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
                playerCls.methods.add(method)
            }
        }

        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_SWIPE_GESTURES)
        markNetflixFeatureApplied(NetflixFeatureId.HORIZONTAL_SWIPE_SEEK)
        applyCustomSeekStep(15)
        markNetflixFeatureApplied(NetflixFeatureId.VOLUME_KEY_SEEK)
        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_TOUCH_LOCK)
    }
}
