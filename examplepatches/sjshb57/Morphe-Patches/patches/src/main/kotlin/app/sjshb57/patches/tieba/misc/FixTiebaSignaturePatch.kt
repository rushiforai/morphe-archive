package app.sjshb57.patches.tieba.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.misc.signature.SIGNATURE_CLASS
import app.sjshb57.patches.shared.misc.signature.SIGNATURE_EXTENSION
import app.sjshb57.patches.shared.misc.signature.prepareSignatureCompatibility
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaMethod
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val fixTiebaSignaturePatch = patch(
    name = "Fix Signature Compatibility",
    description = "Uses the original APK certificate for local signature queries after re-signing.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Misc")
    extendWith(SIGNATURE_EXTENSION)

    execute {
        prepareSignatureCompatibility("81e69ceb1b2566d435ecd5173b9ad0370c8e7b01760ac5c7e6b559266a221193")
        val method = tiebaMethod("TiebaBaseApplication", "attachBaseContext(Landroid/content/Context;)V")
        val index = method.referenceIndex(
            Opcode.INVOKE_SUPER,
            "Lcom/baidu/tbadk/TbadkApplication;->attachBaseContext(Landroid/content/Context;)V"
        )
        method.addInstruction(index + 1, "invoke-static {p1}, $SIGNATURE_CLASS->install(Landroid/content/Context;)V")
    }
}
