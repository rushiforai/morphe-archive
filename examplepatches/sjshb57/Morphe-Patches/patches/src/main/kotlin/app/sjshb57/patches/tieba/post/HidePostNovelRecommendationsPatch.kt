package app.sjshb57.patches.tieba.post

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hidePostNovelRecommendationsPatch = patch(
    name = "Hide Post Novel Recommendations",
    description = "Hides novel recommendation cards in the first post of a thread.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    execute {
        mutableClassDefBy("Lcom/baidu/tieba/tbadkcore/data/PostData;").methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "Ltbclient/NovelRecomCard;"
        }.returnEarly(null)
    }
}
