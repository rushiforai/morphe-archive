package app.sjshb57.patches.weibo.discovery

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.weiboMethod
import app.sjshb57.patches.weibo.referenceIndices
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideFirstDiscoveryEntryPatch = patch(
    name = "Hide First Discovery Entry",
    description = "Hides the first entry in the discovery shortcuts.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Discovery")

    execute {
        val method = weiboMethod("ui/discoverytrend/ui/DTHeaderDiscovery", "setData(Ljava/util/List;)V")
        val first = method.referenceIndices(Opcode.INVOKE_STATIC,
            "Lkotlin/collections/CollectionsKt;->getOrNull(Ljava/util/List;I)Ljava/lang/Object;").first()
        val instructions = method.implementation!!.instructions
        check(instructions[first + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val result = instructions[first + 1].registersUsed.single()
        val display = method.referenceIndices(Opcode.INVOKE_DIRECT_RANGE,
            "Lcom/weico/international/ui/discoverytrend/ui/DTHeaderDiscovery;->displayItemDiscovery(Lcom/weico/international/flux/model/DiscoverInfo;IIILcom/weico/international/activity/v4/ViewHolder;)V").first()
        check(display > first)
        val displayRegisters = instructions[display].registersUsed
        check(displayRegisters.size == 6)
        val holder = displayRegisters.last()
        method.replaceInstruction(first + 1, "const/4 v$result, 0x0")
        val tipId = resourceId(ResourceType.ID, "trend_tip1").toString(16)
        method.addInstructions(display + 1, """
            const v0, 0x$tipId
            invoke-virtual {v$holder, v0}, Lcom/weico/international/activity/v4/ViewHolder;->getImageView(I)Landroid/widget/ImageView;
            move-result-object v0
            if-eqz v0, :done
            const/16 v2, 0x8
            invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setVisibility(I)V
            :done
        """.trimIndent())
    }
}
