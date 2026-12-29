/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.roveridev.patches.shared.elements
import app.roveridev.patches.shared.putMetaData
import app.roveridev.patches.shared.signature.digest
import app.roveridev.patches.shared.signature.stockCertificate
import org.w3c.dom.Document
import org.w3c.dom.Element

/*
 * GmsCore is a Google Play services replacement that apps installed with a different signature can
 * sign in through. It answers to the Google Play services names under its own prefix, and trusts
 * the package and certificate an app declares in its manifest metadata.
 */

private const val GOOGLE_PREFIX = "com.google."
private const val GMSCORE_PREFIX = "app.morphe."
private const val GMS_PACKAGE = "com.google.android.gms"
private const val GMSCORE_PACKAGE = "app.morphe.android.gms"

private fun toGmsCore(name: String) = GMSCORE_PREFIX + name.removePrefix(GOOGLE_PREFIX)

private val renamedNames: Map<String, String> =
    (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES + GMS_PACKAGE).associateWith(::toGmsCore)

/**
 * The GMS client library's check that Google Play services is installed and genuinely signed by Google:
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable. Apps that shrink their code rename it and
 * reorder its parameters, so it is found by the message it logs when Play services is missing.
 */
internal object PlayServicesAvailabilityFingerprint : Fingerprint(
    returnType = "I",
    strings = listOf(" requires Google Play services, but they are missing."),
)

/**
 * "GmsCore support": signs in through GmsCore instead of Google Play services.
 *
 * Google Play services refuses an app whose certificate differs from the one registered with Google,
 * which a patched app's always does. GmsCore accepts the original certificate declared in the manifest.
 */
internal fun gmsCoreSupportPatch(compatibility: Compatibility, vararg dependencies: Patch) = patch(
    name = "GmsCore support",
    description = "Signs in with Google through GmsCore instead of Google Play services. " +
        "Requires GmsCore (Morphe MicroG 8.0 or later) to be installed.",
) {
    compatibleWith(compatibility)
    dependsOn(*dependencies)

    execute {
        // The GMS library rejects GmsCore's signature, so report Google Play services as available (0, SUCCESS).
        PlayServicesAvailabilityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Point the code's package, action, permission and content provider names at GmsCore.
        val exact = renamedNames.keys.map { string(it) }
        val providerUris = GMS_AUTHORITIES.map { string("content://$it", StringComparisonType.STARTS_WITH) }
        replaceStrings(exact + providerUris) { _, _, value ->
            renamedNames[value] ?: GMS_AUTHORITIES
                .firstOrNull { value.startsWith("content://$it") }
                ?.let { value.replaceFirst(it, toGmsCore(it)) }
        }

        val certificateSha1 = stockCertificate(compatibility).digest("SHA-1")
        document("AndroidManifest.xml").use { manifest ->
            manifest.renameGmsNames()
            manifest.queryPackage(GMSCORE_PACKAGE)
            manifest.putMetaData("$GMSCORE_PACKAGE.SPOOFED_PACKAGE_NAME", packageMetadata.packageName)
            manifest.putMetaData("$GMSCORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", certificateSha1)
        }
    }
}

/** Renames Google Play services permissions and actions wherever the manifest uses them as attribute values. */
private fun Document.renameGmsNames() {
    elements("*").forEach { element ->
        val attributes = element.attributes
        for (index in 0 until attributes.length) {
            val attribute = attributes.item(index)
            renamedNames[attribute.nodeValue]?.let { attribute.nodeValue = it }
        }
    }
}

/** Lets the app see GmsCore under Android 11+ package visibility. */
private fun Document.queryPackage(packageName: String) {
    val manifest = documentElement
    val queries = elements("queries").firstOrNull()
        ?: createElement("queries").also { manifest.appendChild(it) }
    if (queries.childNodes.let { nodes -> (0 until nodes.length).any { (nodes.item(it) as? Element)?.getAttribute("android:name") == packageName } }) {
        return
    }
    queries.appendChild(createElement("package").apply { setAttribute("android:name", packageName) })
}
