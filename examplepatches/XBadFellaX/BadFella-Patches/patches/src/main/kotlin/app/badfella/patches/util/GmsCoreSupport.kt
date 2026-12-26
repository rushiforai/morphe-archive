/*
 * Shared GmsCore manifest and vendor configuration helpers for Morphe MicroG 8.0+
 * (app.morphe.android.gms) and legacy MicroG RE / ReVanced GmsCore (app.revanced.android.gms).
 */

package app.badfella.patches.util

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

internal const val DEFAULT_GMS_CORE_VENDOR = "app.morphe"
internal const val LEGACY_GMS_CORE_VENDOR = "app.revanced"

private val VENDOR_PATTERN = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

internal fun validateGmsCoreVendor(vendor: String?): String {
    val trimmed = vendor?.trim().orEmpty()
    if (!VENDOR_PATTERN.matches(trimmed)) {
        throw PatchException("Invalid GmsCore vendor namespace: '$vendor'")
    }
    return trimmed
}

internal fun gmsCoreResourcePatch(
    spoofedPackageName: String,
    spoofedPackageSignature: String,
    vendorProvider: () -> String?,
): ResourcePatch = resourcePatch {
    execute {
        val vendor = validateGmsCoreVendor(vendorProvider())
        val gmsPackage = "$vendor.android.gms"

        val manifest = get("AndroidManifest.xml")
        manifest.writeText(manifest.readText().replace("com.google.android.c2dm", "$vendor.android.c2dm"))

        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element
            fun Element.add(tag: String, vararg attributes: Pair<String, String>) {
                appendChild(document.createElement(tag).also { child ->
                    attributes.forEach { (name, value) -> child.setAttribute(name, value) }
                })
            }
            application.add(
                "meta-data",
                "android:name" to "$gmsPackage.SPOOFED_PACKAGE_NAME",
                "android:value" to spoofedPackageName,
            )
            application.add(
                "meta-data",
                "android:name" to "$gmsPackage.SPOOFED_PACKAGE_SIGNATURE",
                "android:value" to spoofedPackageSignature,
            )
            application.add(
                "meta-data",
                "android:name" to "$vendor.MICROG_PACKAGE_NAME",
                "android:value" to gmsPackage,
            )
            // Android 11+ hides packages the app doesn't declare.
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { root.insertBefore(it, application) }
            queries.add("package", "android:name" to gmsPackage)
        }
    }
}
