package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.weibo.weiboMethod

private const val DRAWER_INFO = "Lcom/weico/international/ui/drawer/DrawerInfo;"
private val hiddenItems = linkedSetOf<Pair<String, String>>()

internal fun hideProfileMenuTypes(vararg types: String) {
    types.forEach { hiddenItems.add("getType" to it) }
}

internal fun hideProfileMenuTitles(vararg titles: String) {
    titles.forEach { hiddenItems.add("getTitle" to it) }
}

internal val profileMenuFilterPatch = patch {
    execute { hiddenItems.clear() }

    finalize {
        try {
            if (hiddenItems.isEmpty()) return@finalize
            val method = weiboMethod("ui/mainprofile/MainProfileViewModel", "postValue2DrawerInfo(Ljava/util/List;)V")
            check(method.implementation!!.registerCount >= 7)
            val filters = hiddenItems.groupBy({ it.first }, { it.second }).entries.joinToString("\n") { (getter, values) ->
                val comparisons = values.joinToString("\n") { value ->
                    """
                        const-string v4, "$value"
                        invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
                        move-result v4
                        if-nez v4, :next
                    """.trimIndent()
                }
                """
                    invoke-virtual {v2}, $DRAWER_INFO->$getter()Ljava/lang/String;
                    move-result-object v3
                    $comparisons
                """.trimIndent()
            }
            method.addInstructions(0, """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                invoke-interface/range {p1 .. p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :next
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :done
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                check-cast v2, $DRAWER_INFO
                $filters
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next
                :done
                move-object/16 p1, v0
            """.trimIndent())
        } finally {
            hiddenItems.clear()
        }
    }
}
