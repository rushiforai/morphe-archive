/*
 * Adapted from "Clone app" of Morphe Patches (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/all/misc/clone/CloneAppPatch.kt
 * See NOTICE for the GPLv3 section 7 terms that apply to Morphe contributions.
 *
 * Changes: internal patch (applied automatically by the patches of this bundle), fixed package suffix,
 * permissions and providers always updated, rejects conflicting package renaming patches.
 */
package app.gwp.patches.shared

import app.gwp.patches.shared.Constants.CLONE_SUFFIX
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

/**
 * Installs the patched app next to the original by renaming its package to `<original>.morphe`.
 *
 * Runs in `finalize`, after all patches of this bundle rewrote their package references.
 * Do not additionally enable the official "Clone app" patch.
 */
val clonePackagePatch = patch {
    finalize {
        val packageName = packageMetadata.packageName
        val newPackageName = packageName + CLONE_SUFFIX
        val logger = Logger.getLogger("ClonePackagePatch")
        val providerStringResources = mutableSetOf<String>()
        val providers = mutableMapOf<String, String>()
        val permissions = mutableMapOf<String, String>()

        fun renamed(name: String) = when {
            name.startsWith("$packageName.") -> name.replaceFirst(packageName, newPackageName)
            else -> "${newPackageName}_$name"
        }

        fun cloneAuthorities(value: String) = value.split(';').joinToString(";") { authority ->
            when {
                authority.isBlank() -> authority
                authority.startsWith("@string/") -> {
                    providerStringResources.add(authority.removePrefix("@string/"))
                    authority
                }
                else -> providers.getOrPut(authority) { renamed(authority) }
            }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val current = manifest.root.attribute("package")
            if (current != packageName) {
                throw PatchException("Package already renamed to '$current'. Disable other clone-package patches.")
            }
            manifest.root.setAttribute("package", newPackageName)

            // Custom permissions must be unique on the device.
            manifest.elements("permission").forEach { permission ->
                val name = permission.attribute("android:name").orEmpty()
                if (name.isNotBlank() && !name.startsWith('.')) {
                    permission.setAttribute("android:name", permissions.getOrPut(name) { renamed(name) })
                }
            }
            // Both the caller and the component guarding entry must use the same local permission.
            // Leave platform permissions and permissions owned by other apps alone.
            for (tag in listOf("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m")) {
                manifest.elements(tag).forEach { element ->
                    permissions[element.attribute("android:name")]?.let { element.setAttribute("android:name", it) }
                }
            }
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider", "path-permission")) {
                for (element in manifest.elements(tag)) {
                    for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        permissions[element.attribute(attr)]?.let { element.setAttribute(attr, it) }
                    }
                }
            }

            for (provider in manifest.elements("provider")) {
                val authorities = provider.attribute("android:authorities") ?: continue
                provider.setAttribute("android:authorities", cloneAuthorities(authorities))
            }
        }

        if (providerStringResources.isNotEmpty()) {
            resourceXml("res/values/strings.xml").use { strings ->
                providerStringResources.toList().forEach { name ->
                    val string = strings.resourceOrNull(name) ?: return@forEach
                    string.text = cloneAuthorities(string.text)
                }
            }
        }
        // FileProvider.getUriForFile and ContentResolver also accept literal authorities in DEX.
        // The manifest is the source of truth, including authorities outside the app's package.
        val providerUses = replaceProviderReferences(providers)
        val permissionUses = permissions.entries.sumOf { (old, new) -> replaceStringConstants(old, new) }
        logger.info("Updated $providerUses provider and $permissionUses custom permission references")
        logger.info("Renamed package $packageName -> $newPackageName")
    }
}
