package semicoloncolonel.mobilestream.patches.seveneleven.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// ─────────────────────────────────────────────────────────────────────────────
// Allow screenshots.
//
// 7-Eleven sets WindowManager FLAG_SECURE (0x2000) on the screens you most
// want to capture: the rewards barcode (BarcodeHubFragment,
// BarcodeScreenshotProtectionController, SecureLifecycleObserver), the
// checkout QR and Show & Go screens, and the gift-card scan screen. FLAG_SECURE
// blocks screenshots and screen recording and shows a black frame in the
// recents list.
//
// Each site loads the flag as a 16-bit constant (const/16 vX, 0x2000) and
// passes it to Window.setFlags/addFlags. In any app method that calls a Window
// flag setter, every 0x2000 constant is rewritten to 0, so setFlags(0, 0) /
// addFlags(0) / clearFlags(0) do nothing and the window is no longer secure.
// Only methods that touch Window flags are considered, so unrelated constants
// are left alone.
// ─────────────────────────────────────────────────────────────────────────────

private const val WINDOW = "Landroid/view/Window;"
private const val FLAG_SECURE = 8192

private fun isWindowFlagCall(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
        return false
    }
    val reference = (instruction as ReferenceInstruction).reference as? MethodReference ?: return false
    return reference.definingClass == WINDOW &&
        (reference.name == "setFlags" || reference.name == "addFlags")
}

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots (experimental)",
    description = "Experimental. Lets you screenshot and screen-record the rewards barcode, checkout QR, " +
        "Show & Go, and gift-card screens.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val count = forEachMatchingMethod(
            { classDef -> classDef.type.startsWith("Lcom/sei/android/") },
            { method -> method.implementation?.instructions?.any(::isWindowFlagCall) == true },
        ) { method ->
            val instructions = method.implementation!!.instructions.toList()
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.CONST_16 &&
                    (instruction as NarrowLiteralInstruction).narrowLiteral == FLAG_SECURE
                ) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const/16 v$register, 0x0")
                }
            }
        }
        if (count == 0) throw PatchException("No FLAG_SECURE window calls were found.")
    }
}
