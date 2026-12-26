// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.ui

import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV
import app.sledgesune.patches.pixiv.shared.drawerItemClickFingerprint

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch

/**
 * Puts the Pixiv-Patched page in the app's home drawer.
 *
 * The settings screen is a single hand-written Compose screen, so nothing can be appended to its
 * list, while the drawer is a Material NavigationView whose menu can be extended at runtime.
 */
val pixivDrawerEntryPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv-Patched Drawer Entry",
    description = "Adds a Pixiv-Patched item to Pixiv's home drawer. The page it opens holds the " +
        "AI work display settings, the popular-search ranking and the bookmark threshold, shows the " +
        "state of the other patches, and lists the browsing history kept on this device.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    extendWith("extensions/pixiv.mpe")

    execute {
        val navigationView = mutableClassDefBy("Lcom/google/android/material/navigation/NavigationView;")
        val setListener = navigationView.methods.firstOrNull {
            it.name == "setNavigationItemSelectedListener"
        } ?: throw IllegalStateException("NavigationView.setNavigationItemSelectedListener not found")

        setListener.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, Lapp/sledgesune/extension/pixiv/ui/DrawerEntry;->install(Ljava/lang/Object;)V"
        )

        val onItemClick = drawerItemClickFingerprint.method

        onItemClick.addInstructions(
            0,
            "invoke-static/range {p2 .. p2}, Lapp/sledgesune/extension/pixiv/ui/DrawerEntry;->onItemClicked(Landroid/view/MenuItem;)V"
        )
    }
}
