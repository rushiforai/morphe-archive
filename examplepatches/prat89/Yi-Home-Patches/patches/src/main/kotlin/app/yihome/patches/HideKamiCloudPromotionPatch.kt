package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

val hideKamiCloudPromotionPatch = patch(
    name = "Hide Kami Cloud promotion",
    description = "Hides the entire Kami Cloud card in Account, including Try Free, Purchase Another Plan and Order History.",
    default = true,
) {
    category("\u200BAds & Promotions")
    compatibleWith(promoCompatibility)
    execute {
        val init = promoMethod(CLOUD, "a", "Landroid/content/Context;", 6, 2)
        val update = promoMethod(CLOUD, "b", "Landroid/content/Context;ZIIIZ", 11, 1)
        val initIns = init.implementation!!.instructions
        val updateIns = update.implementation!!.instructions
        val freeString = (updateIns.getOrNull(11) as? ReferenceInstruction)?.reference as? FieldReference
        if (initIns.size != 80 || initIns.last().opcode != Opcode.RETURN_VOID ||
            updateIns.size != 150 || updateIns.getOrNull(3)?.opcode != Opcode.IF_NEZ ||
            updateIns.getOrNull(4)?.opcode != Opcode.IF_GTZ || freeString?.name != "account_tryFree_button")
            throw PatchException("[YI Promo] Unexpected cloud card structure")
        // Hide the entire custom view (not just its children). The native parent
        // is a vertical LinearLayout; GONE removes the card's height and margins.
        // At init exit v0 is dead. At update entry v0 is an uninitialized local.
        // p0 is v4 in both instance methods. Keep all original state updates.
        val hideCard = """
            const/16 v0, 0x8
            invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
        """.trimIndent()
        init.addInstructions(initIns.lastIndex, hideCard)
        update.addInstructions(0, hideCard)
        promoLog.info("[YI Promo] Entire Kami Cloud card hidden in all subscription states")
    }
}
