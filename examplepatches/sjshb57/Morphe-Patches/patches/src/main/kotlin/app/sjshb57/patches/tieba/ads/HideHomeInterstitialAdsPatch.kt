package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls

@Suppress("unused")
val hideHomeInterstitialAdsPatch = patch(
    name = "Hide Home Interstitial Ads",
    description = "Skips home interstitial requests and lets the dialog queue continue.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val owner = classDefByStrings("key_home_insert_ad_show_time").single()
        mutableClassDefBy(owner).methods.single {
            it.returnType == "Z" && it.parameterTypes.size == 6 &&
                it.parameterTypes.take(4) == listOf("Ljava/lang/String;", "I", "I", "J") &&
                it.parameterTypes.last() == "Z" && it.calls(owner.type)
        }.returnEarly(false)
    }
}
