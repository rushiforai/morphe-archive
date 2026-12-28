/*
 * Copyright 2026 hyzor
 * https://github.com/hyzor/hyzor-morphe-patches
 *
 * Nova Launcher location-permission patch for 9.0.9.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.nova.shared.Constants.NOVA_LAUNCHER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import org.w3c.dom.Element

/**
 * Location permissions that let Nova read approximate or precise device location.
 * Include background location as a guard for future versions that may declare it.
 */
private val LOCATION_PERMISSIONS = setOf(
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_BACKGROUND_LOCATION",
)

private val REQUIRED_LOCATION_PERMISSIONS = setOf(
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_FINE_LOCATION",
)

/**
 * Removes Nova's location permissions entirely. The current 9.0.9 manifest declares coarse and
 * fine location, but not ACCESS_BACKGROUND_LOCATION. Removing only the background permission
 * would therefore leave location access available. Removing both foreground permissions is the
 * reliable manifest-level way to prevent location access; location-dependent features stop
 * working as a result.
 */
@Suppress("unused")
val removeLocationPatch = patch(
    name = "Remove location permissions",
    description = "Removes Nova's approximate and precise location permissions, preventing it " +
        "from accessing device location. Location-based features that require these permissions " +
        "stop working.",
    default = true,
) {
    compatibleWith(NOVA_LAUNCHER)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val removed = mutableSetOf<String>()

            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val elements = manifest.getElementsByTagName(tag)
                val matches = (0 until elements.length).mapNotNull { index ->
                    val element = elements.item(index) as? Element ?: return@mapNotNull null
                    element.takeIf { it.getAttribute("android:name") in LOCATION_PERMISSIONS }
                }
                matches.forEach {
                    removed += it.getAttribute("android:name")
                    it.parentNode.removeChild(it)
                }
            }

            val missing = REQUIRED_LOCATION_PERMISSIONS - removed
            if (missing.isNotEmpty()) {
                throw PatchException(
                    "Nova Launcher: expected location permissions were not found in " +
                        "AndroidManifest.xml: ${missing.joinToString()}. Re-resolve this patch " +
                        "against the current Nova Launcher version.",
                )
            }
        }
    }
}
