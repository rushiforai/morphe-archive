package dev.jason.gboardpatches.patches.gboard.features.settingshomepage

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.manifestAndroidAttribute
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Element

private const val SETTINGS_HOMEPAGE_FEATURE_MARKER_NAME = "dev.jason.gboardpatches.feature.settings_homepage"

internal val gboardSettingsHomepageFeatureMarkerPatch = resourcePatch(
    description = "標記 settings homepage feature 已被打入 target APK，共用 settings UI 過濾"
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        document("AndroidManifest.xml").use { document ->
            val app = document.documentElement.childElements("application").firstOrNull()
                ?: error("Could not find application element in AndroidManifest.xml")
            val metaData = app.childElements("meta-data").firstOrNull {
                it.manifestAndroidAttribute("name") == SETTINGS_HOMEPAGE_FEATURE_MARKER_NAME
            } ?: document.createElement("meta-data").also(app::appendChild)
            metaData.setAndroidAttribute("name", SETTINGS_HOMEPAGE_FEATURE_MARKER_NAME)
            metaData.setAndroidAttribute("value", "true")
        }
    }
}

private fun Element.setAndroidAttribute(localName: String, value: String) =
    setAttributeNS(ANDROID_NS, "android:$localName", value)
