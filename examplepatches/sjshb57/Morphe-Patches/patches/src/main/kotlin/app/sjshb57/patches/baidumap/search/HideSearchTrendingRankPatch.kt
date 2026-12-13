package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.baidumap.referenceAt
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t

@Suppress("unused")
val hideSearchTrendingRankPatch = patch(
    name = "Hide Search Trending Rank",
    description = "Hides the ranking card on the search page while retaining search history.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")

    execute {
        val owner = "Lcom/baidu/baidumaps/poi/newpoi/home/presenter/PoiNoteListPresenter;"
        val method = baiduMapMethod("poi/newpoi/home/presenter/PoiNoteListPresenter", "handleNoteData()Ljava/util/ArrayList;")
        val instructions = checkNotNull(method.implementation).instructions
        val field = instructions.indices.single {
            instructions[it].opcode == Opcode.IGET_OBJECT &&
                instructions.referenceAt(it)?.toString() == "$owner->rankingInfo:Lcom/baidu/entity/pb/HwResult\$RankingInfo;"
        }
        val branch = instructions[field + 1] as BuilderOffsetInstruction
        val target = branch.target.location.index
        val allocation = instructions[field - 2]
        val result = instructions[target]
        check(branch.opcode == Opcode.IF_EQZ &&
            branch.registersUsed.single() == instructions[field].registersUsed.first() &&
            allocation.opcode == Opcode.NEW_INSTANCE && instructions.referenceAt(field - 2)?.toString() == "Ljava/util/ArrayList;" &&
            instructions[field - 1].opcode == Opcode.INVOKE_DIRECT &&
            instructions.referenceAt(field - 1)?.toString() == "Ljava/util/ArrayList;-><init>()V" &&
            result.opcode == Opcode.RETURN_OBJECT && result.registersUsed.single() == allocation.registersUsed.single() &&
            target > field + 1) { "Unexpected search ranking empty-list path" }

        method.replaceInstruction(field + 1, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
    }
}
