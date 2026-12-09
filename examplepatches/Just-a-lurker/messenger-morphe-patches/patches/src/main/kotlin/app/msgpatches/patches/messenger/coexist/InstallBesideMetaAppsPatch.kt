/*
 * The permission half follows Hushfacebook
 * (https://github.com/SysAdminDoc/Hushfacebook, GPL-3.0), facebook/coexist,
 * rewritten for messenger-morphe-patches, 2026.
 */
package app.msgpatches.patches.messenger.coexist

import app.msgpatches.patches.messenger.shared.extensionPatch
import app.msgpatches.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

/** The manifest half: both shared permissions renamed wherever the manifest names one. */
private val renameSharedPermissionsPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.renameSharedPermissions() }
    }
}

/**
 * Lets stock Facebook, Facebook Lite, Business Suite and Workplace install and update beside a
 * re-signed Messenger. See SharedPermissions.kt for which permissions collide and why they're
 * renamed rather than taken out.
 *
 * The code half follows the manifest: Messenger's code names FB_APP_COMMUNICATION when it registers
 * a receiver only its family may reach and when it sends a broadcast only its family may receive.
 * Left alone they'd name a permission this build no longer holds, and those broadcasts would stop
 * reaching Messenger itself.
 */
@Suppress("unused")
val installBesideMetaAppsPatch = bytecodePatch(
    name = "Install beside Meta's apps",
    description = "Lets stock Facebook, Facebook Lite, Business Suite and Workplace install and update " +
        "beside this re-signed Messenger. Without it, Android refuses one of them because they share two " +
        "permissions with Messenger. Works as soon as you patch it in, with no switch.",
    default = true,
) {
    dependsOn(renameSharedPermissionsPatch, extensionPatch)
    compatibleWith(COMPATIBILITY_MESSENGER)

    execute {
        routeSharedLiterals()
    }
}
