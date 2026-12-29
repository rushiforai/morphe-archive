package dev.mozkey.panta.patches.extension

import dev.jason.gboardpatches.patches.gboard.shared.mergeBundledExtension
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.bytecodePatch

internal const val PANTA_EXTENSION_PATH = "extensions/panta-mozkey.rve"

internal val pantaExtensionCarrierPatch = bytecodePatch(
    description = "Merge Panta Mozkey runtime extension into target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        mergeBundledExtension(this, PANTA_EXTENSION_PATH)
    }
}
