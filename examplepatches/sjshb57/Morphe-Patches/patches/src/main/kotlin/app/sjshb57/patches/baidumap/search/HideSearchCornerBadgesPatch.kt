package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideSearchCornerBadgesPatch = patch(
    name = "Hide Search Corner Badges",
    description = "Hides promotional corner badges on the search page shortcuts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")

    execute {
        val prefix = "Lcom/baidu/baidumaps/poi/newpoi/home/presenter/PoiSearchNewNaHeaderPresenter"
        val holder = "$prefix\$JinGangViewHolder;"
        val badge = "$holder->getFloatText()Landroid/widget/TextView;"
        val method = mutableClassDefBy("$prefix\$JinGangItemAdapter;").methods.single {
            it.name == "onBindViewHolder" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(holder, "I") &&
                it.references(badge) &&
                it.references("Lcom/baidu/entity/pb/HwResult\$JingangItem;->getCornerText()Ljava/lang/String;")
        }
        val instructions = checkNotNull(method.implementation).instructions
        val index = method.referenceIndex(Opcode.INVOKE_VIRTUAL, "Landroid/view/View;->setVisibility(I)V")
        val visible = instructions[index - 1]
        val hidden = instructions[index - 3]
        val condition = instructions[index - 4] as BuilderOffsetInstruction
        val jump = instructions[index - 2] as BuilderOffsetInstruction
        check(visible.opcode == Opcode.MOVE &&
            hidden.opcode == Opcode.CONST_16 &&
            (hidden as NarrowLiteralInstruction).narrowLiteral == 8 &&
            hidden.registersUsed.single() == visible.registersUsed.first() &&
            condition.opcode == Opcode.IF_EQZ && condition.target.location.index == index - 1 &&
            jump.opcode == Opcode.GOTO && jump.target.location.index == index &&
            instructions[index].registersUsed.getOrNull(1) == visible.registersUsed.first() &&
            instructions.getOrNull(index + 1)?.getReference<MethodReference>()?.toString() == badge) {
            "Unexpected search corner badge visibility branch"
        }
        method.replaceInstruction(index - 1, "const/16 v${visible.registersUsed.first()}, 0x8")
    }
}
