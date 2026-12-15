package app.template.patches.alza

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ALZA
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LINK_FIX_CLASS = "Lapp/template/extension/alza/AlzaDeepLinkFix;"

@Suppress("unused")
val alzaLinkFixPatch = bytecodePatch(
    name = "Alza Fix Links After Restore (CZ / SK)",
    description = "Opens the linked product when Alza is restored after Android stopped it in the background. Without the fix Alza shows the screen it was on before and ignores the link.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALZA)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Every new intent: a link arriving before Alza's listener is registered is restarted in a fresh task.
        ComponentActivityOnNewIntentFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $LINK_FIX_CLASS->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V
            """
        )

        // 2. Right after MainActivity.addOnNewIntentListener(consumer): Alza handles links from now on.
        val method = MainActivityNewIntentListenerFingerprint.method
        val index = method.implementation!!.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addOnNewIntentListener"
        }
        if (index == -1) throw PatchException("addOnNewIntentListener call not found")
        val call = method.getInstruction<FiveRegisterInstruction>(index)
        method.addInstructions(
            index + 1,
            """
                invoke-static {v${call.registerC}, v${call.registerD}}, $LINK_FIX_CLASS->onListenerRegistered(Landroid/app/Activity;Ljava/lang/Object;)V
            """
        )
    }
}
