package app.sjshb57.patches.tieba.post

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.readsObject
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FILTER = "Lapp/sjshb57/extension/tieba/ProductCardFilter;"

@Suppress("unused")
val hidePostProductCardsPatch = patch(
    name = "Hide Post Product Cards",
    description = "Hides product lists in the first post while keeping ordinary links.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    dependsOn(tiebaExtensionPatch)

    execute {
        val holder = "Lcom/baidu/tieba/pb/pb/main/PbFirstFloorViewHolder;"
        val candidates = classDefByStrings("feed_landmine_goods")
        val binder = candidates.single { candidate ->
            candidate.methods.any { holder in it.parameterTypes }
        }
        val bind = mutableClassDefBy(binder).methods.single {
            holder in it.parameterTypes && it.calls("Lcom/baidu/tieba/pb/pb/main/PbLinkGoodsRootView;")
        }
        val call = bind.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "Lcom/baidu/tbadk/core/data/ThreadData;->getGoodsDataList()Ljava/util/List;"
        )
        val result = checkNotNull(bind.implementation).instructions[call + 1]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
        val register = (result as OneRegisterInstruction).registerA
        bind.replaceInstruction(call, BuilderInstruction21s(Opcode.CONST_16, register, 0))
        bind.removeInstruction(call + 1)

        val component = "Ltbclient/ComponentFactory;"
        val type = "$component->component:Ljava/lang/String;"
        val parser = candidates.flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes.firstOrNull() == "Ljava/util/List;" &&
                it.hasString("feed_landmine_goods") && it.readsObject(type)
        }
        val parse = bind.referenceIndex(Opcode.INVOKE_STATIC, parser.toString())
        val items = bind.registerName(bind.implementation!!.instructions[parse].registersUsed.first())
        bind.addInstructions(parse, """
            invoke-static/range {$items .. $items}, $FILTER->filter(Ljava/util/List;)Ljava/util/List;
            move-result-object $items
        """)
        mutableClassDefBy(FILTER).methods.single { it.name == "componentType" }.addInstructions(0, """
            check-cast p0, $component
            iget-object p0, p0, $type
            return-object p0
        """)
    }
}
