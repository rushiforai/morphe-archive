package app.leoo0x1.patches.pixelcamera.hardening

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Release-build debug providers, local IPC services and a store marketing deep link that
 * are exported without a manifest permission. Several only have code-level caller checks,
 * which is weaker than not exporting them at all.
 */
private val UNEXPORTED_COMPONENTS = listOf(
    "provider" to "com.google.android.apps.camera.debug.contentprovider.DebugContentProvider",
    "provider" to "com.google.android.apps.camera.debug.shottracker.db.DbDebugDumper",
    "provider" to "com.google.android.apps.camera.debug.metrics.MetricsProvider",
    "service" to "com.google.android.apps.camera.pact.PactCameraServerHostService",
    "service" to "com.google.android.apps.camera.remotecontrol.RemoteControlService",
    "service" to "com.google.android.apps.camera.prewarm.ProcessingBoostService",
    "service" to "com.google.android.apps.camera.retaildemo.RetailDemoEndpointService",
    "activity-alias" to "com.android.camera.CameraDeepLinkActivity",
)

/**
 * Sets `android:exported="false"` on the debug, IPC and marketing components while
 * leaving them available to Pixel Camera itself.
 */
@Suppress("unused")
val hardenExportedComponentsPatch = patch(
    name = "Harden exported components",
    description = "Stops other apps from accessing Pixel Camera's exported debug providers, " +
        "Pact camera server, Wear remote control, ProcessingBoost/retail demo services and " +
        "store marketing deep-link alias. The components keep working inside the app."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            UNEXPORTED_COMPONENTS.forEach { (tag, name) ->
                manifest.elements(tag)
                    .filter { it.attribute("android:name") == name }
                    .toList()
                    .forEach { it.setAttribute("android:exported", "false") }
            }
        }
    }
}
