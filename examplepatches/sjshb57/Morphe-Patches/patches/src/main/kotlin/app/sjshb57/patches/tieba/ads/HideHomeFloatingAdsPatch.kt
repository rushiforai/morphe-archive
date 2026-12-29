package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls

@Suppress("unused")
val hideHomeFloatingAdsPatch = patch(
    name = "Hide Home Floating Ads",
    description = "Hides the floating ad on the home feed without changing post pages.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val view = "Lcom/baidu/tbadk/widget/RightFloatLayerView;"
        mutableClassDefBy(view).methods.single {
            it.returnType == "Z" && it.parameterTypes.size == 1 && it.calls(view)
        }.returnEarly(false)
    }
}
