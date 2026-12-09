package app.sjshb57.patches.weibo.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.misc.signature.SIGNATURE_CLASS
import app.sjshb57.patches.shared.misc.signature.SIGNATURE_EXTENSION
import app.sjshb57.patches.shared.misc.signature.prepareSignatureCompatibility
import app.sjshb57.patches.weibo.referenceIndex
import app.sjshb57.patches.weibo.weiboMethod
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val fixWeiboSignaturePatch = patch(
    name = "Fix Signature Compatibility",
    description = "Uses the original APK certificate for local signature queries after re-signing.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Misc")
    extendWith(SIGNATURE_EXTENSION)

    execute {
        prepareSignatureCompatibility("37eee29116ec7c3622e05acaf073c174d3c50a273f6cfccf7ac5851678f80d64")
        val method = weiboMethod("WApplication", "attachBaseContext(Landroid/content/Context;)V")
        val index = method.referenceIndex(
            Opcode.INVOKE_SUPER,
            "Landroidx/multidex/MultiDexApplication;->attachBaseContext(Landroid/content/Context;)V"
        )
        method.addInstruction(index + 1, "invoke-static/range {p1 .. p1}, $SIGNATURE_CLASS->install(Landroid/content/Context;)V")
    }
}
