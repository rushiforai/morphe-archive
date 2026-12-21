package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import org.w3c.dom.Element

internal val gboardClipboardFeatureMarkerPatch = resourcePatch(
    description = "Mark the clipboard feature as present in the target APK, sharing the settings UI filter."
) {
    compatibleWith(gboardCompatibility18_8Release())

    finalize {
        applyClipboardFeatureMarker()
    }
}

context(context: ResourcePatchContext)
private fun applyClipboardFeatureMarker() = with(context) {
    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        val application = manifest.childElements("application").firstOrNull()
            ?: error("Could not find application element in AndroidManifest.xml")

        val metaData = application.childElements("meta-data").firstOrNull {
            it.androidAttribute("name") == CLIPBOARD_FEATURE_MARKER_NAME
        } ?: document.createElement("meta-data").also { createdMetaData ->
            application.appendChild(createdMetaData)
        }

        metaData.setAndroidAttribute("name", CLIPBOARD_FEATURE_MARKER_NAME)
        metaData.setAndroidAttribute("value", "true")
    }
}

private fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}

private const val CLIPBOARD_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.clipboard_enhancements"
