package dev.androidtv.patches.whatsapp.focus

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import dev.androidtv.patches.whatsapp.shared.Constants

/**
 * Show a visible D-pad focus highlight on the contact screen action tiles.
 *
 * `WDSActionTile` replaces its background with a transparent rounded drawable in code, so these
 * tiles have no visible focused state on Android TV. Add WhatsApp's existing focus-aware
 * `contact_picker_compact_action_background` as a foreground to the action tiles in the individual
 * contact details card (and its mute stub layout). Other screens and app code are unchanged.
 *
 * The patch is intentionally limited to WhatsApp 2.27.1.71 (version code 270107149).
 */
@Suppress("unused")
val whatsAppActionTileFocusPatch = patch(
    name = "Show button focus on contact actions",
    description = "Adds a visible D-pad focus highlight to the Message/Voice/Video/Info action tiles on the WhatsApp contact screen.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        listOf(
            "res/layout/layout_0x7f0e050d.xml",
            "res/layout/layout_0x7f0e050f.xml",
        ).forEach { path ->
            resourceXml(path).use { layout ->
                val tiles = layout
                    .elements("com.whatsapp.ui.wds.components.actiontile.WDSActionTile")
                    .toList()
                if (tiles.isEmpty()) {
                    throw PatchException("No WDSActionTile elements found in $path")
                }
                tiles.forEach { tile ->
                    tile.setAttribute(
                        "android:foreground",
                        "@drawable/contact_picker_compact_action_background",
                    )
                }
            }
        }
    }
}
