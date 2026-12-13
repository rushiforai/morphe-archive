package app.sjshb57.patches.baidumap.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.misc.signature.SIGNATURE_CLASS
import app.sjshb57.patches.shared.misc.signature.SIGNATURE_EXTENSION
import app.sjshb57.patches.shared.misc.signature.prepareSignatureCompatibility
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val fixBaiduMapSignaturePatch = patch(
    name = "Fix Signature Compatibility",
    description = "Uses the original APK certificate for local signature queries after re-signing.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Misc")
    extendWith(SIGNATURE_EXTENSION)

    execute {
        prepareSignatureCompatibility(
            "a6ef817bfd6c083442a149856e51036f6912c2db6b6009db8127cdd641e295a9",
        )

        val method = baiduMapMethod(
            "MapApplication",
            "attachBaseContext(Landroid/content/Context;)V",
        )

        val index = method.referenceIndex(
            Opcode.INVOKE_SUPER,
            "Landroid/content/ContextWrapper;->attachBaseContext(Landroid/content/Context;)V",
        )

        method.addInstruction(
            index + 1,
            "invoke-static/range {p1 .. p1}, $SIGNATURE_CLASS->install(Landroid/content/Context;)V",
        )
    }
}
