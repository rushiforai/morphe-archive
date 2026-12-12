package app.sjshb57.patches.qqmusic.home

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal fun replaceVipCard(
    creation: MutableMethod, constructor: Int, layout: Int,
    binding: MutableMethod, bind: Int, card: String
) {
    val code = creation.implementation!!.instructions.toList()
    val start = (constructor downTo 0).first {
        code[it].opcode == Opcode.NEW_INSTANCE && code[it].getReference<TypeReference>()?.type == card
    }
    val initRegisters = code[constructor].registersUsed
    val paramsRegisters = code[layout].registersUsed
    check(initRegisters.size == 2 && paramsRegisters.size == 2 && initRegisters[0] == paramsRegisters[0])
    val viewRegister = initRegisters[0]
    val contextRegister = initRegisters[1]
    val layoutParamsRegister = paramsRegisters[1]
    val margin = (constructor + 1 until layout).first {
        val ins = code[it]
        ins.opcode == Opcode.IPUT && ins.getReference<FieldReference>()?.name == "leftMargin"
    }
    val zero = code[margin].registersUsed.first()
    check(zero !in listOf(viewRegister, layoutParamsRegister))
    val view = creation.registerName(viewRegister)
    val context = creation.registerName(contextRegister)
    val lp = creation.registerName(layoutParamsRegister)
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
            ins.getReference<FieldReference>()?.let { ref ->
                ref.definingClass == $$"Landroidx/recyclerview/widget/RecyclerView$ViewHolder;" && ref.name == "itemView"
            } == true
    }
    check((bindStart until bind).any {
        bindCode[it].opcode == Opcode.CHECK_CAST &&
            bindCode[it].getReference<TypeReference>()?.type == card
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
