package app.leoo0x1.patches.pixelcamera.debloat

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Optional or legacy manifest components that are not needed for normal camera use:
 * legacy Google Analytics v4, the Compose preview debug activity, retail-demo and Pact
 * camera servers, Wear remote control/DataLayer, the Sideline camera-HAL updater and
 * KeepAlive boot/prewarm jobs.
 */
private val DISABLED_COMPONENTS = listOf(
    "receiver" to "com.google.android.gms.analytics.AnalyticsReceiver",
    "service" to "com.google.android.gms.analytics.AnalyticsService",
    "service" to "com.google.android.gms.analytics.AnalyticsJobService",
    "activity" to "androidx.compose.ui.tooling.PreviewActivity",
    "service" to "com.google.android.apps.camera.retaildemo.RetailDemoEndpointService",
    "service" to "com.google.android.apps.camera.pact.PactCameraServerHostService",
    "service" to "com.google.android.apps.camera.remotecontrol.RemoteControlService",
    "service" to "com.google.android.apps.camera.wear.wearv2.DataLayerListenerService",
    "receiver" to "com.google.android.apps.camera.sideline.SidelineBroadcastReceiver",
    "service" to "com.google.android.apps.camera.sideline.SidelineInstallerService",
    "service" to "com.google.android.apps.camera.sideline.SidelineJobService",
    "receiver" to "com.google.android.apps.camera.keepalive.KeepAliveBroadcastReceiver",
    "service" to "com.google.android.apps.camera.keepalive.ProcessGcService",
)

/**
 * Disables optional background and integration components. Wear remote shutter, Google
 * Photos Pact integration, retail-demo mode and boot-time prewarm stop working; the
 * camera itself is unaffected.
 */
@Suppress("unused")
val disableOptionalComponentsPatch = patch(
    name = "Disable optional background components",
    description = "Disables legacy Google Analytics v4, the Compose preview debug activity, " +
        "retail-demo and Pact camera servers, Wear remote control, the Sideline camera-HAL " +
        "updater and KeepAlive prewarm jobs. Wear remote shutter, Google Photos camera-server " +
        "integration and retail-demo mode stop working; the camera itself is unaffected.",
    default = false
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            DISABLED_COMPONENTS.forEach { (tag, name) ->
                manifest.elements(tag)
                    .filter { it.attribute("android:name") == name }
                    .toList()
                    .forEach { it.setAttribute("android:enabled", "false") }
            }
        }
    }
}
