package app.hexain99.patches.newx.example

import app.hexain99.patches.newx.misc.extension.extensionPatch
import app.hexain99.patches.newx.shared.Constants.CATEGORY_NEW_X
import app.hexain99.patches.newx.shared.Constants.COMPATIBILITY_NEW_X
import app.morphe.patcher.patch.patch

/**
 * Starting point for new patches: it only loads the extension, which logs
 * "Extension loaded" (tag `hexain99`) when the app starts.
 * Replace it with your first real patch.
 */
@Suppress("unused")
val examplePatch = patch(
    name = "NewX: Example patch",
    description = "Loads this bundle's extension, which logs a message when the app starts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEW_X)
    category(CATEGORY_NEW_X)

    dependsOn(extensionPatch)
}
