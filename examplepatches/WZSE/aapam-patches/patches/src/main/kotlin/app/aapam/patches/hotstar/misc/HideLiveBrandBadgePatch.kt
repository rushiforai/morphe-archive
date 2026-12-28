package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideLiveBrandBadgePatch = patch(
    name = "Hide live brand badge",
    description = "Hides the JioHotstar and LIVE logo overlay during live matches.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        val settingsClass = mutableClassDefBy(AAPAM_SETTINGS_CLASS)
        val flagMethod = settingsClass.methods.firstOrNull {
            it.name == "isHideLiveBrandBadgePatchEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isHideLiveBrandBadgePatchEnabled() not found in $AAPAM_SETTINGS_CLASS")
        flagMethod.returnEarly(true)

        hookPlayerConcurrencyUiView()
    }
}
