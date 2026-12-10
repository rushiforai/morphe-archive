/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PlayerSwipeGesturesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / MX-Player-style vertical brightness & volume swipe gestures

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PLAYER_ACTIVITY_DESC = "Lcom/netflix/mediaclient/ui/player/PlayerActivity;"
private const val MOTION_EVENT_DESC = "Landroid/view/MotionEvent;"

@Suppress("unused")
val playerSwipeGesturesPatch = patch(
    name = "Swipe brightness & volume gestures",
    description = "Adds MX-Player-style vertical swipe gestures to PlayerActivity: left half adjusts brightness, right half adjusts media volume with a translucent HUD. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val swipeBrightness by booleanOption(
        key = "swipeBrightness",
        default = true,
        title = "Left-side brightness swipe",
        description = "Vertical drag on the left half of the player adjusts screen brightness.",
        required = true,
    )
    val swipeVolume by booleanOption(
        key = "swipeVolume",
        default = true,
        title = "Right-side volume swipe",
        description = "Vertical drag on the right half of the player adjusts media volume.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_SWIPE_GESTURES)
        applyNetflixDefault("nf_swipe_brightness", (swipeBrightness == true).toString())
        applyNetflixDefault("nf_swipe_volume", (swipeVolume == true).toString())

        val playerDef = classDefByOrNull(PLAYER_ACTIVITY_DESC)
            ?: throw PatchException("Netflix PlayerActivity not found")
        val playerCls = mutableClassDefBy(playerDef)
        val superType = playerCls.superclass ?: "Landroid/app/Activity;"

        // R8 marks dispatchTouchEvent final on Netflix's base activity (e.g. Lo/hHq;).
        // Clear FINAL on every ancestor defining dispatchTouchEvent(MotionEvent)Z to prevent LinkageError.
        var ancestorType: String? = playerCls.superclass
        while (ancestorType != null && !ancestorType.startsWith("Landroid/") && !ancestorType.startsWith("Ljava/")) {
            val ancestorDef = classDefByOrNull(ancestorType) ?: break
            val hasFinalDispatch = ancestorDef.methods.any { m ->
                m.name == "dispatchTouchEvent" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == MOTION_EVENT_DESC &&
                    m.returnType == "Z" &&
                    AccessFlags.FINAL.isSet(m.accessFlags)
            }
            if (hasFinalDispatch) {
                val mutableAncestor = mutableClassDefBy(ancestorDef)
                mutableAncestor.methods.firstOrNull { m ->
                    m.name == "dispatchTouchEvent" &&
                        m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == MOTION_EVENT_DESC &&
                        m.returnType == "Z"
                }?.let { m ->
                    m.accessFlags = m.accessFlags and AccessFlags.FINAL.value.inv()
                }
            }
            ancestorType = ancestorDef.superclass
        }

        val existing = playerCls.methods.firstOrNull {
            it.name == "dispatchTouchEvent" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == MOTION_EVENT_DESC &&
                it.returnType == "Z" &&
                it.implementation != null
        }

        if (existing != null && existing.implementation!!.registerCount >= 3) {
            existing.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p1}, $RUNTIME_CLASS->onPlayerTouchEvent(Landroid/app/Activity;$MOTION_EVENT_DESC)Z
                    move-result v0
                    if-eqz v0, :zaxor_pass_touch
                    const/4 v0, 0x1
                    return v0
                    :zaxor_pass_touch
                    nop
                """.trimIndent(),
            )
        } else if (existing == null) {
            val synthesized = ImmutableMethod(
                playerCls.type,
                "dispatchTouchEvent",
                listOf(ImmutableMethodParameter(MOTION_EVENT_DESC, null, null)),
                "Z",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable()
            synthesized.addInstructions(
                0,
                """
                    invoke-static {p0, p1}, $RUNTIME_CLASS->onPlayerTouchEvent(Landroid/app/Activity;$MOTION_EVENT_DESC)Z
                    move-result v0
                    if-eqz v0, :zaxor_call_super_touch
                    const/4 v0, 0x1
                    return v0
                    :zaxor_call_super_touch
                    invoke-super {p0, p1}, $superType->dispatchTouchEvent($MOTION_EVENT_DESC)Z
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            playerCls.methods.add(synthesized)
        } else {
            throw PatchException("Netflix PlayerActivity.dispatchTouchEvent lacks local registers")
        }
    }
}
