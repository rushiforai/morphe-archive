package app.sjshb57.patches.weibo.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.referenceIndices
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.sjshb57.patches.weibo.weiboMethod
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideSearchAudioPatch = patch(
    name = "Hide Search Audio",
    description = "Hides the hot audio promotion on discovery and search pages.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Search")

    execute {
        val header = weiboMethod("ui/discoverytrend/ui/DTHeaderSearch",
            "setData(Lcom/weico/international/flux/model/SearchTopicEntry;)V")
        val start = header.hotAudioStart()
        val end = header.implementation!!.instructions.indices.first {
            it > start && header.implementation!!.instructions[it].opcode == Opcode.RETURN_VOID
        }
        check(header.implementation!!.instructions[start - 1].opcode == Opcode.IF_EQZ)
        header.replaceInstruction(start, "const/16 v2, 0x8")
        header.removeInstructions(start + 1, end - start - 1)
        header.addInstructions(start + 1, "invoke-virtual {v1, v2}, Landroid/widget/TextView;->setVisibility(I)V")

        val search = weiboMethod("ui/search/SearchDefaultFragment", "displaySearchHot()V")
        val audio = search.hotAudioStart()
        val last = search.implementation!!.instructions.lastIndex
        check(search.implementation!!.instructions[last].opcode == Opcode.RETURN_VOID)
        search.replaceInstruction(audio, "iget-object v0, p0, Lcom/weico/international/ui/search/SearchDefaultFragment;->searchAudio:Landroid/widget/TextView;")
        search.removeInstructions(audio + 1, last - audio - 1)
        search.addInstructions(audio + 1, """
            if-eqz v0, :done
            const/16 v1, 0x8
            invoke-virtual {v0, v1}, Landroid/widget/TextView;->setVisibility(I)V
            :done
        """.trimIndent())
    }
}

private fun MutableMethod.hotAudioStart(): Int {
    val tip = referenceIndices(Opcode.SGET_OBJECT,
        $$"Lcom/weico/international/manager/TipsCenter$Tip;->STR_HOT_AUDIO:Lcom/weico/international/manager/TipsCenter$Tip;"
    ).single()
    val start = tip - 1
    val center = referenceIndices(Opcode.SGET_OBJECT,
        "Lcom/weico/international/manager/TipsCenter;->INSTANCE:Lcom/weico/international/manager/TipsCenter;")
    if (start !in center) throw PatchException("Unexpected hot audio lookup in $name")
    return start
}
