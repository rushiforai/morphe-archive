package app.sjshb57.patches.weibo.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.referenceIndex
import app.sjshb57.patches.weibo.requireReference
import app.sjshb57.patches.weibo.weiboMethod
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableFeedAdsPatch = patch(
    name = "Disable Feed Ads",
    description = "Prevents feed ad insertion and filters existing ad posts.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Ads")

    execute {
        val manager = "Lcom/weico/international/manager/uvead/FeedAdManager;"
        val decorate = weiboMethod(
            "manager/DecorateStatusImpl",
            "rxDecorate(Ljava/util/List;)Lio/reactivex/Observable;"
        )
        val start = decorate.referenceIndex(Opcode.NEW_INSTANCE, manager)
        val query = decorate.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "$manager->queryUveAd()Lio/reactivex/ObservableTransformer;"
        )
        check(query == start + 4)
        decorate.requireReference(
            start + 3,
            Opcode.INVOKE_DIRECT,
            "$manager-><init>(Lcom/weico/international/manager/DecorateConfig;)V"
        )
        decorate.requireReference(
            query + 2,
            Opcode.INVOKE_VIRTUAL,
            "Lio/reactivex/Observable;->compose(Lio/reactivex/ObservableTransformer;)Lio/reactivex/Observable;"
        )
        check(decorate.implementation!!.instructions.subList(start, query + 4).map { it.opcode } ==
            listOf(
                Opcode.NEW_INSTANCE, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT
            ))
        decorate.removeInstructions(start, query + 4 - start)

        val filter = weiboMethod(
            "patch/impl/DefaultStatusFilterImpl",
            "filter(Ljava/util/List;JLjava/lang/String;Ljava/util/List;Ljava/lang/String;ZZ)V"
        )
        val config = filter.referenceIndex(
            Opcode.INVOKE_STATIC,
            "Lcom/weico/international/flux/manager/UMConfig;->getConfigBool\$default(Ljava/lang/String;ZILjava/lang/Object;)Z"
        )
        val instructions = filter.implementation!!.instructions
        val key = instructions[config - 3].getReference<StringReference>()?.string
        check(key == "BOOL_UVE_FEED_AD_BLOCK")
        val result = instructions[config + 1]
        check(result.opcode == Opcode.MOVE_RESULT)
        val register = result.registersUsed.single()
        filter.replaceInstruction(config + 1, "const/4 v$register, 0x1")

        val decorateFilter = weiboMethod(
            "patch/impl/DefaultStatusFilterImpl",
            "filterOnDecorate(Lcom/weico/international/model/sina/Status;)Z"
        )
        val predicate = decorateFilter.referenceIndex(
            Opcode.INVOKE_STATIC,
            "Lcom/weico/international/utility/KotlinExtendKt;->isWeiboUVEAd(Lcom/weico/international/model/sina/Status;)Z"
        )
        val filterInstructions = decorateFilter.implementation!!.instructions
        val value = filterInstructions[predicate + 2]
        val returnValue = filterInstructions[predicate + 4]
        check(filterInstructions[predicate + 1].opcode == Opcode.MOVE_RESULT &&
            value.opcode == Opcode.CONST_4 && (value as NarrowLiteralInstruction).narrowLiteral == 0 &&
            filterInstructions[predicate + 3].opcode == Opcode.IF_EQZ && returnValue.opcode == Opcode.RETURN)
        val valueRegister = value.registersUsed.single()
        check(returnValue.registersUsed.single() == valueRegister)
        decorateFilter.replaceInstruction(predicate + 2, "const/4 v$valueRegister, 0x1")
    }
}
