package app.template.patches.offlinegames

import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val unlimitedSaveMePatch = rawResourcePatch(
    name = "Unlimited Save me",
    description = "Removes the per-run limit in Jump and the stage and session limits in Matching Numbers " +
        "when a rescue is available. The usual reward and board checks still apply.",
    default = false,
) {
    compatibleWith(OFFLINE_GAMES_3171_COMPATIBILITY)
    dependsOn(offlineGamesNativeLoaderPatch)

    execute {
        patchOfflineGamesLibrary(saveMeEdits)
    }
}
