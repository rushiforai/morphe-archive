package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.feedComponentParser
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.readsObject
import app.sjshb57.patches.tieba.skipOptionalField

@Suppress("unused")
val hideVideoFeedAdsPatch = patch(
    name = "Hide Video Feed Ads",
    description = "Hides embedded video ads, vertical video feed ads and post video recommendations.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val component = "feed_videoad"
        feedComponentParser(component).skipOptionalField("Ltbclient/ComponentFactory;", component)

        mutableClassDefBy("Lcom/baidu/tbadk/switchs/VideoMiddleAdSwitch;").methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.hasString("video_bear_flow_switch")
        }.returnEarly(false)

        val ads = "Ltbclient/BannerList;->video_recommend_ad:Ljava/util/List;"
        classDefByStrings("appData.advertAppInfo").flatMap { it.methods }.single {
            it.returnType == "V" && "Ltbclient/PbPage/DataRes;" in it.parameterTypes && it.readsObject(ads)
        }.getMutableMethod().clearFieldRead(ads)
    }
}
