/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original code hard forked from:
 * https://github.com/ReVanced/revanced-patches/blob/724e6d61b2ecd868c1a9a37d465a688e83a74799/patches/src/main/kotlin/app/revanced/patches/all/misc/packagename/ChangePackageNamePatch.kt
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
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

package app.spotifybyd.patches

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

// Package name (Spotify 9.2.14): Morphe's own "Clone app" (morphe-patches, all/misc/clone/CloneAppPatch.kt) for this
// bundle's Spotify, so it can be renamed without a second patch source. It renames the app the same way, with the
// same default (".morphe" appended: com.spotify.music.morphe) and the same options: the app's own permissions and
// content provider names are renamed with it, so it installs next to another Spotify. Use it or Clone app, not both.

private const val SPOTIFY_PACKAGE = "com.spotify.music"
private const val DEFAULT_PACKAGE = "$SPOTIFY_PACKAGE.morphe"
private val VALID_PACKAGE_NAME = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val logger = Logger.getLogger("app.spotifybyd.patches.PackageNamePatch")

@Suppress("unused")
val spotifyPackageNamePatch = patch(
    name = "Package name",
    description = "Renames Spotify (com.spotify.music.morphe by default, as Morphe's Clone app does), so it installs " +
        "next to another Spotify, such as the one that came with the car. Use this or Morphe's Clone app, not both.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)

    val packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_PACKAGE,
        values = mapOf(
            "$DEFAULT_PACKAGE (default, as Morphe's Clone app)" to DEFAULT_PACKAGE,
            "com.spotify.musia" to "com.spotify.musia",
            "app.morphe.spotify.music" to "app.morphe.spotify.music",
        ),
        title = "Package name",
        description = "The new package name. Each Spotify on the head unit needs its own. Start it with " +
            "com.spotify. or app.morphe.spotify. so Maps' Live card and the BYD Destroyer Assistant find it.",
        required = true,
    ) { it != null && VALID_PACKAGE_NAME.matches(it.trim()) }

    val updatePermissionsOption = booleanOption(
        key = "updatePermissions",
        default = true,
        title = "Update permissions",
        description = "Update custom permissions declared by the app. " +
            "Fixes installation conflicts, but can break features in certain apps.",
    )

    val updateProvidersOption = booleanOption(
        key = "updateProviders",
        default = true,
        title = "Update providers",
        description = "Update provider names declared by the app. " +
            "Fixes installation conflicts, but can break features in certain apps.",
    )

    // Last, after the other patches added to the manifest (their providers are renamed too).
    finalize {
        val newPackageName = packageNameOption.value!!.trim()
        if (newPackageName == SPOTIFY_PACKAGE) return@finalize
        val providerStringResources = mutableSetOf<String>()

        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: SPOTIFY_PACKAGE
            if (packageName != SPOTIFY_PACKAGE) {
                return@use logger.severe("Package name: Spotify is already $packageName (Clone app?); not renamed again")
            }
            manifest.root.setAttribute("package", newPackageName)

            if (updatePermissionsOption.value == true) {
                val usesPermissions = manifest.elements("uses-permission").toList()
                manifest.elements("permission").forEach {
                    val oldName = it.attribute("android:name").orEmpty()
                    val newName = when {
                        oldName.startsWith('.') -> return@forEach
                        oldName.startsWith("$packageName.") -> oldName.replaceFirst(packageName, newPackageName)
                        else -> "${newPackageName}_$oldName"
                    }
                    it.setAttribute("android:name", newName)
                    usesPermissions.firstOrNull { use -> use.attribute("android:name") == oldName }
                        ?.setAttribute("android:name", newName)
                }
            }

            if (updateProvidersOption.value == true) {
                for (provider in manifest.elements("provider")) {
                    val authorities = provider.attribute("android:authorities").orEmpty().split(';')
                    provider.setAttribute("android:authorities", authorities.joinToString(";") {
                        when {
                            it.startsWith("$packageName.") -> it.replaceFirst(packageName, newPackageName)
                            it.startsWith('@') -> {
                                providerStringResources.add(it.removePrefix("@string/"))
                                it
                            }
                            else -> "${newPackageName}_$it"
                        }
                    })
                }
            }
        }

        if (providerStringResources.isNotEmpty()) {
            resourceXml("res/values/strings.xml").use { strings ->
                providerStringResources.forEach { name ->
                    val string = strings.resourceOrNull(name) ?: return@forEach
                    val authority = string.text
                    if (authority.isEmpty()) return@forEach
                    string.text = if (authority.startsWith("$SPOTIFY_PACKAGE.")) {
                        authority.replaceFirst(SPOTIFY_PACKAGE, newPackageName)
                    } else {
                        "${newPackageName}_$authority"
                    }
                }
            }
        }
        logger.info("Package name: $newPackageName")
    }
}
