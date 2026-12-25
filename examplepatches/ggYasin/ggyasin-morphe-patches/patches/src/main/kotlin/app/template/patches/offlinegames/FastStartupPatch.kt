package app.template.patches.offlinegames

import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val fastOfflineGamesStartupPatch = rawResourcePatch(
    name = "Fast Offline Games startup",
    description = "Stops the loading screen waiting for Firebase/Remote Config and country " +
        "lookup, and initializes ads in the background. On 3.17.1 the consent information request " +
        "gets a one-second timeout.",
    default = false,
) {
    compatibleWith(OFFLINE_GAMES_COMPATIBILITY)
    dependsOn(offlineGamesNativeLoaderPatch)

    execute {
        val edits = if (packageMetadata.versionName == "3.17.1") startupEdits + startupConsentTimeout else startupEdits
        patchOfflineGamesLibrary(edits)
    }
}
