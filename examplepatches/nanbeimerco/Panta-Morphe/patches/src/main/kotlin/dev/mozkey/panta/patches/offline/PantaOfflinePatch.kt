package dev.mozkey.panta.patches.offline

import com.akshaykadam.pixelboard.patches.gboard.shared.childElements
import com.akshaykadam.pixelboard.patches.gboard.shared.manifestAndroidAttribute
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import org.w3c.dom.Document

/** Without this permission the OS refuses every socket the app opens, whatever code opens it. */
internal const val INTERNET_PERMISSION = "android.permission.INTERNET"

internal val pantaOfflineResourcePatch = resourcePatch(
    description = "Remove the INTERNET permission so that the keyboard cannot reach the network.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    // Last of all: no other patch may add the permission back after this one.
    finalize {
        document("AndroidManifest.xml").use { manifestDocument ->
            removeInternetPermission(manifestDocument)
        }
    }
}

/** Removes every <uses-permission> for INTERNET; returns how many there were. */
internal fun removeInternetPermission(manifestDocument: Document): Int {
    val manifest = manifestDocument.documentElement
    val found = (manifest.childElements("uses-permission") + manifest.childElements("uses-permission-sdk-23"))
        .filter { it.manifestAndroidAttribute("name") == INTERNET_PERMISSION }
        .toList()
    found.forEach { manifest.removeChild(it) }
    return found.size
}
