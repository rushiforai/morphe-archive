package app.rivo.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.rivo.patches.shared.Constants.COMPATIBILITY_RIVO
import org.w3c.dom.Element

/**
 * Rivo's launcher application is a Google Play PairIP license wrapper.
 * Re-signed builds fail its license check and are killed at startup.
 *
 * Point the manifest at the real Application class instead. The wrapper is
 * only responsible for the license check; the app initializes itself from
 * [RivoApp] as usual.
 */
@Suppress("unused")
val bypassPairipPatch = patch(
    name = "Bypass PairIP",
    description = "Bypasses the Google Play PairIP license wrapper so re-signed builds can start.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RIVO)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:name", "com.grinch.rivo4.RivoApp")
        }
    }
}
