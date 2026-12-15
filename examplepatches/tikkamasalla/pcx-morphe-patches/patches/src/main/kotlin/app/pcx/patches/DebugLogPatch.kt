package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

/**
 * Debug build only (default off). Swaps the pcxAdd call at the UiComponentAdapter children add for
 * app.pcx.ext.SduiLog.add, which calls pcxAdd (reflection) and logs one "PCXSDUI" line per component.
 */
@Suppress("unused")
val logSduiComponentsPatch = bytecodePatch(
    name = "Log SDUI components",
    description = "Debug: logs every SDUI component parsed (type, data class, title, dropped) with Log.i tag PCXSDUI.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(hideSponsoredPatch)

    execute {
        // cart item list (class names) right before the cart builder returns it
        val cart = CartNextGenAdFingerprint.method
        val cIns = cart.instructionList()
        val ret = cIns.indexOfLast { it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT }
        val retReg = (cIns[ret] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        cart.addInstructionsAtLabel(ret, "invoke-static { v$retReg }, Lapp/pcx/ext/SduiLog;->cartItems(Ljava/lang/Object;)V")
        // both UiComponent collectors: the children loop and Moshi's List adapter (page zones are List<UiComponent>)
        for (method in listOf(UiComponentChildrenFingerprint.method, MoshiListFromJsonFingerprint.method)) {
            val idx = method.instructionList().indexOfFirst {
                it.methodRef()?.let { r -> r.definingClass == MOSHI_LIST_ADAPTER && r.name == "pcxAdd" } == true
            }
            if (idx < 0) throw PatchException("pcxAdd call not found in ${method.definingClass}->${method.name}")
            val call = method.instructionList()[idx] as FiveRegisterInstruction
            method.replaceInstruction(
                idx,
                "invoke-static { v${call.registerC}, v${call.registerD} }, Lapp/pcx/ext/SduiLog;->add(Ljava/util/Collection;Ljava/lang/Object;)Z",
            )
        }
    }
}
