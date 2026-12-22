package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.HTTPMOCK_COMPATIBILITY

@Suppress("unused")
val unlockThemesPatch = patch(
    name = "Unlock themes",
    description = "Unlocks all theme colors and removes theme purchase prompts.",
    default = true,
) {
    compatibleWith(HTTPMOCK_COMPATIBILITY)
    dependsOn(bypassPairIpPatch)
    dependsOn(httpMockPayloadWorkspacePatch)

    execute {
        HttpMockPayloadWorkspace.enableThemes()
    }
}
