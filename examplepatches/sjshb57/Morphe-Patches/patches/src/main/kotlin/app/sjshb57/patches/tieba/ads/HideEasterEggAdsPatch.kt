package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideEasterEggAdsPatch = patch(
    name = "Hide Easter Egg Ads",
    description = "Skips home screen Easter egg ads and Chinese New Year campaign dialogs.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val parser = classDefByStrings("easter_egg").single()
        mutableClassDefBy(parser).methods.single {
            it.parameterTypes == listOf("Lorg/json/JSONObject;") && it.returnType == "V" &&
                it.hasString("easter_egg") && it.hasString("floating_icon")
        }.returnEarly()

        val check = "CNYDialogPreCheckLogic 当前是否可以进行插楼："
        mutableClassDefBy(classDefByStrings(check).single()).methods.single {
            it.returnType == "Z" && it.hasString(check)
        }.returnEarly(false)
    }
}
