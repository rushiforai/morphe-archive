package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Shared parts of the "Auto-skip" patches. The extension's AutoSkip class runs
// the app's own skip action on the main thread; each app's patch finds where
// the app offers its Skip Intro or Skip Recap button and hands that action
// over. The options are written into AutoSkip's two stubs.

internal const val AUTO_SKIP = "Lsemicoloncolonel/mobilestream/extension/shared/misc/AutoSkip;"

internal const val AUTO_SKIP_TITLE = "Auto-skip (experimental)"

internal const val AUTO_SKIP_DESCRIPTION = "Presses the player's Skip Intro and Skip Recap buttons when they " +
    "appear. Each can be turned off on its own. Experimental and not yet confirmed on a device."

private fun autoSkipStub(name: String) = Fingerprint(definingClass = AUTO_SKIP, name = name, returnType = "Z")

/** Writes the Auto-skip options into the extension. */
internal fun BytecodePatchContext.setAutoSkipOptions(intros: Boolean?, recaps: Boolean?) {
    fun bool(name: String, on: Boolean?) = autoSkipStub(name).method.returnEarly(
        "const/4 v0, ${if (on == true) "0x1" else "0x0"}\nreturn v0",
    )
    bool("skipIntros", intros)
    bool("skipRecaps", recaps)
}

/**
 * The register that holds parameter [index] (0 is the receiver of an instance
 * call) of the invoke [instruction]. Wide parameters take two registers.
 */
internal fun invokeArgumentRegister(instruction: Instruction, index: Int, isStatic: Boolean = false): Int {
    val reference = (instruction as ReferenceInstruction).reference as MethodReference
    val types = (if (isStatic) emptyList() else listOf("L;")) + reference.parameterTypes.map { it.toString() }
    val slot = types.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }
    return when (instruction) {
        is RegisterRangeInstruction -> instruction.startRegister + slot
        is FiveRegisterInstruction -> listOf(
            instruction.registerC, instruction.registerD, instruction.registerE,
            instruction.registerF, instruction.registerG,
        )[slot]
        else -> throw IllegalArgumentException("Not an invoke: $instruction")
    }
}
