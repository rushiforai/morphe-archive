package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.HTTPMOCK_COMPATIBILITY

@Suppress("unused")
val unlockVipPatch = bytecodePatch(
    name = "Unlock VIP",
    description = "Unlocks permanent VIP, removes ads and upgrade prompts.",
    default = true
) {
    compatibleWith(HTTPMOCK_COMPATIBILITY)
    // The repacked app only starts with the PairIP license check bypassed
    // (and the security-check dialog disabled), so VIP always pulls it in.
    dependsOn(bypassPairIpPatch)
    dependsOn(httpMockPayloadWorkspacePatch)

    execute {
        // VIP methods only exist inside the hardened payload; the workspace
        // finalize applies them when it re-encrypts the payload.
        HttpMockPayloadWorkspace.enableVip()
    }
}
