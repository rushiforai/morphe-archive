package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideRecommendedForumsPatch = patch(
    name = "Hide Recommended Forums",
    description = "Hides recommended forum cards in home and forum feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val home = "Lcom/baidu/tieba/homepage/concern/data/RecommendBarCardModel;"
        mutableClassDefBy(home).methods.single {
            it.returnType == "Z" && it.parameterTypes == listOf("Ltbclient/DiscoverHotForum;", "I")
        }.returnEarly(false)

        val parser = "Lcom/baidu/tieba/forum/data/protobuf/BaseForumResParser;"
        mutableClassDefBy(parser).methods.single {
            it.returnType == "V" && it.hasString("recommend_forum") &&
                it.calls("Lcom/baidu/tieba/forum/strategy/RecommendForumShowStrategy;")
        }.returnEarly()

        val factory = "Lcom/baidu/tieba/feed/data/factory/BaseSidewayDataFactory;"
        val scene = "Lcom/baidu/tieba/homepage/service/RecForumService\$RecForumScene;"
        val card = mutableClassDefBy(factory).methods.single {
            it.parameterTypes == listOf("Ltbclient/LayoutFactory;", "Ljava/util/Map;") && it.hasString("recommend_forum")
        }
        val instructions = checkNotNull(card.implementation).instructions
        val frequency = instructions.indices.single {
            instructions[it].getReference<StringReference>()?.string == "show_frequency"
        }
        val result = (0 until frequency).single {
            instructions[it].getReference<MethodReference>()?.returnType == scene
        } + 1
        check(instructions[result].opcode == Opcode.MOVE_RESULT_OBJECT)
        val marker = instructions.indices.single {
            instructions[it].getReference<StringReference>()?.string == "recommend_forum"
        }
        val feedback = (marker + 1 until instructions.size).first {
            instructions[it].getReference<FieldReference>()?.toString() ==
                "Ltbclient/FeedFeedback;->type:Ljava/lang/String;"
        }
        val compare = (feedback + 1 until instructions.size).first {
            instructions[it].getReference<MethodReference>()?.toString() ==
                "Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z"
        }
        check(instructions[marker].registersUsed.single() in instructions[compare].registersUsed &&
            instructions[feedback].registersUsed.first() in instructions[compare].registersUsed &&
            instructions[compare + 1].opcode == Opcode.MOVE_RESULT)
        val guard = instructions[compare + 2] as BuilderOffsetInstruction
        check(guard.opcode == Opcode.IF_EQZ &&
            guard.registersUsed.single() == instructions[compare + 1].registersUsed.single())
        val skip = guard.target.location.index - 1
        check(instructions[skip].opcode == Opcode.RETURN_OBJECT &&
            instructions[compare + 3].getReference<FieldReference>()?.toString() ==
                "Ltbclient/SidewayLayout;->appendix:Ljava/util/List;")
        card.replaceInstruction(compare + 3, BuilderInstruction20t(Opcode.GOTO_16,
            checkNotNull(card.implementation).newLabelForIndex(skip)))

        val source = card.registerName((instructions[result] as OneRegisterInstruction).registerA)
        card.addInstructions(result + 1, """
            move-object/from16 t0, $source
            sget-object t1, $scene->DEFAULT_PERSONALIZE:$scene
            if-eq t0, t1, :keep
            const/4 t0, 0x0
            return-object t0
            :keep
        """)
    }
}
