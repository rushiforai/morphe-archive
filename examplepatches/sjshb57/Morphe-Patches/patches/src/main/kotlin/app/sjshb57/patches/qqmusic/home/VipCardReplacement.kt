package app.sjshb57.patches.qqmusic.home

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*

internal fun replaceVipCard(
    creation: MutableMethod, constructor: Int, layout: Int,
    binding: MutableMethod, bind: Int, card: String
) {
    val code = creation.implementation!!.instructions.toList()
    val start = (constructor downTo 0).first {
        code[it].opcode == Opcode.NEW_INSTANCE &&
            ((code[it] as ReferenceInstruction).reference as TypeReference).type == card
    }
    val init = code[constructor] as FiveRegisterInstruction
    val params = code[layout] as FiveRegisterInstruction
    check(init.registerC == params.registerC)
    val margin = (constructor + 1 until layout).first {
        val ins = code[it]
        ins.opcode == Opcode.IPUT &&
            ((ins as ReferenceInstruction).reference as FieldReference).name == "leftMargin"
    }
    val zero = (code[margin] as TwoRegisterInstruction).registerA
    check(zero !in listOf(init.registerC, params.registerD))
    val view = creation.registerName(init.registerC)
    val context = creation.registerName(init.registerD)
    val lp = creation.registerName(params.registerD)
    val z = creation.registerName(zero)
    val layoutType = $$"Landroidx/recyclerview/widget/RecyclerView$LayoutParams;"
    val replacement = listOf(
        "new-instance $view, Landroid/view/View;",
        "invoke-direct {$view, $context}, Landroid/view/View;-><init>(Landroid/content/Context;)V",
        "const/16 $lp, 0x8",
        "invoke-virtual {$view, $lp}, Landroid/view/View;->setVisibility(I)V",
        "new-instance $lp, $layoutType",
        "const/4 $z, 0x0",
        "invoke-direct {$lp, $z, $z}, $layoutType-><init>(II)V"
    )
    val bindCode = binding.implementation!!.instructions.toList()
    val bindStart = (bind downTo 0).first {
        val ins = bindCode[it]
        ins.opcode == Opcode.IGET_OBJECT &&
            ((ins as ReferenceInstruction).reference as FieldReference).let { ref ->
                ref.definingClass == $$"Landroidx/recyclerview/widget/RecyclerView$ViewHolder;" && ref.name == "itemView"
            }
    }
    check((bindStart until bind).any {
        bindCode[it].opcode == Opcode.CHECK_CAST &&
            ((bindCode[it] as ReferenceInstruction).reference as TypeReference).type == card
    })
    check(layout - start >= replacement.size)
    check(bindCode[bind + 1].opcode in listOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32))
    // 原位替换，保留分支入口，再删除多余指令。
    replacement.forEachIndexed { offset, instruction ->
        creation.replaceInstruction(start + offset, instruction)
    }
    creation.removeInstructions(start + replacement.size, layout - start - replacement.size)
    binding.removeInstructions(bindStart, bind - bindStart + 1)
}
