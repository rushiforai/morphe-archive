package app.morphe.patches.linkex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.linkex.Constants.COMPATIBILITY_LINKEX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object NoScreenshotToggleFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/view/Window;",
            name = "clearFlags",
        ),
    ),
)

internal object ScreenProtectorMethodCallFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "preventScreenshotOn",
        "protectDataLeakageOn",
    ),
)

@Suppress("unused")
val disableScreenshotBlockPatch =
    bytecodePatch(
        name = "Allow Screenshots & Screen Recording",
        description = "Removes FLAG_SECURE restrictions from no_screenshot and screen_protector plugins.",
    ) {
        compatibleWith(COMPATIBILITY_LINKEX)

        execute {
            // 1. no_screenshot: replace Window.addFlags(FLAG_SECURE) with nop
            NoScreenshotToggleFingerprint.methodOrNull?.apply {
                instructions
                    .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
                    .forEach { inst ->
                        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.definingClass == "Landroid/view/Window;" && ref.name == "addFlags") {
                            replaceInstruction(inst.location.index, "nop")
                        }
                    }
            }

            // 2. screen_protector: replace Window.setFlags(FLAG_SECURE, FLAG_SECURE) with nop
            ScreenProtectorMethodCallFingerprint.methodOrNull?.apply {
                instructions
                    .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
                    .forEach { inst ->
                        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.definingClass == "Landroid/view/Window;" && ref.name == "setFlags") {
                            replaceInstruction(inst.location.index, "nop")
                        }
                    }
            }
        }
    }
