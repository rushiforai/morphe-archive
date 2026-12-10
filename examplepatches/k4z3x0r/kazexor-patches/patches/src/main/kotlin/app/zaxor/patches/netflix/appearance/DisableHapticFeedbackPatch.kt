/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/DisableHapticFeedbackPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Silence View, Compose, and Vibrator haptic feedback

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.replaceVirtualWithStatic
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val HAPTIC_1_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "performHapticFeedback",
    listOf("Landroid/view/View;", "I"),
    "Z",
)

private val HAPTIC_2_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "performHapticFeedback",
    listOf("Landroid/view/View;", "I", "I"),
    "Z",
)

private val VIBRATE_MS_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "vibrateMs",
    listOf("Landroid/os/Vibrator;", "J"),
    "V",
)

private val VIBRATE_EFFECT_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "vibrateEffect",
    listOf("Landroid/os/Vibrator;", "Landroid/os/VibrationEffect;"),
    "V",
)

private val VIBRATE_EFFECT_ATTRS_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "vibrateEffectCompat",
    listOf("Landroid/os/Vibrator;", "Landroid/os/VibrationEffect;", "Ljava/lang/Object;"),
    "V",
)

@Suppress("unused")
val disableHapticFeedbackPatch = bytecodePatch(
    name = "Disable haptic feedback",
    description = "Silences View, Jetpack Compose, and Vibrator haptic feedback across the Netflix app and player controls. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_HAPTIC_FEEDBACK)

        var replaced = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.filter { m ->
                val impl = m.implementation ?: return@filter false
                impl.instructions.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            (ref.definingClass == "Landroid/view/View;" && ref.name == "performHapticFeedback") ||
                                (ref.definingClass == "Landroid/os/Vibrator;" && ref.name == "vibrate")
                        } == true
                }
            }
            if (hits.isEmpty()) return@classDefForEach

            val mutCls = mutableClassDefBy(cls)
            for (orig in hits) {
                val method = mutCls.methods.first {
                    it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                }
                val insns = method.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val params = ref.parameterTypes.map { it.toString() }
                    val target = when {
                        ref.definingClass == "Landroid/view/View;" && ref.name == "performHapticFeedback" && params == listOf("I") ->
                            HAPTIC_1_TARGET
                        ref.definingClass == "Landroid/view/View;" && ref.name == "performHapticFeedback" && params == listOf("I", "I") ->
                            HAPTIC_2_TARGET
                        ref.definingClass == "Landroid/os/Vibrator;" && ref.name == "vibrate" && params == listOf("J") ->
                            VIBRATE_MS_TARGET
                        ref.definingClass == "Landroid/os/Vibrator;" && ref.name == "vibrate" && params == listOf("Landroid/os/VibrationEffect;") ->
                            VIBRATE_EFFECT_TARGET
                        ref.definingClass == "Landroid/os/Vibrator;" && ref.name == "vibrate" && params == listOf("Landroid/os/VibrationEffect;", "Landroid/os/VibrationAttributes;") ->
                            VIBRATE_EFFECT_ATTRS_TARGET
                        else -> null
                    } ?: continue

                    if (method.replaceVirtualWithStatic(i, ins, target)) {
                        replaced++
                    }
                }
            }
        }

        if (replaced == 0) {
            throw PatchException("Netflix haptic feedback / vibrator call sites not found")
        }
    }
}
