package dev.filmcraft.patches.spotify

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val STOCK_PACKAGE = "com.spotify.music"
private const val CLONE_PACKAGE = "com.spotify.music.filmcraftdev"
private const val CLONE_LABEL = "SongCraft Spotify Dev"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private val DECLARED_PERMISSIONS = setOf(
    "com.spotify.music.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
    "com.spotify.music.permission.C2D_MESSAGE",
    "com.spotify.music.permission.INTERNAL_BROADCAST",
    "com.spotify.music.permission.SECURED_BROADCAST",
)

private val RESOURCE_AUTHORITY_OVERRIDES = mapOf(
    "prompt_suggestions_authority" to "$CLONE_PACKAGE.partnerai",
    "media_provider_authority" to "$CLONE_PACKAGE.mediaapi",
)

/**
 * Optional side-by-side development clone patch for physical-device testing.
 * Renames the package, app label, provider authorities, declared custom permissions,
 * and Spotify task affinity so it installs alongside official Spotify without replacing it.
 *
 * Disabled by default. Enable explicitly when building the dev clone APK.
 */
@Suppress("unused")
val spotifyDevClonePatch = resourcePatch(
    name = "SongCraft Spotify Dev clone",
    description = "Renames package to com.spotify.music.filmcraftdev and label to SongCraft Spotify Dev, " +
        "isolating manifest authorities and custom permissions for safe side-by-side installation.",
    default = false,
) {
    compatibleWith(SPOTIFY_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
                ?: throw PatchException("AndroidManifest.xml has no root element")
            val currentPackage = manifest.getAttribute("package")
            if (currentPackage != STOCK_PACKAGE) {
                throw PatchException("Expected package '$STOCK_PACKAGE', found '$currentPackage'")
            }

            // 1. Qualify any dot-prefixed component names before changing package.
            val componentTags = listOf("activity", "activity-alias", "service", "receiver", "provider")
            for (tag in componentTags) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttributeNS(ANDROID_NS, "name")
                    if (name.startsWith(".")) {
                        el.setAttributeNS(ANDROID_NS, "android:name", STOCK_PACKAGE + name)
                    }
                    val target = el.getAttributeNS(ANDROID_NS, "targetActivity")
                    if (target.startsWith(".")) {
                        el.setAttributeNS(ANDROID_NS, "android:targetActivity", STOCK_PACKAGE + target)
                    }
                }
            }

            // 2. Rename package & application label.
            manifest.setAttribute("package", CLONE_PACKAGE)
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml missing <application>")
            val appName = app.getAttributeNS(ANDROID_NS, "name")
            if (appName.startsWith(".")) {
                app.setAttributeNS(ANDROID_NS, "android:name", STOCK_PACKAGE + appName)
            }
            app.setAttributeNS(ANDROID_NS, "android:label", CLONE_LABEL)

            // 3. Isolate all com.spotify.music.* and resource-backed provider authorities.
            val providers = doc.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val el = providers.item(i) as? Element ?: continue
                val auth = el.getAttributeNS(ANDROID_NS, "authorities")
                if (auth.contains(STOCK_PACKAGE)) {
                    val rewritten = auth.split(';').joinToString(";") { part ->
                        if (part.startsWith("$STOCK_PACKAGE.") || part == STOCK_PACKAGE) {
                            CLONE_PACKAGE + part.removePrefix(STOCK_PACKAGE)
                        } else {
                            part
                        }
                    }
                    el.setAttributeNS(ANDROID_NS, "android:authorities", rewritten)
                } else if (auth.startsWith("@string/")) {
                    val resName = auth.removePrefix("@string/")
                    val override = RESOURCE_AUTHORITY_OVERRIDES[resName]
                    if (override != null) {
                        el.setAttributeNS(ANDROID_NS, "android:authorities", override)
                    }
                }
            }

            // 4. Rename Spotify's declared custom permissions and matching references.
            fun rewritePerm(value: String): String =
                if (value in DECLARED_PERMISSIONS) CLONE_PACKAGE + value.removePrefix(STOCK_PACKAGE) else value

            val allElements = doc.getElementsByTagName("*")
            for (i in 0 until allElements.length) {
                val el = allElements.item(i) as? Element ?: continue
                for (attr in listOf("permission", "readPermission", "writePermission")) {
                    val v = el.getAttributeNS(ANDROID_NS, attr)
                    if (v in DECLARED_PERMISSIONS) {
                        el.setAttributeNS(ANDROID_NS, "android:$attr", rewritePerm(v))
                    }
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission" || el.tagName == "uses-permission-sdk-23") {
                    val v = el.getAttributeNS(ANDROID_NS, "name")
                    if (v in DECLARED_PERMISSIONS) {
                        el.setAttributeNS(ANDROID_NS, "android:name", rewritePerm(v))
                    }
                }
                val affinity = el.getAttributeNS(ANDROID_NS, "taskAffinity")
                if (affinity.startsWith("$STOCK_PACKAGE.")) {
                    el.setAttributeNS(ANDROID_NS, "android:taskAffinity", CLONE_PACKAGE + affinity.removePrefix(STOCK_PACKAGE))
                }
                // Avoid claiming verified App Links owned by official Spotify.
                if (el.tagName == "intent-filter" && el.getAttributeNS(ANDROID_NS, "autoVerify") == "true") {
                    el.removeAttributeNS(ANDROID_NS, "autoVerify")
                }
            }
        }

        // 5. Rewrite resource-backed provider authority strings so runtime getString() matches the manifest.
        document("res/values/strings.xml").use { stringsDoc ->
            val nodes = stringsDoc.getElementsByTagName("string")
            var updatedCount = 0
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val name = el.getAttribute("name")
                val override = RESOURCE_AUTHORITY_OVERRIDES[name]
                if (override != null) {
                    el.textContent = override
                    updatedCount++
                }
            }
            if (updatedCount != RESOURCE_AUTHORITY_OVERRIDES.size) {
                throw PatchException(
                    "Expected ${RESOURCE_AUTHORITY_OVERRIDES.size} resource-backed authority strings in res/values/strings.xml, updated $updatedCount",
                )
            }
        }
    }
}
