package app.template.patches.offlinegames

import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val tapToCloseHouseAdPatch = rawResourcePatch(
    name = "Tap to close in-house ads",
    description = "Tapping the ad closes it just like the X button, including the usual reward callback.",
    default = false,
) {
    compatibleWith(OFFLINE_GAMES_COMPATIBILITY)
    dependsOn(offlineGamesNativeLoaderPatch)

    execute {
        patchOfflineGamesLibrary(listOf(houseAdStoreRedirect))
    }
}
