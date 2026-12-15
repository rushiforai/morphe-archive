package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

val hideExploreSectionPatch = patch(
    name = "Hide Explore section",
    description = "Hides the Explore heading and promotional cards on Home.",
    default = true,
) {
    category("\u200BAppearance & Interface")
    compatibleWith(homeUiCompatibility)
    execute {
        val owner = "Lcom/ants360/yicamera/fragment/DeviceListFragment${'$'}a;"
        val method = promoMethod(owner, "S", "Landroid/view/View;", 8, 18)
        val ins = method.implementation!!.instructions
        val rootField = ins.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "exploreSectionLayout" }
        if (!rootField || ins.last().opcode != Opcode.RETURN_VOID || ins.count { it.opcode == Opcode.RETURN_VOID } != 1)
            throw PatchException("[YI Explore] Unexpected native Explore binding")
        // Both native visibility branches target v7, the Explore root.
        // The first writes VISIBLE; the other already writes GONE. Replace only
        // the literal immediately before the first call (p1 is reused later).
        val writes = ins.withIndex().filter { (_, it) ->
            val call = it as? FiveRegisterInstruction
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/view/View;" &&
                ref.name == "setVisibility" && ref.parameterTypes.joinToString("") == "I" &&
                call?.registerC == 7 && call.registerD == 2
        }
        val visible = writes.firstOrNull()?.index?.minus(1) ?: throw PatchException("[YI Explore] Missing visibility gate")
        if (writes.size != 2 || ins[visible].opcode != Opcode.CONST_4 ||
            (ins[visible] as? NarrowLiteralInstruction)?.narrowLiteral != 0)
            throw PatchException("[YI Explore] Unexpected visibility literal")
        method.replaceInstruction(visible, "const/16 v2, 0x8")
        document("res/layout/item_kami_discover.xml").use { doc ->
            val root = doc.documentElement
            val ns = "http://schemas.android.com/apk/res/android"
            if (root.getAttributeNS(ns, "id").substringAfterLast('/') != "exploreSectionLayout")
                throw PatchException("[YI Explore] Unexpected Explore layout")
            root.setAttributeNS(ns, "android:visibility", "gone")
            root.setAttributeNS(ns, "android:layout_height", "0dp")
            root.setAttributeNS(ns, "android:paddingBottom", "0dp")
        }
        homeUiLog.info("[YI Explore] Entire Explore row collapsed")
    }
}
