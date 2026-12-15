package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val HEADER_SPOOF_HELPER_TYPE = "Lapp/aapam/extension/hotstar/HeaderSpoofHelper;"

@Suppress("unused")
val enableDebugLogsPatch = patch(
    name = "Enable debug logs",
    description = "Logs Hotstar network routing and CTA rewrite events to logcat under the HotstarNet tag.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        val helperClass = mutableClassDefBy(HEADER_SPOOF_HELPER_TYPE)
        val method = helperClass.methods.firstOrNull {
            it.name == "isDebugLoggingEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isDebugLoggingEnabled() not found in $HEADER_SPOOF_HELPER_TYPE")

        method.returnEarly(true)
    }
}
