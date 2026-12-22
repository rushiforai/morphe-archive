package me.toidicakhia.patches.tdtu.system

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Document

private const val ENABLE_IMPELLER_META_NAME = "io.flutter.embedding.android.EnableImpeller"

internal fun applyDisableImpellerManifest(doc: Document) {
    doc.addMetaData(ENABLE_IMPELLER_META_NAME, "false")
}

@Suppress("unused")
val tdtuDisableImpellerPatch = patch(
    name = "Disable Impeller renderer",
    description = "Forces Flutter to use the Skia rendering backend instead of Impeller Vulkan/GLES to avoid GPU glitches or jank on affected devices.",
    default = false,
) {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyDisableImpellerManifest)
    }
}
