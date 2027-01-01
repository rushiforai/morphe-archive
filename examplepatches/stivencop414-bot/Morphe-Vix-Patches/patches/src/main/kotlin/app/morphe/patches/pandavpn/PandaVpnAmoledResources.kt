package app.morphe.patches.pandavpn

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val BASE_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"

private fun Document.setColor(name: String, value: String, path: String) {
    val nodes = getElementsByTagName("color")
    val matches = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
        .filter { it.getAttribute("name") == name }
    val color = matches.singleOrNull()
        ?: throw PatchException("$path: expected exactly one color named $name")
    color.textContent = value
}

/**
 * Uses true black for the home window and the main dark surfaces. Secondary cards
 * remain slightly lighter where that preserves hierarchy and text contrast.
 */
@Suppress("unused")
val pandavpnAmoledResourcesPatch = resourcePatch(
    name = "PandaVPN: AMOLED black resources",
    description = "Changes the home and dark-theme backgrounds to pure black.",
    default = true,
) {
    compatibleWith(PANDA_VPN)

    execute {
        decode(BASE_COLORS, NIGHT_COLORS)

        document(BASE_COLORS).use { doc ->
            doc.setColor("home_background_idle", "#ff000000", BASE_COLORS)
            doc.setColor("mode_navigation_bar", "#ff000000", BASE_COLORS)
            // The connected home and toolbar use this gradient. Leaving it
            // green would defeat AMOLED even with the night surfaces black.
            doc.setColor("home_connected_gradient_bottom", "#ff000000", BASE_COLORS)
            doc.setColor("home_connected_gradient_top", "#ff000000", BASE_COLORS)
        }

        document(NIGHT_COLORS).use { doc ->
            val blackColors = listOf(
                "cardBackground",
                "contentBackground",
                "dialogBackground",
                "channel_row_even",
                "channel_row_leaf",
                "channel_row_odd",
                "chat_received_surface",
                "mode_action_bar_surface",
                "mode_card",
                "mode_surface",
                "mode_toolbar_scrolled_surface",
                "orderBackGroundNormal",
                "toolbarSurface",
            )
            blackColors.forEach { name -> doc.setColor(name, "#ff000000", NIGHT_COLORS) }

            // Keep inputs and the darkest alternate rows distinguishable from the
            // pure-black window without reintroducing the stock blue-grey palette.
            doc.setColor("inputSurface", "#ff111111", NIGHT_COLORS)
            doc.setColor("orderBackGroundDark", "#ff111111", NIGHT_COLORS)
        }
    }
}
