/*
 * Copyright 2026 MarioZuccon.
 *
 * Change package name, adapted from the Morphe "Clone app" patch:
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/all/misc/clone/CloneAppPatch.kt
 *
 * Original code hard forked from:
 * https://github.com/ReVanced/revanced-patches/blob/724e6d61b2ecd868c1a9a37d465a688e83a74799/patches/src/main/kotlin/app/revanced/patches/all/misc/packagename/ChangePackageNamePatch.kt
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the FantaLab community patches and is licensed under
 * the GNU General Public License version 3 (GPLv3).
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
 */

package io.github.fantalab.patches.rename

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import io.github.fantalab.patches.shared.COMPATIBILITY
import java.util.logging.Logger

/**
 * Android package names need at least two dot-separated segments, each starting with a letter
 * and using only letters, digits and underscores.
 */
private val VALID_PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val WHITESPACE_REGEX = Regex("\\s+")
private val INVALID_PACKAGE_NAME_CHARACTER_REGEX = Regex("[^a-zA-Z0-9_]")

/**
 * Prefix added to a segment that does not start with a letter.
 */
private const val FIXED_SEGMENT_PREFIX = "app"

/**
 * Suffix appended when a name needed other fixes, or has only one segment.
 */
private const val FIXED_PACKAGE_NAME_SUFFIX = "fixedname"

/**
 * Fixes a package name that breaks the Android rules. Whitespace and invalid characters become
 * underscores, segments that do not start with a letter get a prefix, and `.fixedname` is added
 * when anything changed or the name has one segment.
 *
 * @return The input if valid, otherwise the fixed name.
 */
internal fun fixPackageName(packageName: String): String {
    if (packageName.matches(VALID_PACKAGE_NAME_REGEX)) return packageName

    var appendSuffix = false

    val segments = packageName.split('.').mapNotNull { segment ->
        var fixedSegment = segment.trim().replace(WHITESPACE_REGEX, "_")
        if (fixedSegment.isEmpty()) return@mapNotNull null

        if (fixedSegment.contains(INVALID_PACKAGE_NAME_CHARACTER_REGEX)) {
            fixedSegment = fixedSegment.replace(INVALID_PACKAGE_NAME_CHARACTER_REGEX, "_")
            appendSuffix = true
        }

        if (!fixedSegment.first().isAsciiLetter()) {
            fixedSegment = FIXED_SEGMENT_PREFIX + fixedSegment
            appendSuffix = true
        }

        fixedSegment
    }

    if (appendSuffix || segments.size < 2) {
        return (segments + FIXED_PACKAGE_NAME_SUFFIX).joinToString(".")
    }

    return segments.joinToString(".")
}

private fun Char.isAsciiLetter() = this in 'a'..'z' || this in 'A'..'Z'

/**
 * Rewrites the identifiers that make a package unique on the device: the manifest package, the
 * custom permissions, the provider authorities, and string resources that hold authorities.
 * Component class names are left alone; the app and its libraries read the package name at
 * runtime.
 */
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Changes the app package name so the patched app installs next to the original " +
        "one instead of replacing it. Each cloned install must use a unique package name. " +
        "Cloning does not work with every app and can break features that depend on the " +
        "original package name (Google sign-in, Play Billing, deep links).",
    default = false,
) {
    compatibleWith(COMPATIBILITY)

    val packageNameOption = stringOption(
        key = "packageName",
        default = "com.fantalab.app.morphe",
        title = "Package name",
        description = "Package name of the cloned FantaLab app.",
        required = true,
    ) {
        // Invalid package names are fixed during patching. Only reject names with no usable text.
        it!!.split('.').any { segment -> segment.isNotBlank() }
    }

    val updatePermissionsOption = booleanOption(
        key = "updatePermissions",
        default = true,
        title = "Update permissions",
        description = "Update the custom permissions declared by the app. " +
            "Fixes installation conflicts, but can break features in certain apps.",
    )

    val updateProvidersOption = booleanOption(
        key = "updateProviders",
        default = true,
        title = "Update providers",
        description = "Update the content provider authorities declared by the app. " +
            "Required, because two installed apps cannot share an authority.",
    )

    finalize {
        val packageName = packageMetadata.packageName

        val newPackageName = packageNameOption.value!!.let { requested ->
            val fixed = fixPackageName(requested)
            if (fixed != requested) {
                Logger.getLogger(this::class.java.name).warning(
                    "Package name \"$requested\" is not a valid Android package name. " +
                        "Using \"$fixed\" instead.",
                )
                packageNameOption.value = fixed
            }
            fixed
        }

        check(newPackageName != packageName) {
            "The new package name must differ from the original package name $packageName"
        }

        val applyUpdatePermissions = updatePermissionsOption.value!!
        val applyUpdateProviders = updateProvidersOption.value!!

        val providerStringResources = mutableSetOf<String>()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", newPackageName)

            if (applyUpdatePermissions) {
                val usesPermissions = manifest.elements("uses-permission").toList()

                manifest.elements("permission").forEach {
                    val oldName = it.attribute("android:name").orEmpty()
                    val newName = when {
                        oldName.startsWith('.') -> return@forEach
                        oldName.startsWith("$packageName.") -> oldName.replaceFirst(packageName, newPackageName)
                        else -> "${newPackageName}_$oldName"
                    }
                    it.setAttribute("android:name", newName)

                    usesPermissions
                        .firstOrNull { usesPermission -> usesPermission.attribute("android:name") == oldName }
                        ?.setAttribute("android:name", newName)
                }
            }

            if (applyUpdateProviders) {
                for (provider in manifest.elements("provider")) {
                    val authorities = provider.attribute("android:authorities").orEmpty().split(';')
                    val newAuthorities = authorities.map {
                        when {
                            it.startsWith("$packageName.") -> it.replaceFirst(packageName, newPackageName)
                            it.startsWith('@') -> {
                                providerStringResources.add(it.removePrefix("@string/"))
                                it
                            }
                            else -> "${newPackageName}_$it"
                        }
                    }
                    provider.setAttribute("android:authorities", newAuthorities.joinToString(";"))
                }
            }
        }

        if (providerStringResources.isNotEmpty()) {
            resourceXml("res/values/strings.xml").use { strings ->
                providerStringResources.forEach { name ->
                    val string = strings.resourceOrNull(name) ?: return@forEach
                    val authority = string.text
                    if (authority.isEmpty()) return@forEach

                    string.text = if (authority.startsWith("$packageName.")) {
                        authority.replaceFirst(packageName, newPackageName)
                    } else {
                        "${newPackageName}_$authority"
                    }
                }
            }
        }

        Logger.getLogger(this::class.java.name).info(
            "Package name changed from $packageName to $newPackageName",
        )
    }
}
