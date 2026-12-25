package app.morphe.patches.google.icons

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import app.morphe.patches.google.common.editManifest

private val nameStyles = linkedMapOf("Morphe" to "morphe", "Original" to "original")

private fun displayName(base: String, style: String?, custom: String): String? {
    val name = custom.trim()
    require(name.none { it.isISOControl() }) { "App names must fit on one line." }
    if (name.isNotEmpty()) return name
    // A null name leaves the APK's own localized label or inheritance intact.
    return if (style == "original") null else "$base (Morphe)"
}

private fun ResourcePatchContext.applyNames(google: String?, gemini: String?, launcher: Boolean) {
    if (google == null && gemini == null) return
    editManifest { doc ->
        val appName = if (launcher) gemini else google
        appName?.let { doc.elements("application").single().setAndroid("label", it) }
        for (tag in listOf("activity", "activity-alias")) {
            for (element in doc.elements(tag)) {
                val name = element.android("name")
                val replacement = when {
                    launcher -> if (element.hasAndroid("label")) gemini else null
                    tag == "activity-alias" ->
                        if ("Robin" in name || "bard" in name) gemini else google
                    "RobinEntryPointActivity" in name ||
                        name == "com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity" -> gemini
                    else -> null
                }
                if (replacement != null) element.setAndroid("label", replacement)
            }
        }
    }
    VersionHookRegistry.logHook(HookId.APP_LABEL_UPDATE, "Manifest", "SUCCESS", "Applied selected display names")
}

val googleNamesPatch = rawResourcePatch(
    name = "Google and Gemini names",
    description = "Choose names for Google and the Gemini task in Recents.",
    default = true,
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))
    val style = stringOption(
        key = "nameStyle", title = "App names", default = "morphe", values = nameStyles,
        description = "Original keeps the APK's own labels. Custom names take priority.", required = true,
    )
    val google = stringOption(
        key = "googleName", title = "Custom Google name", default = "",
        description = "Leave blank to use the selected app name style.", required = false,
    )
    val assistant = stringOption(
        key = "geminiName", title = "Custom Gemini name in Recents", default = "",
        description = "For a matching pair, also enter this name when patching the Gemini launcher.", required = false,
    )
    finalize {
        applyNames(displayName("Google", style.value, google.value.orEmpty()),
            displayName("Gemini", style.value, assistant.value.orEmpty()), launcher = false)
    }
}

val geminiNamePatch = rawResourcePatch(
    name = "Gemini launcher name",
    description = "Choose the Gemini app name shown on the home screen.",
    default = true,
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.apps.bard"))
    val style = stringOption(
        key = "nameStyle", title = "App name", default = "morphe", values = nameStyles,
        description = "Original keeps the APK's own labels. A custom name takes priority.", required = true,
    )
    val launcher = stringOption(
        key = "geminiName", title = "Custom Gemini name", default = "",
        description = "Also enter this name in Google's Gemini Recents option.", required = false,
    )
    finalize {
        applyNames(null, displayName("Gemini", style.value, launcher.value.orEmpty()), launcher = true)
    }
}
