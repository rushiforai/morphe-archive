// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/CustomLauncherIconPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private fun Element.firstChildTag(tag: String): Element? =
    (0 until childNodes.length).map { childNodes.item(it) }
        .filterIsInstance<Element>()
        .firstOrNull { it.tagName == tag }

@Suppress("unused")
val customLauncherIconPatch = patch(
    name = "Custom launcher icon",
    description = "Restyles Messenger's adaptive launcher icon to minimal monochrome white-on-black or black-on-white at patch time (keeps Android 13 themed icon intact). [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val iconStyleOpt = stringOption(
        key = "iconStyle",
        default = "white-on-black",
        values = mapOf(
            "White on black (Dark)" to "white-on-black",
            "Black on white (Light)" to "black-on-white",
        ),
        title = "Launcher icon style",
        description = "Minimal solid adaptive launcher icon style.",
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOM_LAUNCHER_ICON)

        val style = iconStyleOpt.value?.trim()?.lowercase() ?: "white-on-black"
        val (bgHex, glyphHex) = when (style) {
            "white-on-black", "dark" -> "#ff000000" to "#ffffffff"
            "black-on-white", "light" -> "#ffffffff" to "#ff000000"
            else -> throw PatchException("Messenger customLauncherIcon: Invalid iconStyle '$style' (use white-on-black or black-on-white)")
        }

        val iconRef = document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Messenger customLauncherIcon: Missing <application> in manifest")
            app.getAttribute("android:icon").takeIf { it.isNotEmpty() }
                ?: throw PatchException("Messenger customLauncherIcon: Missing android:icon")
        }
        val match = Regex("""@(?:[\w.]+:)?(\w+)/([\w.]+)""").matchEntire(iconRef.trim())
            ?: throw PatchException("Messenger customLauncherIcon: Unsupported icon ref '$iconRef'")
        val resType = match.groupValues[1]
        val resName = match.groupValues[2]

        val decoded = decode("res/$resType*/$resName*.xml")
        val adaptivePath = decoded.filter { path ->
            val folder = path.substringBeforeLast('/', "")
            path.substringAfterLast('/') == "$resName.xml" &&
                (folder == "res/$resType" || folder.startsWith("res/$resType-"))
        }.firstOrNull { path ->
            runCatching { document(path).use { it.documentElement?.tagName == "adaptive-icon" } }.getOrDefault(false)
        } ?: throw PatchException("Messenger customLauncherIcon: Could not find adaptive-icon XML for @$resType/$resName")

        document(adaptivePath).use { iconDoc ->
            val root = iconDoc.documentElement
                ?: throw PatchException("Messenger customLauncherIcon: Empty $adaptivePath")
            val monoRef = root.firstChildTag("monochrome")?.getAttribute("android:drawable").orEmpty()
            if (monoRef.isEmpty()) {
                throw PatchException("Messenger customLauncherIcon: Missing <monochrome> layer in $adaptivePath")
            }
            val bg = root.firstChildTag("background")
                ?: throw PatchException("Messenger customLauncherIcon: Missing <background> layer")
            val fg = root.firstChildTag("foreground")
                ?: throw PatchException("Messenger customLauncherIcon: Missing <foreground> layer")

            if (!root.hasAttribute("xmlns:android")) {
                root.setAttribute("xmlns:android", ANDROID_NS)
            }

            // Replace <background> with inline <color>
            bg.removeAttribute("android:drawable")
            while (bg.hasChildNodes()) bg.removeChild(bg.firstChild)
            val colorEl = iconDoc.createElement("color")
            colorEl.setAttribute("android:color", bgHex)
            bg.appendChild(colorEl)

            // Replace <foreground> with inline tinted <bitmap> reusing the monochrome glyph
            fg.removeAttribute("android:drawable")
            while (fg.hasChildNodes()) fg.removeChild(fg.firstChild)
            val bmpEl = iconDoc.createElement("bitmap")
            bmpEl.setAttribute("android:src", monoRef)
            bmpEl.setAttribute("android:tint", glyphHex)
            fg.appendChild(bmpEl)
        }
    }
}
