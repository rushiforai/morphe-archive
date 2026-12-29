package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.readsObject

@Suppress("unused")
val hidePostCommentAdsPatch = patch(
    name = "Hide Post Comment Ads",
    description = "Prevents inline ads and game promotions in post replies, including reloaded comments.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val insert = classDefByStrings("PbComment接口返回").single()
        mutableClassDefBy(insert).methods.single {
            it.returnType == "V" && it.hasString("PB_COMMENT") && it.hasString("advertAppList") &&
                it.hasString("tempDataList")
        }.returnEarly()

        val legacy = mutableClassDefBy(classDefByStrings("mHistoryFunAdList").single())
        for (marker in listOf("adx_parse_start", "native_parse_start", "mHistoryFunAdList")) {
            legacy.methods.single { it.returnType == "V" && it.hasString(marker) }.returnEarly()
        }

        val ads = "Ltbclient/BannerList;->comment_game_ad:Ljava/util/List;"
        classDefByStrings("appData.advertAppInfo").flatMap { it.methods }.single {
            it.returnType == "V" && it.hasString("app.ext_info") &&
                "Ltbclient/PbPage/DataRes;" in it.parameterTypes && it.readsObject(ads)
        }.getMutableMethod().clearFieldRead(ads)
    }
}
