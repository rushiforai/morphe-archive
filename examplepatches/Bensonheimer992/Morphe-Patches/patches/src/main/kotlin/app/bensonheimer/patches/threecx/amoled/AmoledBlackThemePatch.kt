package app.bensonheimer.patches.threecx.amoled

import app.bensonheimer.patches.threecx.shared.Constants.COMPATIBILITY_3CX
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.ResourceXml
import app.morphe.patcher.xml.XmlElement

private const val BLACK = "#ff000000"

// The surface color of the Material dark theme, which the Material dialogs of 3CX already have.
private const val DARK_GREY = "#ff121212"

@Suppress("unused")
val amoledBlackThemePatch = patch(
    name = "AMOLED black theme",
    description = "Makes the backgrounds of the dark theme true black, so AMOLED screens turn those pixels off.",
) {
    compatibleWith(COMPATIBILITY_3CX)

    val blackSurfaces by booleanOption(
        key = "blackSurfaces",
        default = false,
        title = "Black surfaces",
        description = "Also makes dialogs, menus, panels and the chat input bar black. Otherwise they are very " +
            "dark grey (#121212), which sets them apart from the black background.",
    )

    execute {
        resourceXml("res/values/styles.xml").use { styles ->
            blackenDarkTheme(styles, blackSurfaces == true)
            // Toolbar of the dark theme, the light theme has MyActionBarStyleLight.
            styles.resource("MyActionBarStyle").setItem("colorPrimary", BLACK)
        }
        // Android 10 and newer use this copy of the theme.
        resourceXml("res/values-v29/styles.xml").use { blackenDarkTheme(it, blackSurfaces == true) }
    }
}

/**
 * Sets the background colors of BaseThemeDark, the dark theme of 3CX. 3CX picks it with its own setting
 * "Application Theme", not with the night mode of Android, so values-night would not apply.
 */
internal fun blackenDarkTheme(styles: ResourceXml, blackSurfaces: Boolean) {
    val surface = if (blackSurfaces) BLACK else DARK_GREY
    styles.resource("BaseThemeDark").apply {
        // The main activity sets this as background of its window at every navigation (#121212 from Material).
        setItem("android:colorBackground", BLACK, inherited = true)
        setItem("chatBackground", BLACK)
        // Tab bar, navigation drawer, calls during a call and the attachment panels of a chat.
        setItem("tabBackgroundUnselected", BLACK)
        setItem("dialogBackgroundColor", surface)
        setItem("chatInputBackground", surface)
        // Title of a chat and button panels.
        setItem("secondaryPanelBackground", surface)
        // Active call in the list of calls.
        setItem("colorCallBackground", surface)
        if (blackSurfaces) {
            // Material dialogs and menus.
            setItem("colorSurface", BLACK, inherited = true)
            // Material lightens a surface by its elevation, which would turn black ones such as the drawer grey.
            setItem("elevationOverlayEnabled", "false", inherited = true)
        }
    }
}

/**
 * Sets an item of a style. An item that is not [inherited] must exist, so that a changed version of 3CX fails
 * instead of being patched in part.
 */
private fun XmlElement.setItem(name: String, value: String, inherited: Boolean = false) {
    val item = children("item").firstOrNull { it.attribute("name") == name }
        ?: if (inherited) appendChild("item") { setAttribute("name", name) }
        else throw PatchException("The style ${attribute("name")} has no item $name")
    item.text = value
}
