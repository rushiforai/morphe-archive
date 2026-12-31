package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import io.github.kvmy666.gboardplus.patches.shared.Constants

/**
 * Merges the Gboard+ Kotlin extension, which carries the hook bodies the P0 overrides call.
 */
val p0ExtensionPatch: Patch = patch(
    name = null,
    description = "Merges the Gboard+ Kotlin extension (ExtensionHooks) into the patched Gboard APK.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    extendWith("extensions/extension.mpe")
}
