/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches), GPLv3.
 */

package dev.hyzor.patches.shared.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import dev.hyzor.patches.shared.gms.GmsCoreLists.ACTIONS
import dev.hyzor.patches.shared.gms.GmsCoreLists.AUTHORITIES
import dev.hyzor.patches.shared.gms.GmsCoreLists.PERMISSIONS
import org.w3c.dom.Element
import java.util.logging.Logger

/**
 * Package prefix of Morphe MicroG 8.0 and newer. Version 7 and older were called MicroG-RE and
 * used `app.revanced`; the two install side by side, and only the new one is supported.
 */
internal const val VENDOR = "app.morphe"

/** The Morphe MicroG package Google sign-in and push notifications are routed through. */
internal const val GMS_CORE_PACKAGE = "$VENDOR.android.gms"

/** Maps a Google Play services string to its Morphe MicroG counterpart, or null to keep it. */
private fun gmsCoreString(value: String): String? {
    if (value == "com.google") return VENDOR
    if (value == "com.google.android.gms") return GMS_CORE_PACKAGE
    if (value in PERMISSIONS || value in ACTIONS || value in AUTHORITIES) {
        return value.replace("com.google", VENDOR)
    }
    if (value.startsWith("content://")) {
        AUTHORITIES.firstOrNull { value.startsWith("content://$it") }?.let {
            return value.replace("content://$it", "content://" + it.replace("com.google", VENDOR))
        }
    }
    return null
}

/**
 * Routes the app's Google Play services calls to Morphe MicroG: rewrites the manifest and the
 * Play services strings in bytecode, and reports Play services as available.
 *
 * Google only signs users in to an app whose package and certificate the developer registered,
 * so a re-signed app can't use the real Play services. MicroG answers with [packageName] and
 * [certificateSha1] (lowercase hex), the stock app's own.
 */
internal fun routePlayServicesToMicroG(packageName: String, certificateSha1: String) {
    document("AndroidManifest.xml").use { document ->
        // Push messages and permissions come from Morphe MicroG instead of Play services.
        val all = document.getElementsByTagName("*")
        for (i in 0 until all.length) {
            val element = all.item(i) as? Element ?: continue
            val attributes = element.attributes
            for (j in 0 until attributes.length) {
                val attribute = attributes.item(j)
                val value = attribute.nodeValue ?: continue
                when {
                    value.contains("com.google.android.c2dm") ->
                        attribute.nodeValue = value.replace(
                            "com.google.android.c2dm",
                            "$VENDOR.android.c2dm",
                        )
                    value in PERMISSIONS ->
                        attribute.nodeValue = value.replace("com.google", VENDOR)
                }
            }
        }

        val application = document.getElementsByTagName("application").item(0) as Element
        fun metaData(name: String, value: String) = application.appendChild(
            document.createElement("meta-data").apply {
                setAttribute("android:name", name)
                setAttribute("android:value", value)
            },
        )
        // Morphe MicroG answers Google with the original package and certificate, which is
        // what the app's Google sign-in client is registered for.
        metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME", packageName)
        metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", certificateSha1)
        // The entry keeps its old name for every MicroG. MicroG 8 reads it to see whether an app
        // still needs MicroG 7, before it offers to uninstall that one.
        metaData("app.revanced.MICROG_PACKAGE_NAME", GMS_CORE_PACKAGE)

        // Android 11+ only lets the app see Morphe MicroG when it is listed in <queries>.
        val manifest = document.documentElement
        val queries = document.getElementsByTagName("queries").item(0) as Element?
            ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
        queries.appendChild(
            document.createElement("package").apply {
                setAttribute("android:name", GMS_CORE_PACKAGE)
            },
        )
    }

    val changed = replaceStrings(::gmsCoreString)
    Logger.getLogger("GmsCore support").info("Moved $changed Play services strings to Morphe MicroG")

    // GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) would
    // otherwise report Play services missing; Morphe MicroG is present.
    GooglePlayServicesAvailableFingerprint.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}
