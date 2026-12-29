package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val disableDspAdRequestsPatch = patch(
    name = "Disable DSP Ad Requests",
    description = "Uses the built-in DSP request interceptor for splash and feed ads.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        mutableClassDefBy("Lcom/baidu/tieba/adx/waterfall/dsp/intercept/DspInterceptManager;").methods.single {
            it.returnType == "Z" && it.parameterTypes.size == 1 && it.hasString("DspIntercept") && it.hasString("request")
        }.returnEarly(true)
    }
}
