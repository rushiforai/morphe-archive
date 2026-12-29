package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val disablePersonalizedAdsPatch = patch(
    name = "Disable Personalized Ads",
    description = "Uses the local opt-out for personalized ads without changing account settings.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        mutableClassDefBy("Lcom/baidu/tbadk/TbSingleton;").methods.single {
            it.name == "getPersonalizedAdSwitch" && it.parameterTypes.isEmpty() && it.hasString("key_personalized_ad_switch")
        }.returnEarly(1)
    }
}
