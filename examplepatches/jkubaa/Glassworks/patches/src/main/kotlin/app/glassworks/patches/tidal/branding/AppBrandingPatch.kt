package app.glassworks.patches.tidal.branding

import app.glassworks.patches.shared.returnEarly
import app.glassworks.patches.tidal.settings.settingsPatch
import app.glassworks.patches.tidal.shared.Constants.COMPATIBILITY_TIDAL
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** TIDAL's launcher entry. It stays the entry for the default name and icon. */
internal const val ORIGINAL_LAUNCHER_ALIAS = "com.aspiro.wamp.LoginFragmentActivity"
private const val LAUNCHER_ACTIVITY = "com.aspiro.wamp.launcher.LauncherActivity"

/** Takes over TIDAL's links and other intents from its launcher entry, and is always enabled. */
private const val LINKS_ALIAS = "app.glassworks.launcher.Links"

/**
 * Names and icons to choose from, in the order the settings page shows them. Must match
 * `AppBranding` in the extension. The first of each is TIDAL's own.
 */
internal val APP_NAMES = listOf("Tidal" to null, "Glassworks" to "Glassworks", "TidalGlassworks" to "TIDAL Glassworks")
internal val APP_ICONS = listOf(
    "Original" to "@mipmap/icon",
    "Inverted" to "@mipmap/glassworks_icon_inverted",
    "Aurora" to "@mipmap/glassworks_icon_aurora",
    "Frosted" to "@mipmap/glassworks_icon_frosted",
)

/** The launcher entry for a name and icon. */
internal fun launcherAlias(nameIndex: Int, iconIndex: Int) =
    if (nameIndex == 0 && iconIndex == 0) ORIGINAL_LAUNCHER_ALIAS
    else "app.glassworks.launcher." + APP_NAMES[nameIndex].first + APP_ICONS[iconIndex].first

/** Launcher label of a name, or null for TIDAL's own. */
internal fun launcherLabel(nameIndex: Int) = APP_NAMES[nameIndex].second

// region Icons

/**
 * A radial glow: an oval whose color fades out towards its edge. Launchers show only about the middle
 * 72dp of the 108dp icon, so glows are kept well inside it.
 */
private fun glow(left: Int, top: Int, right: Int, bottom: Int, color: String) = """
        <item android:left="${left}dp" android:top="${top}dp" android:right="${right}dp" android:bottom="${bottom}dp">
            <shape android:shape="oval">
                <gradient android:type="radial" android:gradientRadius="50%"
                    android:startColor="#cc$color" android:endColor="#00$color" />
            </shape>
        </item>"""

/**
 * Frosted: the whole icon is frosted glass. Pink and cyan glows on a light blue-gray background,
 * a white frost over them and a light sheen from the top left, behind the black logo.
 */
private val FROSTED_BACKGROUND = """
    <?xml version="1.0" encoding="utf-8"?>
    <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
        <item>
            <shape android:shape="rectangle">
                <gradient android:angle="315" android:startColor="#ffe6edf7" android:endColor="#ff93a9c6" />
            </shape>
        </item>${glow(6, 6, 40, 40, "ff7ab6")}${glow(40, 40, 4, 4, "38c8ff")}
        <item>
            <shape android:shape="rectangle">
                <solid android:color="#4dffffff" />
            </shape>
        </item>
        <item>
            <shape android:shape="rectangle">
                <gradient android:angle="315" android:startColor="#73ffffff"
                    android:centerColor="#17ffffff" android:endColor="#00ffffff" />
            </shape>
        </item>
    </layer-list>
""".trimIndent()

/** Aurora: teal to violet to pink, with cyan and pink glows, behind TIDAL's white logo. */
private val AURORA_BACKGROUND = """
    <?xml version="1.0" encoding="utf-8"?>
    <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
        <item>
            <shape android:shape="rectangle">
                <gradient android:angle="315" android:startColor="#ff0f766e"
                    android:centerColor="#ff4c1d95" android:endColor="#ffbe185d" />
            </shape>
        </item>${glow(4, 4, 42, 42, "38c8ff")}${glow(42, 42, 4, 4, "ff7ab6")}
    </layer-list>
""".trimIndent()

private val INVERTED_BACKGROUND = """
    <?xml version="1.0" encoding="utf-8"?>
    <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
        <solid android:color="#ffffffff" />
    </shape>
""".trimIndent()

