package app.aapam.patches.sunnxt.ads

import app.aapam.patches.sunnxt.shared.Constants
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val autoMuteLiveAdsPatch = patch(
    name = "Auto-mute live ads",
    description = "Automatically mutes the TV during live ad breaks and unmutes when the show returns. Use your remote's volume buttons to unmute anytime. Supported on select live channels only (e.g., Sun TV HD, KTV HD, Surya HD).",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_SUN_NXT_TV)
    category("Android TV")
    dependsOn(liveAdHooksPatch)

    execute {
        val helper = mutableClassDefBy(LIVE_AD_HELPER)
        val flagMethod = helper.methods.firstOrNull {
            it.name == "isAutoMuteEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isAutoMuteEnabled() not found in $LIVE_AD_HELPER")
        flagMethod.returnEarly(true)
    }
}
