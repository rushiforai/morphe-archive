package app.aapam.patches.sunnxt.ads

import app.aapam.patches.sunnxt.shared.Constants
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val autoSkipLiveAdsPatch = patch(
    name = "Auto-skip ad breaks",
    description = "Automatically skips past ad breaks to the next part of the show when watching behind live. Supported on select live channels only (e.g., Sun TV HD, KTV HD, Surya HD).",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_SUN_NXT_TV)
    category("Android TV")
    dependsOn(liveAdHooksPatch)

    execute {
        val helper = mutableClassDefBy(LIVE_AD_HELPER)
        val flagMethod = helper.methods.firstOrNull {
            it.name == "isAutoSkipEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isAutoSkipEnabled() not found in $LIVE_AD_HELPER")
        flagMethod.returnEarly(true)
    }
}
