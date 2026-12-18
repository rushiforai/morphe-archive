package app.packpatches.patches.deliveries.amazon

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/packpatches/extension/deliveries/AmazonSignInPatch;"
private const val AMAZON_URL_PREFIX = "https://www.amazon."

@Suppress("unused")
val fixAmazonSignInPatch = patch(
    name = "Fix Amazon sign in",
    description = "Fixes the sign in of Amazon accounts, which Amazon changed to a two step sign in.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        val method = AmazonCheckLoginFingerprint.method
        val instructions = method.instructions.toList()

        fun methodReference(instruction: Instruction) =
            (instruction as? ReferenceInstruction)?.reference as? MethodReference

        fun indexOf(from: Int, step: Int, predicate: (Instruction) -> Boolean): Int {
            var index = from
            while (index in instructions.indices) {
                if (predicate(instructions[index])) return index
                index += step
            }
            throw PatchException("Unexpected code in ${method.name}")
        }

        // const-string "/ap/signin", used to build the URL of the sign-in POST.
        val signInUrlIndex = indexOf(0, 1) {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "/ap/signin"
        }

        // Start of the URL building: the call that returns the Amazon domain ("fr").
        val domainIndex = indexOf(signInUrlIndex, -1) {
            it.opcode in listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                methodReference(it)?.let { ref -> ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty() } == true
        }
        // new StringBuilder("https://www.amazon.").append(domain): the register with the URL prefix.
        val urlPrefixRegister = (instructions[indexOf(domainIndex, 1) {
            methodReference(it)?.let { ref -> ref.definingClass == "Ljava/lang/StringBuilder;" && ref.name == "<init>" } == true
        }] as FiveRegisterInstruction).registerD

        // The request builder call: (url, body, referer, account).
        val requestIndex = indexOf(signInUrlIndex, 1) {
            it.opcode == Opcode.INVOKE_STATIC && methodReference(it)?.let { ref ->
                ref.definingClass == method.definingClass && ref.parameterTypes.size == 4
            } == true
        }
        val bodyRegister = (instructions[requestIndex] as FiveRegisterInstruction).registerD

        // The call that handles captcha and two-factor pages: (account, client, page, url, ...).
        val challengeIndex = indexOf(requestIndex, 1) {
            it.opcode == Opcode.INVOKE_STATIC_RANGE && methodReference(it)?.let { ref ->
                ref.definingClass == method.definingClass && ref.parameterTypes.size == 8
            } == true
        }
        val pageRegister = (instructions[challengeIndex] as RegisterRangeInstruction).startRegister + 2

        // Response.close() just before it: the response register is free from there on.
        val closeIndex = indexOf(challengeIndex, -1) { methodReference(it)?.name == "close" }
        val freeRegister = (instructions[closeIndex] as FiveRegisterInstruction).registerC

        if (pageRegister != bodyRegister) throw PatchException("Unexpected registers in ${method.name}")

        // Insert from the last index to the first, so the indexes found above stay valid.
        method.addInstructionsWithLabels(
            closeIndex + 1,
            """
                invoke-static { v$pageRegister }, $EXTENSION_CLASS->nextSignInBody(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$freeRegister
                if-eqz v$freeRegister, :keep_response
                move-object v$bodyRegister, v$freeRegister
                const-string v$urlPrefixRegister, "$AMAZON_URL_PREFIX"
                goto :post_sign_in_again
                :keep_response
                nop
            """,
            ExternalLabel("post_sign_in_again", instructions[domainIndex])
        )

        method.addInstruction(
            requestIndex,
            "invoke-static { v$bodyRegister }, $EXTENSION_CLASS->rememberSignInBody(Ljava/lang/String;)V"
        )

        method.addInstruction(0, "invoke-static { }, $EXTENSION_CLASS->reset()V")
    }
}
