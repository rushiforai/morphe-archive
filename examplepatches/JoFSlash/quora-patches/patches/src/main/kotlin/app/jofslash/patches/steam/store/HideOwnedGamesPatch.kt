package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.jofslash.patches.steam.shared.onPageStarted
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideOwnedGamesPatch = bytecodePatch(
    name = "Hide owned games",
    description = "Hides the games you own or ignore in the store's result pages and lists, but not in the suggestions shown while you type.",
    default = false
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageStarted("hideOwned")
        onPageFinished("hideOwned")
    }
}
