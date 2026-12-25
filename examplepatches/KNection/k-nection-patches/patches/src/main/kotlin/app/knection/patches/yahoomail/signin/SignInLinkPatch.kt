package app.knection.patches.yahoomail.signin

import app.knection.patches.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

/** Yahoo's sign-in screen, which opens the browser. Its name is not obfuscated, because the manifest uses it. */
private const val SIGN_IN_ACTIVITY = "Lcom/oath/mobile/platform/phoenix/core/AuthActivity;"
private const val EXTENSION_CLASS = "Lapp/knection/extension/SignInLink;"

/**
 * Adds a check to the start of a method of the sign-in screen. If the check returns true, only the super method
 * and [afterSuper] run, instead of Yahoo's own code.
 */
private fun addCheck(methodName: String, checkName: String, afterSuper: String = "") {
    val method = mutableClassDefBy(SIGN_IN_ACTIVITY).methods.singleOrNull {
        it.name == methodName && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
    } ?: throw PatchException("Could not find $methodName in the sign-in screen.")

    val code = method.implementation ?: throw PatchException("$methodName has no code.")
    val superMethod = code.instructions
        .filter { it.opcode == Opcode.INVOKE_SUPER }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .singleOrNull { it.name == methodName }
        ?: throw PatchException("$methodName in the sign-in screen does not look as expected.")

    // One register for the result of the check, and two for the parameters.
    if (code.registerCount !in 3..16) throw PatchException("$methodName uses its registers differently than expected.")

    method.addInstructions(
        0,
        """
            invoke-static { p0, p1 }, $EXTENSION_CLASS->$checkName(Landroid/app/Activity;Landroid/os/Bundle;)Z
            move-result v0
            if-eqz v0, :original
            invoke-super { p0, p1 }, ${superMethod.definingClass}->$methodName(Landroid/os/Bundle;)V
            $afterSuper
            return-void
        """,
        ExternalLabel("original", code.instructions[0]),
    )
}

@Suppress("unused")
val signInLinkPatch = patch(
    name = "Help with sign-in",
    description = "Android 12 and newer stop a patched app from finishing the Yahoo sign-in until you allow a link. " +
        "This shows what to do, opens the right settings screen, and then continues the sign-in.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    extendWith("extensions/extension.mpe")

    execute {
        addCheck(
            methodName = "onCreate",
            checkName = "shouldWait",
            afterSuper = "invoke-static { p0 }, $EXTENSION_CLASS->show(Landroid/app/Activity;)V",
        )
        addCheck(methodName = "onSaveInstanceState", checkName = "saveState")

        Logger.getLogger("SignInLinkPatch").info("Added help for the sign-in link.")
    }
}
