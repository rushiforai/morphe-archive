package app.mapsvoice.patches.music

import app.mapsvoice.patches.maps.isExtensionCode
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.xml.XmlElement
import java.util.logging.Logger

// "Rename Spotify": renames BYD Multi Patcher's Spotify (com.spotify.musia, 9.1.82) to app.morphe.spotify.music, the
// way Morphe renames YouTube
// Music (com.google.android.apps.youtube.music -> app.morphe.android.apps.youtube.music), so the patched Spotify
// installs next to the original one (such as a Spotify that came with the car) instead of replacing it.
// - Manifest: the package; Spotify's own permissions (com.spotify.musia.permission.*); every provider authority, as
//   two installed apps can't have the same one (with the package: the package swapped; without it: the new package in
//   front); a task affinity with the package. Authorities given as string resources change in res/values/strings.xml.
// - Code: the strings that are one of Spotify's old authorities or permissions, or start with "com.spotify.musia:"
//   (a process name), get the new name. Authorities of other apps' SDKs (Amazon Appstore, Samsung Galaxy Store, the
//   car app library) change only in the manifest: their code keeps asking for the original names.
// - The other strings with "com.spotify.musia" (Spotify's analytics, settings and intent extras) stay as they are.
//   The class names keep their com.spotify packages; only the app's name changes.

private const val SPOTIFY = "com.spotify.musia"
private const val DEFAULT_NAME = "app.morphe.spotify.music"
private val logger = Logger.getLogger("app.mapsvoice.patches.music.SpotifyRenamePatch")

private val packageNameOption = stringOption(
    key = "packageName",
    default = DEFAULT_NAME,
    title = "Package name",
    values = mapOf(
        "$DEFAULT_NAME (renamed, default)" to DEFAULT_NAME,
        "$SPOTIFY (original)" to SPOTIFY,
    ),
    description = "Renamed ($DEFAULT_NAME, the default, the way Morphe renames YouTube Music): installs next to " +
        "the original Spotify. Original ($SPOTIFY): replaces it; uninstall the original Spotify first, as the " +
        "signature differs.",
    required = true,
)

private val appNameOption = stringOption(
    key = "appName",
    default = "Spotify",
    values = mapOf("Spotify (original, default)" to "Spotify", "Spotify Morphe" to "Spotify Morphe"),
    title = "App name",
    description = "The name under the app's icon. The default keeps Spotify's own name; another name tells the " +
        "patched Spotify apart from the original one when both are installed.",
    required = true,
) { !it.isNullOrBlank() }

