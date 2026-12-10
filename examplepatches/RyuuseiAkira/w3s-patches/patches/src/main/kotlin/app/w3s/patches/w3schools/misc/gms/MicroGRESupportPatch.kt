// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/gms/MicroGRESupportPatch.kt
package app.w3s.patches.w3schools.misc.gms

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.w3s.patches.w3schools.misc.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import app.w3s.patches.w3schools.misc.gms.GmsConstants.QUERIES_PACKAGES
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_INTEGRATIONS
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.Constants.W3S_PACKAGE_NAME
import app.w3s.patches.w3schools.shared.Constants.W3S_SIGNATURE_SHA1
import app.w3s.patches.w3schools.shared.stubReturnInt
import app.w3s.patches.w3schools.shared.stubReturnNull
import app.w3s.patches.w3schools.shared.stubVoid

private val PACKAGE_PREFIX_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")

internal fun isValidVendorGroupId(value: String?): Boolean {
    val trimmed = value?.trim() ?: return false
    if (!PACKAGE_PREFIX_REGEX.matches(trimmed)) return false
    return trimmed != "com.google" && !trimmed.startsWith("com.google.")
}

@Suppress("unused")
val microGRESupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTEGRATIONS)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = GMS_CORE_VENDOR_GROUP_ID,
        values = mapOf(
            "MicroG-RE (app.revanced)" to "app.revanced",
            "Vanced microG (com.mgoogle)" to "com.mgoogle",
            "Upstream microG (org.microg)" to "org.microg",
        ),
        title = "GmsCore vendor group ID",
        description = "Package prefix of the installed GmsCore / MicroG provider (e.g. app.revanced -> app.revanced.android.gms).",
        required = true,
        validator = { isValidVendorGroupId(it) },
    )

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(pairipLicenseBypassPatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID
        val gmsCorePackageName = "$vendorGroupId.android.gms"

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode.
        if (!GooglePlayUtilityFingerprint.stubReturnInt(0)) {
            throw PatchException("Could not find GooglePlayUtilityFingerprint.")
        }
        ServiceCheckFingerprint.stubVoid()

        // Force Android 14+ CredentialManager through CredentialProviderPlayServicesImpl -> MicroG.
        TryCreatePostUProviderFingerprint.stubReturnNull()

        val permissionReplacements: Map<String, String> = GmsConstants.PERMISSIONS.associateWith { perm ->
            perm.replaceFirst("com.google", vendorGroupId)
        }
        val exactReplacements: Map<String, String> = buildMap {
            put("com.google", vendorGroupId)
            put("com.google.android.gms", gmsCorePackageName)
            putAll(permissionReplacements)
            (GmsConstants.ACTIONS + GmsConstants.AUTHORITIES).forEach { value ->
                put(value, value.replaceFirst("com.google", vendorGroupId))
            }
        }
        val authorityReplacements: Map<String, String> = GmsConstants.AUTHORITIES.associateWith { authority ->
            authority.replaceFirst("com.google", vendorGroupId)
        }
        val filters = exactReplacements.keys.map { string(it) } +
            string("content://", StringComparisonType.STARTS_WITH)

        replaceStrings(filters) { _, _, value ->
            exactReplacements[value] ?: if (value.startsWith("content://")) {
                val authorityEnd = value.indexOfAny(charArrayOf('/', '?', '#'), startIndex = 10)
                    .let { if (it == -1) value.length else it }
                val authority = value.substring(10, authorityEnd)
                val replacementAuthority = authorityReplacements[authority]
                if (replacementAuthority != null) {
                    "content://$replacementAuthority${value.substring(authorityEnd)}"
                } else {
                    null
                }
            } else {
                null
            }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ attrName ->
                    val value = element.attribute(attrName) ?: return@attributes
                    val updated = permissionReplacements[value]
                        ?: if (value.contains("com.google.android.c2dm")) {
                            value.replace("com.google.android.c2dm", "$vendorGroupId.android.c2dm")
                        } else {
                            null
                        }
                    if (updated != null && updated != value) {
                        element.setAttribute(attrName, updated)
                    }
                }
            }

            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            val existingQueryPackages = queries.children("package")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            (listOf(gmsCorePackageName) + QUERIES_PACKAGES).distinct()
                .filterNot { it in existingQueryPackages }
                .forEach { packageName ->
                    queries.appendChild("package") {
                        setAttribute("android:name", packageName)
                    }
                }

            val application = manifest.elements("application").first()
            val spoofMetadata = listOf(
                "$gmsCorePackageName.SPOOFED_PACKAGE_NAME" to W3S_PACKAGE_NAME,
                "$gmsCorePackageName.SPOOFED_PACKAGE_SIGNATURE" to W3S_SIGNATURE_SHA1,
                "$vendorGroupId.MICROG_PACKAGE_NAME" to gmsCorePackageName,
            )
            val existingMeta = application.children("meta-data")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            spoofMetadata.filterNot { (name, _) -> name in existingMeta }.forEach { (name, value) ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }
        }
    }
}
