package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideForumEntryBubblesPatch = patch(
    name = "Hide Forum Entry Bubbles",
    description = "Hides activity and trending forum guide bubbles on the forum tab.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val marker = "forumTabBizGuideData"
        mutableClassDefBy(classDefByStrings(marker).single()).methods.single {
            it.parameterTypes == listOf("Lcom/baidu/tbadk/module/EnterForumGuideTransEvent;") &&
                it.returnType == "V" && it.hasString(marker)
        }.returnEarly()
    }
}
