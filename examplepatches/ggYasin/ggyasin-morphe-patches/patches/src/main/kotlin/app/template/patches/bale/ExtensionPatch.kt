package app.template.patches.bale

import app.morphe.patcher.patch.bytecodePatch

internal const val BALE_EXTENSION = "Lapp/patchlab/extension/bale"

/** Adds the Java helpers used by the Bale patches. */
internal val baleExtensionPatch = bytecodePatch(
    description = "Adds the helper code used by the Bale patches.",
) {
    extendWith("extensions/bale.mpe")
}
