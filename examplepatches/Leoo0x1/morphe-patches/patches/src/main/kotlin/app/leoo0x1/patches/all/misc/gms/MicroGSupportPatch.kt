package app.leoo0x1.patches.all.misc.gms

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import java.security.MessageDigest

/** microG RE registers its services under this vendor group instead of "com.google". */
private const val MICROG_VENDOR_GROUP_ID = "app.revanced"
private const val MICROG_PACKAGE_NAME = "$MICROG_VENDOR_GROUP_ID.android.gms"

/**
 * Package names that microG answers to under its own name. They are replaced exactly,
 * because the same prefix is also part of class and interface names, which stay untouched.
 */
private val GMS_PACKAGES = setOf(
    "com.google.android.gms",
    "com.google.android.gsf",
    "com.google.android.c2dm",
)

/** Content provider URIs, microG hosts the same providers under its vendor group. */
private val GMS_URI_PREFIXES = listOf(
    "content://com.google.android.gms",
    "content://com.google.android.gsf",
    "content://com.google.settings",
)

private fun String.toMicroG() = replace("com.google", MICROG_VENDOR_GROUP_ID)

/**
 * SHA-1 of the certificate the APK is signed with, as lower case hex.
 * Returned null if the APK has no signature to read.
 */
private fun originalSignatureSha1(): String? =
    packageMetadata.signingCertificates.values
        .flatten()
        .firstOrNull()
        ?.encoded
        ?.let { MessageDigest.getInstance("SHA-1").digest(it) }
        ?.joinToString("") { "%02x".format(it) }

@Suppress("unused")
val microGSupportPatch = patch(
    name = "MicroG support",
    description = "Redirects Play services to microG RE, so the app uses microG on devices " +
        "without Google Play services. microG RE must be installed.\n" +
        "Apps that refuse to run without the original Play services signature may need " +
        "their own patch as well.",
    // Universal patches are not enabled by default. An app without Play services
    // references fails the patch instead of being patched for nothing.
    default = false,
) {
    // A root mount keeps the original signature and can ship Play services itself.
    // The resolver is authoritative in the manager, `default = false` is not consulted when one
    // is present, so non-mount installers have to answer DISABLED to stay unticked.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    }

    execute {
        // Point every Play services package, permission, action and authority at microG.
        val replaced = replaceStrings(
            GMS_PACKAGES.map { string(it) } +
                GMS_NAMES.map { string(it) } +
                GMS_URI_PREFIXES.map { string(it, StringComparisonType.STARTS_WITH) },
        ) { _, _, value -> value.toMicroG() }

        if (replaced == 0) {
            throw PatchException("This app does not use Google Play services.")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            // The push receiver's permission and action, and the app's own uses-permission.
            // microG only sends to receivers that are protected by its own permission.
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributed@{ name ->
                    val value = element.attribute(name) ?: return@attributed
                    if (!value.contains("com.google.android.c2dm")) return@attributed
                    element.setAttribute(name, value.toMicroG())
                }
            }

            // Android 11+ only lets the app see and bind to microG if it declares it.
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.insertChild(0, "queries")
            if (queries.elements("package").none { it.attribute("android:name") == MICROG_PACKAGE_NAME }) {
                queries.appendChild("package") { setAttribute("android:name", MICROG_PACKAGE_NAME) }
            }

            // Read by microG, so Google sees the original package name and certificate
            // instead of the re-signed app.
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("The APK has no application element.")

            fun hasMetadata(name: String) =
                application.elements("meta-data").any { it.attribute("android:name") == name }

            val spoofedPackageName = "$MICROG_PACKAGE_NAME.SPOOFED_PACKAGE_NAME"
            if (!hasMetadata(spoofedPackageName)) {
                application.appendChild("meta-data") {
                    setAttribute("android:name", spoofedPackageName)
                    setAttribute("android:value", packageMetadata.packageName)
                }
            }

            val signatureSha1 = originalSignatureSha1()
            val spoofedSignature = "$MICROG_PACKAGE_NAME.SPOOFED_PACKAGE_SIGNATURE"
            if (signatureSha1 != null && !hasMetadata(spoofedSignature)) {
                application.appendChild("meta-data") {
                    setAttribute("android:name", spoofedSignature)
                    setAttribute("android:value", signatureSha1)
                }
            }
        }
    }
}
