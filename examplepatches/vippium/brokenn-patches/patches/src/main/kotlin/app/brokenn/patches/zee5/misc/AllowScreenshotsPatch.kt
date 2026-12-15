package app.brokenn.patches.zee5.misc

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FLAG_SECURE = 0x2000

// ZVideoPlayerFragment.onViewCreated — replaces addFlags(FLAG_SECURE) with zeroed value.
@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow Screenshots",
    description = "Allows screenshots and screen recording, including during playback.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        runCatching {
            val method = Fingerprint(
                definingClass = "Lcom/zee5/player/ui/ZVideoPlayerFragment;",
                name = "onViewCreated",
                parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
                returnType = "V",
            ).method!!
            val instructions = method.implementation?.instructions?.toList() ?: return@runCatching
            instructions.indices.reversed().forEach { index ->
                val flag = (instructions[index] as? NarrowLiteralInstruction)?.narrowLiteral
                    ?: return@forEach
                if (flag != FLAG_SECURE) return@forEach
                val reference = (instructions.getOrNull(index + 1) as? ReferenceInstruction)
                    ?.reference as? MethodReference ?: return@forEach
                if (reference.name != "addFlags") return@forEach
                val register = (instructions[index] as OneRegisterInstruction).registerA
                method.replaceInstructions(
                    index,
                    listOf(BuilderInstruction31i(Opcode.CONST_16, register, 0)),
                )
            }
        }
    }
}
