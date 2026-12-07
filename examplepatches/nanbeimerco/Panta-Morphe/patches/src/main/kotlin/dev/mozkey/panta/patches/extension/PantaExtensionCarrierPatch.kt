package dev.mozkey.panta.patches.extension

import com.akshaykadam.pixelboard.patches.gboard.shared.mergeBundledExtension
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch

internal const val PANTA_EXTENSION_PATH = "extensions/panta-mozkey.rve"

internal val pantaExtensionCarrierPatch = bytecodePatch(
    description = "Merge Panta Mozkey runtime extension into target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        mergeBundledExtension(this, PANTA_EXTENSION_PATH)
    }
}
