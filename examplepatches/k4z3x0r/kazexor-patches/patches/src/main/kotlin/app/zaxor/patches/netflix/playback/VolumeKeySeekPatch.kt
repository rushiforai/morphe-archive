/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/VolumeKeySeekPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Long-press Volume Up/Down to seek in PlayerActivity

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.intOption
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
private const val KEY_EVENT_DESC = "Landroid/view/KeyEvent;"

@Suppress("unused")
val volumeKeySeekPatch = patch(
    name = "Volume-key long-press seek",
    description = "Long-press Volume Up/Down inside PlayerActivity to seek forward/backward by your configured seek step (works hands-free even during Player Touch Lock or OLED Blackout; short tap adjusts volume normally). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, playerABLoopPatch)
    extendWith(EXTENSION_FILE)

    val holdMs by intOption(
        key = "volumeKeyHoldMs",
        default = 450,
        values = mapOf(
            "350 ms (Fast)" to 350,
            "450 ms (Balanced)" to 450,
            "600 ms (Relaxed)" to 600,
        ),
        title = "Long-press hold duration (ms)",
        description = "How long to hold Volume Up/Down before triggering a relative seek.",
        required = true,
    ) { it in 300..800 }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.VOLUME_KEY_SEEK)
        applyNetflixDefault("nf_volume_key_hold_ms", (holdMs ?: 450).toString())

        val playerDef = classDefByOrNull(PLAYER_ACTIVITY_DESC)
            ?: throw PatchException("Netflix PlayerActivity not found")
        val playerCls = mutableClassDefBy(playerDef)
        val superType = playerCls.superclass ?: "Landroid/app/Activity;"

        val existing = playerCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "dispatchKeyEvent" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == KEY_EVENT_DESC &&
                it.returnType == "Z" &&
                it.implementation != null
        }

        if (existing != null && existing.implementation!!.registerCount >= 3) {
            existing.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onPlayerDispatchKeyEvent(Landroid/app/Activity;$KEY_EVENT_DESC)Z
                    move-result v0
                    if-eqz v0, :zaxor_pass_key
                    const/4 v0, 0x1
                    return v0
                    :zaxor_pass_key
                    nop
                """.trimIndent(),
            )
        } else if (existing == null) {
            // Clear FINAL on any ancestor defining dispatchKeyEvent(KeyEvent)Z before synthesizing an override.
            var ancestorType: String? = playerCls.superclass
            while (ancestorType != null && !ancestorType.startsWith("Landroid/") && !ancestorType.startsWith("Ljava/")) {
                val ancestorDef = classDefByOrNull(ancestorType) ?: break
                val hasFinal = ancestorDef.methods.any { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.name == "dispatchKeyEvent" &&
                        m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == KEY_EVENT_DESC &&
                        m.returnType == "Z" &&
                        AccessFlags.FINAL.isSet(m.accessFlags)
                }
                if (hasFinal) {
                    mutableClassDefBy(ancestorDef).methods.firstOrNull { m ->
                        !AccessFlags.STATIC.isSet(m.accessFlags) &&
                            m.name == "dispatchKeyEvent" &&
                            m.parameterTypes.size == 1 &&
                            m.parameterTypes[0].toString() == KEY_EVENT_DESC &&
                            m.returnType == "Z"
                    }?.let { m ->
                        m.accessFlags = m.accessFlags and AccessFlags.FINAL.value.inv()
                    }
                }
                ancestorType = ancestorDef.superclass
            }
            val synthesized = ImmutableMethod(
                playerCls.type,
                "dispatchKeyEvent",
                listOf(ImmutableMethodParameter(KEY_EVENT_DESC, null, null)),
                "Z",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable()
            synthesized.addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $RUNTIME_CLASS->onPlayerDispatchKeyEvent(Landroid/app/Activity;$KEY_EVENT_DESC)Z
                    move-result v0
                    if-eqz v0, :zaxor_call_super_key
                    const/4 v0, 0x1
                    return v0
                    :zaxor_call_super_key
                    invoke-super { p0, p1 }, $superType->dispatchKeyEvent($KEY_EVENT_DESC)Z
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            playerCls.methods.add(synthesized)
        } else {
            throw PatchException("Netflix PlayerActivity.dispatchKeyEvent lacks local registers")
        }
    }
}