private fun adaptiveIcon(background: String, foreground: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/$background" />
        <foreground android:drawable="@drawable/$foreground" />
        <monochrome android:drawable="@drawable/icon_monochrome" />
    </adaptive-icon>
""".trimIndent()

// endregion

/** Adds the icons and one launcher entry per name and icon, of which only TIDAL's is enabled. */
internal val appBrandingResourcePatch = resourcePatch {
    execute {
        fun write(path: String, content: String) = get(path).apply {
            parentFile.mkdirs()
            writeText(content + "\n")
        }

        write("res/drawable/glassworks_icon_frosted_background.xml", FROSTED_BACKGROUND)
        write("res/drawable/glassworks_icon_aurora_background.xml", AURORA_BACKGROUND)
        write("res/drawable/glassworks_icon_inverted_background.xml", INVERTED_BACKGROUND)
        write(
            "res/mipmap-anydpi-v26/glassworks_icon_frosted.xml",
            adaptiveIcon("glassworks_icon_frosted_background", "glassworks_icon_logo_black"),
        )
        write(
            "res/mipmap-anydpi-v26/glassworks_icon_aurora.xml",
            adaptiveIcon("glassworks_icon_aurora_background", "icon_foreground"),
        )
        write(
            "res/mipmap-anydpi-v26/glassworks_icon_inverted.xml",
            adaptiveIcon("glassworks_icon_inverted_background", "glassworks_icon_logo_black"),
        )

        // TIDAL's white logo in black, for the light icons. A copy: The original is
        // only read, so TIDAL's own icon stays as it is.
        val logo = java.io.StringWriter()
        document("res/drawable/icon_foreground.xml").use { source ->
            javax.xml.transform.TransformerFactory.newInstance().newTransformer().transform(
                javax.xml.transform.dom.DOMSource(source),
                javax.xml.transform.stream.StreamResult(logo),
            )
        }
        val fill = Regex("""android:fillColor="[^"]*"""")
        if (!fill.containsMatchIn(logo.toString())) {
            throw PatchException("TIDAL's icon logo has no fill color")
        }
        write(
            "res/drawable/glassworks_icon_logo_black.xml",
            logo.toString().replace(fill, """android:fillColor="#ff000000""""),
        )

        document("AndroidManifest.xml").use { dom ->
            val aliases = dom.getElementsByTagName("activity-alias")
            val original = (0 until aliases.length)
                .map { aliases.item(it) as Element }
                .firstOrNull { it.getAttributeNS(ANDROID_NS, "name") == ORIGINAL_LAUNCHER_ALIAS }
                ?: throw PatchException("TIDAL's launcher entry $ORIGINAL_LAUNCHER_ALIAS was not found")

            fun Element.isLauncherFilter() = tagName == "intent-filter" &&
                getElementsByTagName("category").let { categories ->
                    (0 until categories.length).any {
                        (categories.item(it) as Element).getAttributeNS(ANDROID_NS, "name") ==
                            "android.intent.category.LAUNCHER"
                    }
                }

            // Move TIDAL's links and other intents to an alias that is never disabled, so
            // switching the launcher entry does not break them.
            val links = dom.createElement("activity-alias")
            links.setAttributeNS(ANDROID_NS, "android:name", LINKS_ALIAS)
            links.setAttributeNS(ANDROID_NS, "android:label", "@string/app_name")
            links.setAttributeNS(ANDROID_NS, "android:exported", "true")
            links.setAttributeNS(ANDROID_NS, "android:targetActivity", LAUNCHER_ACTIVITY)
            val children = original.childNodes
            val moved = (0 until children.length).map { children.item(it) }
                .filter { it !is Element || !it.isLauncherFilter() }
            moved.forEach { links.appendChild(it) }
            original.parentNode.insertBefore(links, original.nextSibling)

            // One launcher entry per other name and icon, disabled until chosen in settings.
            var insertAfter: Element = links
            for (nameIndex in APP_NAMES.indices) {
                for (iconIndex in APP_ICONS.indices) {
                    if (nameIndex == 0 && iconIndex == 0) continue
                    val alias = dom.createElement("activity-alias")
                    alias.setAttributeNS(ANDROID_NS, "android:name", launcherAlias(nameIndex, iconIndex))
                    alias.setAttributeNS(ANDROID_NS, "android:label", launcherLabel(nameIndex) ?: "@string/app_name")
                    alias.setAttributeNS(ANDROID_NS, "android:icon", APP_ICONS[iconIndex].second)
                    alias.setAttributeNS(ANDROID_NS, "android:enabled", "false")
                    alias.setAttributeNS(ANDROID_NS, "android:exported", "true")
                    alias.setAttributeNS(ANDROID_NS, "android:targetActivity", LAUNCHER_ACTIVITY)
                    val filter = dom.createElement("intent-filter")
                    val action = dom.createElement("action")
                    action.setAttributeNS(ANDROID_NS, "android:name", "android.intent.action.MAIN")
                    val category = dom.createElement("category")
                    category.setAttributeNS(ANDROID_NS, "android:name", "android.intent.category.LAUNCHER")
                    filter.appendChild(action)
                    filter.appendChild(category)
                    alias.appendChild(filter)
                    insertAfter.parentNode.insertBefore(alias, insertAfter.nextSibling)
                    insertAfter = alias
                }
            }
        }
    }
}

@Suppress("unused")
val appBrandingPatch = bytecodePatch(
    name = "App name and icon",
    description = "Lets you rename TIDAL to Glassworks or TIDAL Glassworks and pick an inverted, aurora or " +
        "frosted app icon, in Settings > Glassworks > General.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIDAL)

    dependsOn(settingsPatch, appBrandingResourcePatch)

    extendWith("extensions/tidal.mpe")

    execute {
        // Shows the app name and icon options in the General settings page.
        AppBrandingFeatureFingerprint.method.returnEarly(true)
    }
}
