package app.jofslash.patches.steam.reading

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.jofslash.patches.steam.shared.onPageStarted
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val blackThemePatch = bytecodePatch(
    name = "Black theme",
    description = "Makes the background of the store and community pages black. The app's own screens, " +
            "such as the library and Steam Guard, keep their colors.",
    default = true
) {
    category("Reading")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageStarted("blackTheme")
        onPageFinished("blackTheme")
    }
}
