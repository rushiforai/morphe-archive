package semicoloncolonel.mobilestream.patches.reuters.misc

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import semicoloncolonel.mobilestream.patches.reuters.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle

// Reuters 8.1.0. RootBottomTabs builds the bottom bar as a React Navigation
// tab navigator with the screens Today, Markets, MyNews, Media, and Menu. A
// hidden tab keeps its screen, because other screens navigate to it: the
// market rows in Menu open the Markets tab. Only its button is removed: the
// screen's tabBarButton renders nothing (HermesBundle.hideTabButton). Home and
// Menu always stay.

@Suppress("unused")
val customizeBottomBarPatch = rawResourcePatch(
    name = "Customize bottom bar",
    description = "Hides the bottom tabs you choose in the options. Home and Menu always stay.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    // The tab's screen name, as its tabBarLabel closure loads it.
    val tabs = listOf(
        Triple("Markets", "hideMarkets", "Hide Markets"),
        Triple("MyNews", "hideMyNews", "Hide My News"),
        Triple("Media", "hideMedia", "Hide Media"),
    ).map { (tab, key, title) ->
        tab to booleanOption(
            key = key,
            default = false,
            title = title,
            description = "Removes this tab from the bottom bar.",
        )
    }

    execute {
        val chosen = tabs.filter { (_, option) -> option.value == true }.map { it.first }
        if (chosen.isEmpty()) return@execute
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        chosen.forEach { tab ->
            bundle.hideTabButton("RootBottomTabs", listOf("Markets", "MyNews"), tab)
        }
        file.writeBytes(bundle.toByteArray())
    }
}
