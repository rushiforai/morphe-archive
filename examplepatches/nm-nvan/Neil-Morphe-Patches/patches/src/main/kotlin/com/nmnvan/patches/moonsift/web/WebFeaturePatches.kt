package com.nmnvan.patches.moonsift.web

import app.morphe.patcher.patch.bytecodePatch
import com.nmnvan.patches.moonsift.shared.Constants.COMPATIBILITY_MOONSIFT
import com.nmnvan.patches.moonsift.shared.setPatchFlag
import com.nmnvan.patches.moonsift.shared.webHookPatch

// These patches change the moonsift.com page inside the app. The work is done by the page script in
// the extension (web/WebScript.java); each patch only switches its part on and adds its toggle to
// the Morphe Patches settings screen.

@Suppress("unused")
val removeProfileInfoPatch = bytecodePatch(
    name = "Remove profile info",
    description = "Hides the avatar, name and username block at the top of My Collections.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MOONSIFT)
    dependsOn(webHookPatch)
    execute { setPatchFlag("hideProfile") }
}

@Suppress("unused")
val removeFeedbackButtonPatch = bytecodePatch(
    name = "Remove Feedback button",
    description = "Hides the Feedback tab on the right edge of the screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MOONSIFT)
    dependsOn(webHookPatch)
    execute { setPatchFlag("hideFeedback") }
}

@Suppress("unused")
val reorderCollectionsPatch = bytecodePatch(
    name = "Re-order collections",
    description = "Adds a Reorder button on My Collections to move collections earlier or later. " +
        "The order is saved on this device only.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MOONSIFT)
    dependsOn(webHookPatch)
    execute { setPatchFlag("reorderCollections") }
}

@Suppress("unused")
val tileItemsPatch = bytecodePatch(
    name = "Tile items",
    description = "Shows two items per row inside a collection instead of one.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MOONSIFT)
    dependsOn(webHookPatch)
    execute { setPatchFlag("tileItems") }
}

@Suppress("unused")
val darkModePatch = bytecodePatch(
    name = "Dark mode",
    description = "Adds a dark theme (dark grey, not pure black) with a Follow system / Light / Dark choice " +
        "in the Morphe Patches settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MOONSIFT)
    dependsOn(webHookPatch)
    execute { setPatchFlag("darkMode") }
}
