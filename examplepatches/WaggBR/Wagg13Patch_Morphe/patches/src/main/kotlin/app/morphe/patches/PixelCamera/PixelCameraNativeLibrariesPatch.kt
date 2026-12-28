// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraNativeLibrariesPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml

/**
 * Dalle app con targetSdk 31+ (Android 12+) le librerie pubbliche del vendor, come libOpenCL.so,
 * sono visibili solo se dichiarate nel manifest con <uses-native-library>. La Pixel Camera dichiara
 * solo quelle dei Pixel, quindi sul OnePlus libOpenCL.so risultava "not found" / "not accessible".
 */
private val VENDOR_LIBRARIES = listOf("libOpenCL.so")

@Suppress("unused")
val pixelCameraNativeLibrariesPatch = resourcePatch(
    description = "Dichiara nel manifest la libreria OpenCL del telefono (libOpenCL.so, GPU Adreno), così Android la " +
        "rende visibile alla fotocamera e HDR+ può usare la GPU: elaborazione delle foto più veloce.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            VENDOR_LIBRARIES.forEach { name ->
                val existing = application.elements("uses-native-library")
                    .firstOrNull { it.attribute("android:name") == name }
                if (existing != null) {
                    existing.setAttribute("android:required", "false")
                } else {
                    application.appendChild("uses-native-library") {
                        setAttribute("android:name", name)
                        setAttribute("android:required", "false")
                    }
                }
            }
        }
    }
}
