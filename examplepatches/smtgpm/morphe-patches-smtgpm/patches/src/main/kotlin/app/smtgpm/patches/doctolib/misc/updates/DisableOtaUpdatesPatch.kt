/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.misc.updates

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.smtgpm.patches.doctolib.shared.Constants.COMPATIBILITY_DOCTOLIB
import org.w3c.dom.Element

/**
 * Doctolib's interface is JavaScript, and Expo Updates can replace it from
 * www.doctolib.fr/mobile-ota-server without a new APK. With `expo.modules.updates.ENABLED`
 * false the app always runs the JavaScript bundled in the APK, so the patched app stays the
 * version that was patched and tested. New features arrive with new APKs, as for any app.
 */
@Suppress("unused")
val disableOtaUpdatesPatch = resourcePatch(
    name = "Disable over-the-air updates",
    description = "Keeps the app's built-in interface code instead of downloading newer code " +
        "from Doctolib, so the patched app does not change behind your back.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOCTOLIB)

    execute {
        document("AndroidManifest.xml").use { document ->
            val metaData = document.getElementsByTagName("meta-data")
            val enabled = (0 until metaData.length).map { metaData.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == "expo.modules.updates.ENABLED" }
                ?: throw PatchException("expo.modules.updates.ENABLED not found")
            enabled.setAttribute("android:value", "false")
        }
    }
}
