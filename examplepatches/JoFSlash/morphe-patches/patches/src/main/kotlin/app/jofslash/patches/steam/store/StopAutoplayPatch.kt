package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.jofslash.patches.steam.shared.onPageStarted
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val stopAutoplayPatch = bytecodePatch(
    name = "Stop autoplay",
    description = "Trailers in the store play only when you tap them.",
    default = true
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageStarted("stopAutoplay")
        onPageFinished("stopAutoplay")
    }
}
