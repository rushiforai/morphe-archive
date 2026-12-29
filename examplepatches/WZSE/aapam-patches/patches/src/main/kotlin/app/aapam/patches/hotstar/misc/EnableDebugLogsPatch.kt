package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val HEADER_SPOOF_HELPER_TYPE = "Lapp/aapam/extension/hotstar/HeaderSpoofHelper;"

@Suppress("unused")
val enableDebugLogsPatch = patch(
    name = "Enable debug logs",
    description = "Enables diagnostic logs for troubleshooting TV patches.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
    extendWith("extensions/extension.mpe")

    execute {
        val helperClass = mutableClassDefBy(HEADER_SPOOF_HELPER_TYPE)
        val method = helperClass.methods.firstOrNull {
            it.name == "isDebugLoggingEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isDebugLoggingEnabled() not found in $HEADER_SPOOF_HELPER_TYPE")

        method.returnEarly(true)
    }
}
