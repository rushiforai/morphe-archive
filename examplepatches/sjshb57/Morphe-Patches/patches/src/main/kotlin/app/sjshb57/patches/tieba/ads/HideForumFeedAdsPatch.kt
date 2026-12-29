package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls

@Suppress("unused")
val hideForumFeedAdsPatch = patch(
    name = "Hide Forum Feed Ads",
    description = "Prevents ad insertion in forum feeds while keeping pinned threads and recommendations.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val parser = "Lcom/baidu/tieba/forum/data/protobuf/BaseForumResParser;"
        mutableClassDefBy(parser).methods.single {
            it.returnType == "V" && "Ltbclient/BannerList;" in it.parameterTypes &&
                it.calls("Lcom/baidu/tieba/ad/under/service/IFrsAdxInsertService;")
        }.returnEarly()
    }
}
