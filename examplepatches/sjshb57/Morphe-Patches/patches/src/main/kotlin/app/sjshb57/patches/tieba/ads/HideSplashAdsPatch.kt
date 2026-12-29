package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideSplashAdsPatch = patch(
    name = "Hide Splash Ads",
    description = "Uses the built-in splash skip path on startup and resume.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val helper = "Lcom/baidu/tieba/ad/under/utils/SplashForbidAdHelperKt;"
        mutableClassDefBy(helper).methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                it.hasString("account_member_type") && it.calls(helper)
        }.returnEarly(true)
    }
}
