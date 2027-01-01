package dev.cliplink.patches

import app.morphe.patcher.patch.bytecodePatch

/**
 * Merges our own extension (new classes only) into the APK.
 *
 * This patch adds classes. It does not edit any existing Gboard method. Another patch can
 * edit the same Gboard methods without a conflict with this patch.
 */
internal val clinkExtensionPatch = bytecodePatch(
    description = "Adds the Clink runtime classes to the APK.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    extendWith(Constants.EXTENSION_FILE)
}
