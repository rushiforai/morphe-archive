/*
 * Based on the GmsCore support patch of Morphe Patches, changed for Cinemana.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.template.patches.cinemana.gms

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.cinemana.gms.Constants.ACTIONS
import app.template.patches.cinemana.gms.Constants.AUTHORITIES
import app.template.patches.cinemana.gms.Constants.PERMISSIONS
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val ORIGINAL_PACKAGE_NAME = "com.shabakaty.cinemana"

/** SHA-1 of the certificate the original Cinemana app is signed with. */
private const val ORIGINAL_SIGNATURE = "92081e7c048b643de7b04a4a7103a32b19f465fe"

/** Vendor group of MicroG-RE, the GmsCore that Morphe patched apps use. */
private const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"

private const val GMS_CORE_PACKAGE_NAME = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"

/** ConnectionResult.SUCCESS of the Google Play services library. */
private const val CONNECTION_RESULT_SUCCESS = 0

/**
 * Makes GmsCore present the original package name and signature of the app to Google,
 * and lets the app see GmsCore.
 */
private val gmsCoreSupportResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            mapOf(
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_NAME" to ORIGINAL_PACKAGE_NAME,
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_SIGNATURE" to ORIGINAL_SIGNATURE,
            ).forEach { (name, value) ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }

            // Unlike Google Play services, GmsCore is not visible to other apps by default.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            queries.appendChild("package") {
                setAttribute("android:name", GMS_CORE_PACKAGE_NAME)
            }

            // Receive push messages from GmsCore.
            manifest.elements().forEach { element ->
                element.attributeNames.forEach { name ->
                    val value = element.attribute(name)
                    if (value != null && value.startsWith("com.google.android.c2dm.")) {
                        element.setAttribute(name, value.toGmsCore())
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Allows signing in with Google by using MicroG-RE instead of Google Play services. " +
        "Use only for a normal install, not with root mount.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    dependsOn(gmsCoreSupportResourcePatch)

    execute {
        // GmsCore is not signed by Google, so report it as available.
        GooglePlayServicesAvailabilityFingerprint.method.returnEarly(CONNECTION_RESULT_SUCCESS)

        useGmsCore()
    }
}

/**
 * Makes the Google Play services library of the app use GmsCore instead of Google Play services.
 */
private fun useGmsCore() {
    val exactStrings = setOf("com.google", "com.google.android.gms") + PERMISSIONS + ACTIONS + AUTHORITIES

    replaceStrings(
        exactStrings.map { string(it) } + string("content://", StringComparisonType.STARTS_WITH)
    ) { _, _, string ->
        when {
            string in exactStrings -> string.toGmsCore()
            AUTHORITIES.any { string.startsWith("content://$it") } -> string.toGmsCore()
            else -> null
        }
    }
}

private fun String.toGmsCore() = replaceFirst("com.google", GMS_CORE_VENDOR_GROUP_ID)
