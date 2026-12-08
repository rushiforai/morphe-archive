package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction


private const val EXPECTED_SOUND_FIELD = "Lgct;->a:Z"
private const val CLEAR_SOUND_HELPER =
    "Llbu;->y(Landroid/app/NotificationChannel;Landroid/media/AudioAttributes;)V"


internal object NotificationChannelCreateFingerprint : Fingerprint(
    definingClass = "Lmbu;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
)


@Suppress("unused")
val anhpanNotificationSoundFixPatch = bytecodePatch(
    name = "Fix notification sound reset",
    description = "Fixes Zalo resetting message notification sounds to None. Change the sound in Android Settings > Apps > Zalo > Notifications > Messages, or set to None to mute.",
    default = true,
) {
    compatibleWith(zaloCompatibility)

    execute {
        check(NotificationChannelCreateFingerprint.matchAll(1..1).size == 1)
        val method = NotificationChannelCreateFingerprint.method
        val instructions = method.implementation!!.instructions

        val branchIndices = buildList {
            for (invokeIndex in instructions.indices) {
                val invoke = instructions[invokeIndex]
                if (invoke.opcode != Opcode.INVOKE_STATIC) continue
                if ((invoke as? ReferenceInstruction)?.reference?.toString() != CLEAR_SOUND_HELPER) continue

                val searchStart = maxOf(0, invokeIndex - 15)
                val branchIndex = (invokeIndex - 1 downTo searchStart).firstOrNull { j ->
                    j > 0 &&
                        instructions[j].opcode == Opcode.IF_EQZ &&
                        instructions[j - 1].opcode == Opcode.IGET_BOOLEAN &&
                        (instructions[j - 1] as? ReferenceInstruction)?.reference?.toString() == EXPECTED_SOUND_FIELD
                }
                if (branchIndex != null) add(branchIndex)
            }
        }

        check(branchIndices.size == 1) {
            "Expected 1 inverted notification sound branch in Lmbu;->a(), found ${branchIndices.size}"
        }

        for (branchIndex in branchIndices) {
            val branch = instructions[branchIndex] as BuilderInstruction21t
            method.replaceInstruction(
                branchIndex,
                BuilderInstruction21t(Opcode.IF_NEZ, branch.registerA, branch.target),
            )
        }
    }
}
