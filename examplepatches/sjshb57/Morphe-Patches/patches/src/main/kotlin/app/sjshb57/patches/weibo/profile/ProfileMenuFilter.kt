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
            val filters = hiddenItems.groupBy({ it.first }, { it.second }).entries.joinToString("\n") { (getter, values) ->
                val comparisons = values.joinToString("\n") { value ->
                    """
                        const-string t4, "$value"
                        invoke-static {t3, t4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
                        move-result t4
                        if-nez t4, :next
                    """.trimIndent()
                }
                """
                    invoke-virtual {t2}, $DRAWER_INFO->$getter()Ljava/lang/String;
                    move-result-object t3
                    $comparisons
                """.trimIndent()
            }
            method.addInstructions(0, """
                new-instance t0, Ljava/util/ArrayList;
                invoke-direct {t0}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object t1
                :next
                invoke-interface {t1}, Ljava/util/Iterator;->hasNext()Z
                move-result t2
                if-eqz t2, :done
                invoke-interface {t1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object t2
                check-cast t2, $DRAWER_INFO
                $filters
                invoke-virtual {t0, t2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next
                :done
                move-object p1, t0
            """.trimIndent())
        } finally {
            hiddenItems.clear()
        }
    }
}
