/*
 * KazeXor Patches Ã¢â‚¬â€ Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/setup/SpotifyClonePackagePatch.kt
// Kotlin / Morphe Patcher / Minimal manifest-only clone package (own work, 9.2.8.2987 manifest dump).
// Spotify's component class names are already fully qualified, so only the package id, self-owned
// permissions, provider authorities (literal and @string-referenced) and task affinities move.
// Packaging/coexistence rewrite => default = false per repo rule. Spotify has no signature-bound code here.

package app.zaxor.patches.spotify.setup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.PACKAGE_NAME
import org.w3c.dom.Element

internal const val SPOTIFY_CATEGORY_SETUP = "Setup & Coexistence"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** Moves [value] under [clone] when it is the stock id or lives below it; null when it must stay untouched. */
internal fun moveToClone(value: String, clone: String): String? = when {
    value == PACKAGE_NAME -> clone
    value.startsWith("$PACKAGE_NAME.") -> clone + value.removePrefix(PACKAGE_NAME)
    else -> null
}

/** Authorities must be globally unique: stock-owned ones move, any other app-defined one is namespaced under [clone]. */
internal fun authorityToClone(value: String, clone: String): String = moveToClone(value, clone) ?: "$clone.$value"

internal fun isValidClonePackage(value: String?): Boolean =
    value != null && value != PACKAGE_NAME && value.length <= 255 &&
        Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+").matches(value)

private val clonePackageOption = stringOption(
    key = "packageName",
    default = "com.spotify.music.x0r",
    title = "Clone package name",
    description = "Unique Android package for this clone. Do not select the stock package.",
    required = true,
    validator = { value -> isValidClonePackage(value) },
)

@Suppress("unused")
val spotifyClonePackagePatch = patch(
    name = "Spotify clone package",
    description = "Installs the patched Spotify beside the stock app under a different package name.",
    default = false,
) {
    category(SPOTIFY_CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_SPOTIFY)

    execute {
        val clone = clonePackageOption.value!!
        // @string/name authorities: collect the names so the matching string value can be moved too.
        val stringAuthorities = mutableSetOf<String>()

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            if (manifest.getAttribute("package") != PACKAGE_NAME) {
                throw PatchException("Clone package must be applied to the stock $PACKAGE_NAME")
            }
            manifest.setAttribute("package", clone)

            val all = doc.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val el = all.item(i) as Element
                when (el.tagName) {
                    "permission", "permission-tree", "permission-group", "uses-permission", "uses-permission-sdk-23" ->
                        move(el, "name", clone)
                    "provider" -> {
                        val auth = el.getAttributeNS(ANDROID_NS, "authorities").ifEmpty { el.getAttribute("android:authorities") }
                        if (el.parentNode?.nodeName == "queries") {
                            // Authorities of other apps we only look up; never rename.
                        } else if (auth.startsWith("@")) {
                            stringAuthorities += auth.substringAfter('/')
                        } else if (auth.isNotEmpty()) {
                            if (el.parentNode?.nodeName != "queries") {
                                el.setAttribute("android:authorities", auth.split(';').joinToString(";") { authorityToClone(it, clone) })
                            }
                        }
                    }
                }
                for (attr in listOf("permission", "readPermission", "writePermission", "taskAffinity")) move(el, attr, clone)
            }
        }

        if (stringAuthorities.isNotEmpty()) {
            document("res/values/strings.xml").use { doc ->
                val nodes = doc.getElementsByTagName("string")
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    if (el.getAttribute("name") in stringAuthorities) {
                        el.textContent = authorityToClone(el.textContent.trim(), clone)
                    }
                }
            }
        }
    }
}

private fun move(el: Element, attr: String, clone: String) {
    val key = "android:$attr"
    val current = el.getAttribute(key)
    if (current.isNotEmpty()) moveToClone(current, clone)?.let { el.setAttribute(key, it) }
}
