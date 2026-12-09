/*
 * Adapted from Hushfacebook (https://github.com/SysAdminDoc/Hushfacebook, GPL-3.0),
 * facebook/ads/DisableAudienceNetworkPatch.kt, for messenger-morphe-patches, 2026.
 */
package app.msgpatches.patches.messenger.ads.audiencenetwork

import app.morphe.patcher.patch.resourcePatch
import app.msgpatches.patches.messenger.shared.disableManifestComponents
import app.msgpatches.patches.shared.Constants.COMPATIBILITY_MESSENGER

private val AUDIENCE_NETWORK_COMPONENTS = setOf(
    "com.facebook.ads.AudienceNetworkActivity",
)

@Suppress("unused")
val disableAudienceNetworkPatch = resourcePatch(
    name = "Disable Audience Network",
    description = "Disables Audience Network components in Messenger's manifest so third-party ad " +
        "SDK activities cannot start.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)

    execute {
        document("AndroidManifest.xml").use {
            it.disableManifestComponents("Disable Audience Network", AUDIENCE_NETWORK_COMPONENTS)
        }
    }
}
