package app.sjshb57.patches.weibo.search

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.weiboMethod
import app.sjshb57.patches.weibo.referenceIndices
import app.sjshb57.patches.weibo.replaceStringCall
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideSearchHotIconsPatch = patch(
    name = "Hide Search Hot Icons",
    description = "Hides icons next to hot search entries.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Search")

    execute {
        val header = weiboMethod("ui/discoverytrend/ui/DTHeaderSearch",
            "displaySearchItem(Lcom/weico/international/flux/model/SearchHotEntry;ILcom/weico/international/activity/v4/ViewHolder;)V")
        val search = weiboMethod(
            $$"ui/search/SearchDefaultFragment$initListener$3",
            "onBindViewHolder(Lcom/weico/international/view/RecyclerViewHolder;I)V")
        val icon = "Lcom/weico/international/flux/model/SearchHotEntry;->getIcon()Ljava/lang/String;"
        listOf(header to 1, search to 2).forEach { (method, expected) ->
            val calls = method.referenceIndices(Opcode.INVOKE_VIRTUAL, icon)
            check(calls.size == expected)
            method.replaceStringCall(calls.first(), "")
        }
    }
}
