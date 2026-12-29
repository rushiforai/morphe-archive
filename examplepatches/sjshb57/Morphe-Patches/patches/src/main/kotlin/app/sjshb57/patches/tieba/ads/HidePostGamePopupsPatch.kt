package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.postDataConverter

@Suppress("unused")
val hidePostGamePopupsPatch = patch(
    name = "Hide Post Game Popups",
    description = "Prevents delayed game download and reservation web popups in posts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val popup = "Ltbclient/PbPage/DataRes;->pb_game_pop:Ltbclient/PbPage/PbGamePop;"
        postDataConverter(popup).clearFieldRead(popup)
    }
}
