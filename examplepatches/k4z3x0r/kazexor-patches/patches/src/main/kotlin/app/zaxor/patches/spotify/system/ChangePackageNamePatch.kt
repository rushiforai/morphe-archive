// patches/src/main/kotlin/app/zaxor/patches/spotify/system/ChangePackageNamePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Full side-by-side package rename with permission & @string authority rewrite
// Derived from pablobaro/pablobaro-morphe-patches ChangePackageNamePatch (GPL-3.0).

package app.zaxor.patches.spotify.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import org.w3c.dom.Element

private const val DEFAULT_CLONE_PKG = "com.spotify.music.x0r"
private const val DEFAULT_CLONE_LABEL = "Spotify X0R"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val spotifyClonePkgOption = stringOption(
    key = "packageName",
    default = DEFAULT_CLONE_PKG,
    values = mapOf("Spotify X0R (Default)" to DEFAULT_CLONE_PKG),
    title = "Package name",
    description = "Target Android package ID so patched Spotify installs cleanly alongside stock Spotify.",
    required = true,
) { it != null && PKG_REGEX.matches(it) }

private val spotifyCloneAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_CLONE_LABEL,
    values = mapOf("Spotify X0R (Default)" to DEFAULT_CLONE_LABEL),
    title = "App name",
    description = "Launcher display name for the side-by-side Spotify clone.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val spotifyChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side install)",
    description = "Renames the Spotify package ID, custom permissions, and ContentProvider authorities (including @string/ and non-prefixed authorities) so patched Spotify installs cleanly alongside stock Spotify.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    spotifyClonePkgOption()
    spotifyCloneAppNameOption()

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CHANGE_PACKAGE_NAME)
    }

    // Run in finalize so every other patch observes the stock package name during execute.
    finalize {
        val newPkg = spotifyClonePkgOption.value?.trim().orEmpty()
        val appName = spotifyCloneAppNameOption.value?.trim().orEmpty()
        if (!PKG_REGEX.matches(newPkg)) {
            throw PatchException("Spotify: Invalid package name '$newPkg'.")
        }

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("Spotify: AndroidManifest.xml missing <manifest> root.")
            val oldPkg = root.getAttribute("package")
            if (oldPkg.isBlank() || oldPkg == newPkg) {
                throw PatchException("Spotify: New package name must differ from '$oldPkg'.")
            }

            fun renamed(value: String): String =
                if (value.startsWith("$oldPkg.")) newPkg + value.removePrefix(oldPkg) else value

            fun renamedAuthority(value: String): String =
                if (value.startsWith("$oldPkg.")) renamed(value) else "$newPkg.$value"

            fun expandRelativeClass(value: String): String = when {
                value.isEmpty() -> value
                value.startsWith(".") -> oldPkg + value
                !value.contains('.') -> "$oldPkg.$value"
                else -> value
            }

            // 0. Expand relative component class names against oldPkg before changing manifest package.
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Spotify: AndroidManifest.xml missing <application> element.")
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val clsName = el.getAttribute("android:name")
                    if (clsName.isNotEmpty() && (clsName.startsWith(".") || !clsName.contains('.'))) {
                        el.setAttribute("android:name", expandRelativeClass(clsName))
                    }
                    if (tag == "activity-alias") {
                        val tgt = el.getAttribute("android:targetActivity")
                        if (tgt.isNotEmpty() && (tgt.startsWith(".") || !tgt.contains('.'))) {
                            el.setAttribute("android:targetActivity", expandRelativeClass(tgt))
                        }
                    }
                }
            }

            root.setAttribute("package", newPkg)

            // 1. Collect & rename all app-declared permissions to prevent INSTALL_FAILED_DUPLICATE_PERMISSION.
            val declaredPerms = mutableSetOf<String>()
            val permNodes = manifest.getElementsByTagName("permission")
            for (i in 0 until permNodes.length) {
                val pName = (permNodes.item(i) as? Element)?.getAttribute("android:name").orEmpty()
                if (pName.isNotEmpty() && !pName.startsWith("android.permission.")) {
                    declaredPerms += pName
                }
            }

            // 2. Rename all app ContentProvider authorities (including non-prefixed & @string/ authorities)
            // to prevent INSTALL_FAILED_CONFLICTING_PROVIDER.
            val authorityStrings = mutableSetOf<String>()
            val providers = application.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val provider = providers.item(i) as? Element ?: continue
                val authorities = provider.getAttribute("android:authorities")
                when {
                    authorities.isEmpty() -> Unit
                    authorities.startsWith("@string/") -> authorityStrings += authorities.removePrefix("@string/")
                    else -> provider.setAttribute(
                        "android:authorities",
                        authorities.split(';').joinToString(";") { renamedAuthority(it) },
                    )
                }
            }

            if (authorityStrings.isNotEmpty()) {
                document("res/values/strings.xml").use { strings ->
                    val found = mutableSetOf<String>()
                    val stringNodes = strings.getElementsByTagName("string")
                    for (i in 0 until stringNodes.length) {
                        val el = stringNodes.item(i) as? Element ?: continue
                        val name = el.getAttribute("name")
                        if (name in authorityStrings) {
                            el.textContent = el.textContent.split(';').joinToString(";") { renamedAuthority(it) }
                            found += name
                        }
                    }
                    val missing = authorityStrings - found
                    if (missing.isNotEmpty()) {
                        throw PatchException("Spotify: Provider authority strings not found in strings.xml: $missing")
                    }
                }
            }

            val permAttrs = listOf("android:name", "android:permission", "android:readPermission", "android:writePermission")
            val allEls = manifest.getElementsByTagName("*")
            for (i in 0 until allEls.length) {
                val el = allEls.item(i) as? Element ?: continue
                for (attr in permAttrs) {
                    val v = el.getAttribute(attr)
                    if (v in declaredPerms) el.setAttribute(attr, renamedAuthority(v))
                }
            }

            // 3. Update launcher display label on <application> only if CustomAppNamePatch has not already customized it.
            if (appName.isNotEmpty()) {
                val oldLabel = application.getAttribute("android:label")
                if (oldLabel.isEmpty() || oldLabel.startsWith("@string/") || oldLabel == "Spotify") {
                    application.setAttribute("android:label", appName)
                    if (oldLabel.isNotEmpty()) {
                        for (tag in listOf("activity", "activity-alias")) {
                            val comps = application.getElementsByTagName(tag)
                            for (i in 0 until comps.length) {
                                val comp = comps.item(i) as? Element ?: continue
                                if (comp.getAttribute("android:label") == oldLabel) {
                                    comp.setAttribute("android:label", appName)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
