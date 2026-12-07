package app.zaxor.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val HAPTICS_CTRL = "Lapp/zaxor/extension/maps/MapsHapticsControl;"

/**
 * Original Zaxor Feature: Runtime toggle to silence Google Maps UI haptic feedback & vibration calls
 * (View.performHapticFeedback / Vibrator.vibrate). Off by default in Customization Hub.
 */
@Suppress("unused")
val disableHapticsPatch = bytecodePatch(
    name = "Disable UI haptics toggle",
    description = "Adds a live Customization toggle to disable haptic feedback vibrations in Google Maps " +
        "(off by default; preserves normal haptics when disabled or Master Paused).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        val rules = mapOf(
            "Landroid/view/View;->performHapticFeedback(I)Z" to ImmutableMethodReference(
                HAPTICS_CTRL, "performHapticFeedback", listOf("Landroid/view/View;", "I"), "Z",
            ),
            "Landroid/view/View;->performHapticFeedback(II)Z" to ImmutableMethodReference(
                HAPTICS_CTRL, "performHapticFeedback", listOf("Landroid/view/View;", "I", "I"), "Z",
            ),
            "Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;)V" to ImmutableMethodReference(
                HAPTICS_CTRL, "vibrate", listOf("Landroid/os/Vibrator;", "Landroid/os/VibrationEffect;"), "V",
            ),
            "Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V" to ImmutableMethodReference(
                HAPTICS_CTRL, "vibrate", listOf("Landroid/os/Vibrator;", "Landroid/os/VibrationEffect;", "Landroid/media/AudioAttributes;"), "V",
            ),
            "Landroid/os/Vibrator;->vibrate(J)V" to ImmutableMethodReference(
                HAPTICS_CTRL, "vibrate", listOf("Landroid/os/Vibrator;", "J"), "V",
            ),
            "Landroid/os/Vibrator;->vibrate([JI)V" to ImmutableMethodReference(
                HAPTICS_CTRL, "vibrate", listOf("Landroid/os/Vibrator;", "[J", "I"), "V",
            ),
        )
        val viewPerform1 = rules.getValue("Landroid/view/View;->performHapticFeedback(I)Z")
        val viewPerform2 = rules.getValue("Landroid/view/View;->performHapticFeedback(II)Z")

        fun isAndroidViewClass(type: String): Boolean =
            type.startsWith("Landroid/view/") || type.startsWith("Landroid/widget/") ||
                type.startsWith("Landroidx/widget/") || type.startsWith("Landroidx/appcompat/widget/") ||
                type.startsWith("Landroidx/recyclerview/widget/") || type.startsWith("Lcom/google/android/material/")

        fun matchTarget(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): ImmutableMethodReference? {
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return null
            val key = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
            rules[key]?.let { return it }
            if (ref.name == "performHapticFeedback" && ref.returnType == "Z" && isAndroidViewClass(ref.definingClass)) {
                val params = ref.parameterTypes.map(CharSequence::toString)
                if (params == listOf("I")) return viewPerform1
                if (params == listOf("I", "I")) return viewPerform2
            }
            return null
        }

        val work = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                if (insns.any { matchTarget(it) != null }) work += cls.type to m
            }
        }
        if (work.isEmpty()) throw PatchException("Disable haptics: no View.performHapticFeedback or Vibrator.vibrate sites found")

        for ((type, raw) in work) {
            val method = mutableClassDefBy(type).methods.single {
                it.name == raw.name && it.returnType == raw.returnType && it.parameterTypes == raw.parameterTypes
            }
            val code = method.implementation!!.instructions
            for (i in code.indices.reversed()) {
                val insn = code[i]
                val target = matchTarget(insn) ?: continue
                val replacement = when (insn) {
                    is Instruction3rc -> BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE, insn.startRegister, insn.registerCount, target,
                    )
                    is Instruction35c -> BuilderInstruction35c(
                        Opcode.INVOKE_STATIC, insn.registerCount,
                        insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG, target,
                    )
                    else -> continue
                }
                method.replaceInstruction(i, replacement)
            }
        }

        markZaxorPatched("disableHapticsPatched")
    }
}