@Suppress("unused")
val spotifyRenamePatch = patch(
    name = "Rename Spotify",
    description = "Renames Spotify to $DEFAULT_NAME (as Morphe renames YouTube Music), so it installs next to the " +
        "original Spotify instead of replacing it, and optionally the name under its icon. Live card: Now playing " +
        "and the BYD Destroyer Assistant find it either way.",
) {
    // BYD Multi Patcher's Spotify 9.1.82 (8.9.76's manifest can't be rebuilt: see COMPATIBILITY_SPOTIFY_BYD_9).
    compatibleWith(COMPATIBILITY_SPOTIFY_BYD_9)
    packageNameOption()
    appNameOption()

    execute {
        // The name under the icon: where the manifest uses Spotify's own name (@string/app_name).
        val appName = appNameOption.value!!.trim()
        if (appName != "Spotify") {
            resourceXml("AndroidManifest.xml").use { xml ->
                var labelled = 0
                xml.elements().filter { it.attribute("android:label") == "@string/app_name" }.forEach {
                    it.setAttribute("android:label", appName)
                    labelled++
                }
                logger.info("Rename Spotify: app name \"$appName\" on $labelled manifest elements")
            }
        }

        val newName = packageNameOption.value?.trim().orEmpty()
        if (!Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+").matches(newName)) {
            throw PatchException("Rename Spotify: \"$newName\" is not a package name")
        }
        if (newName == SPOTIFY) return@execute

        fun swap(value: String) = value.replace(SPOTIFY, newName)
        fun authority(value: String) = when {
            value.contains(SPOTIFY) -> swap(value)
            value.startsWith("com.spotify.") -> "$newName." + value.removePrefix("com.spotify.")
            else -> "$newName.$value"
        }

        // Old -> new names the code may use too; the third-party SDK authorities are left out on purpose.
        val codeNames = HashMap<String, String>()
        val resourceAuthorities = linkedMapOf<String, String>()   // string resource name -> its new value
        var renamed = 0

        resourceXml("AndroidManifest.xml").use { xml ->
            val root = xml.root
            val packageName = root.attribute("package")
            if (packageName != SPOTIFY) {
                throw PatchException("Rename Spotify: expected $SPOTIFY, found $packageName")
            }
            val all = mutableListOf<XmlElement>()
            fun collect(element: XmlElement) {
                all += element
                element.children.forEach(::collect)
            }
            collect(root)
            // Relative component names (".Name") would follow the new package: write them out in full first.
            all.forEach { element ->
                element.attribute("android:name")?.takeIf { it.startsWith('.') }?.let {
                    element.setAttribute("android:name", SPOTIFY + it)
                }
            }
            root.setAttribute("package", newName)
            listOf("android:sharedUserId", "android:sharedUserMaxSdkVersion", "android:sharedUserLabel").forEach {
                if (root.hasAttribute(it)) root.removeAttribute(it)
            }

            for (element in all) {
                for (attribute in element.attributeNames.toList()) {
                    val value = element.attribute(attribute) ?: continue
                    val new = when {
                        attribute == "android:authorities" -> value.split(';').joinToString(";") { name ->
                            when {
                                name.startsWith("@string/") -> {
                                    resourceAuthorities[name.removePrefix("@string/")] = ""
                                    name
                                }
                                else -> authority(name).also {
                                    if (name.startsWith("com.spotify.")) codeNames[name] = it
                                }
                            }
                        }

                        // Spotify's own permissions (….permission.* and ….DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION),
                        // where they are declared and used: two apps can't declare the same one.
                        value.startsWith("$SPOTIFY.") && value.contains("permission", ignoreCase = true) &&
                            (attribute == "android:name" || attribute.endsWith("ermission")) ->
                            swap(value).also { codeNames[value] = it }

                        (attribute == "android:process" || attribute == "android:taskAffinity") &&
                            value.startsWith(SPOTIFY) -> swap(value)

                        else -> value
                    }
                    if (new != value) {
                        element.setAttribute(attribute, new)
                        renamed++
                    }
                }
            }
        }

        // Authorities written in the manifest as @string/...: their values change in the strings.
        if (resourceAuthorities.isNotEmpty()) {
            resourceXml("res/values/strings.xml").use { xml ->
                xml.root.children("string").forEach { string ->
                    val name = string.attribute("name") ?: return@forEach
                    if (name !in resourceAuthorities) return@forEach
                    val old = (string.text ?: "").trim()
                    val new = authority(old)
                    string.text = new
                    resourceAuthorities[name] = new
                    codeNames[old] = new
                    renamed++
                }
            }
            resourceAuthorities.filterValues { it.isEmpty() }.keys.takeIf { it.isNotEmpty() }?.let {
                throw PatchException("Rename Spotify: provider names not found in the strings: $it")
            }
        }

        var strings = 0
        val filters = codeNames.keys.map { string(it) } +
            string("$SPOTIFY:", StringComparisonType.STARTS_WITH) +
            string("content://com.spotify.", StringComparisonType.STARTS_WITH)
        replaceStrings(filters) { method, _, value ->
            if (isExtensionCode(method.definingClass)) return@replaceStrings value
            val new = codeNames[value] ?: when {
                value.startsWith("$SPOTIFY:") -> swap(value)
                value.startsWith("content://") -> {
                    val rest = value.removePrefix("content://")
                    val auth = rest.substringBefore('/')
                    codeNames[auth]?.let { "content://$it" + rest.removePrefix(auth) } ?: value
                }
                else -> value
            }
            if (new != value) strings++
            new
        }
        logger.info(
            "Rename Spotify: $newName; $renamed manifest and string names, $strings code strings; " +
                "providers ${codeNames.entries.joinToString { "${it.key} -> ${it.value}" }}",
        )
    }
}
