package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val skipAgeCheckPatch = bytecodePatch(
    name = "Skip age check",
    description = "Skips the page that asks for your date of birth before a game's page. Games your " +
            "account's settings hide stay hidden.",
    default = false
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageFinished("skipAgeCheck")
    }
}
