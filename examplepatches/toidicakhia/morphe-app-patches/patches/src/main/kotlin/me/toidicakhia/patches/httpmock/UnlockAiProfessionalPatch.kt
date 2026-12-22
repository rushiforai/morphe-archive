package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.HTTPMOCK_COMPATIBILITY

@Suppress("unused")
val unlockAiProfessionalPatch = patch(
    name = "Unlock AI Professional",
    description = "Grants the AI assistant the Professional tier entitlement.",
    default = true,
) {
    compatibleWith(HTTPMOCK_COMPATIBILITY)
    dependsOn(bypassPairIpPatch)
    dependsOn(httpMockPayloadWorkspacePatch)

    execute {
        HttpMockPayloadWorkspace.enableAiProfessional()
    }
}
