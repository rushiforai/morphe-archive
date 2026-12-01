package app.frostedglass.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val NETWORK_PROVIDER_CLASS = "app.frostedglass.extension.network.NetworkInspectorInitProvider"

@Suppress("unused")
val universalNetworkInspectorPatch = patch(
    name = "Universal network inspector & domain blocker",
    description = "Logs outgoing hosts contacted by the app and lets you block/unblock any domain in 1 tap from the in-app Network tab.",
    default = false
) {
    extendWith("extensions/frosted-glass.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml is missing an <application> element.")

            val alreadyRegistered = manifest.elements("provider").any {
                it.attribute("android:name") == NETWORK_PROVIDER_CLASS
            }

            if (!alreadyRegistered) {
                application.appendChild("provider") {
                    setAttribute("android:name", NETWORK_PROVIDER_CLASS)
                    setAttribute("android:authorities", "${packageMetadata.packageName}.networkinspector.init")
                    setAttribute("android:exported", "false")
                    setAttribute("android:initOrder", "995")
                }
            }
        }
    }
}
