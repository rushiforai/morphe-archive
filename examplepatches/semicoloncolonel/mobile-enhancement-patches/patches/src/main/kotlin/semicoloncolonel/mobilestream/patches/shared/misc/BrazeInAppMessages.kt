package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Braze shows an in-app message only after BrazeInAppMessageManager asks a
// listener, through beforeInAppMessageDisplayed(IInAppMessage), what to do with
// it. The listener is Braze's default one or one the app registers (WSJ,
// Movies Anywhere), and control-group messages go to a separate control
// listener; the manager reads every answer the same way. Each answer is passed
// through BrazeInAppMessages.override, which turns DISPLAY_NOW into DISCARD.
//
// Braze keeps the names of its public UI classes and of the listener method,
// because apps implement the listener. Checked on WSJ 15.14.0, Reuters 8.1.0,
// Fox Local 7.24.0, Max 22.1.0, MGM+ 243.0, Fox News 5.52.0, and Bumble
// 5.495.0. Bumble renames the message model (IInAppMessage becomes b/c3y), so
// the call is matched by its name and return type, with any one parameter.
//
// Only the manager's own call sites are hooked. An app's custom listener may
// call the default one with invoke-super, and hooking that too would apply the
// override inside the app's own code.

private const val MANAGER = "Lcom/braze/ui/inappmessage/BrazeInAppMessageManager;"
private const val OPERATION = "Lcom/braze/ui/inappmessage/InAppMessageOperation;"
private const val EXTENSION =
    "Lsemicoloncolonel/mobilestream/extension/shared/misc/BrazeInAppMessages;->override(Ljava/lang/Object;)Ljava/lang/Object;"

private fun ReferenceInstruction.isBeforeDisplayed(): Boolean {
    val reference = reference as? MethodReference ?: return false
    return reference.name == "beforeInAppMessageDisplayed" &&
        reference.returnType == OPERATION &&
        reference.parameterTypes.size == 1 &&
        reference.parameterTypes[0].toString().startsWith("L")
}

private fun Instruction?.isOverrideCall() =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == EXTENSION

/**
 * Discards every Braze in-app message the listener would show now. Returns
 * false when the app does not bundle Braze's UI SDK, and throws when its
 * manager no longer asks a listener. A call site that another selected patch
 * already hooked is left as it is. The patch calling this must extend with the
 * extension.
 */
internal fun BytecodePatchContext.discardBrazeInAppMessages(): Boolean {
    if (classDefByOrNull(MANAGER) == null) return false
    val manager = mutableClassDefBy(MANAGER)

    var hooks = 0
    manager.methods.forEach { method ->
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        // Highest index first, so inserting does not move the sites still to do.
        instructions.indices.reversed().forEach { index ->
            val call = instructions[index]
            if (call.opcode != Opcode.INVOKE_INTERFACE && call.opcode != Opcode.INVOKE_INTERFACE_RANGE &&
                call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE
            ) return@forEach
            if ((call as? ReferenceInstruction)?.isBeforeDisplayed() != true) return@forEach
            val result = instructions.getOrNull(index + 1)
            if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach
            val register = (result as OneRegisterInstruction).registerA
            hooks++
            if (instructions.getOrNull(index + 2).isOverrideCall()) return@forEach
            method.addInstructions(
                index + 2,
                """
                    invoke-static { v$register }, $EXTENSION
                    move-result-object v$register
                    check-cast v$register, $OPERATION
                """,
            )
        }
    }
    if (hooks == 0) {
        throw PatchException("Braze's in-app message manager no longer asks a listener; this Braze version is not supported.")
    }
    return true
}
