package app.template.patches.helium.font

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.helium.TITANIUM_PACKAGE_NAME
import app.template.patches.helium.titaniumCompatibility
import app.template.patches.shared.chromium.ChromiumFontPort
import app.template.patches.shared.chromium.addFontPicker
import app.template.patches.shared.chromium.chromiumFontEnginePatch
import app.template.patches.shared.chromium.chromiumWebpageFontsPatch

private val port = ChromiumFontPort(
    key = "titanium",
    browser = "Titanium",
    packageName = TITANIUM_PACKAGE_NAME,
    library = "helium/native/arm64-v8a/libfontism_hook_233.so",
    compatibility = titaniumCompatibility(),
)

// Built-in extension that keeps web-font ligature logos/icons
// (e.g. Google Play's "google_logo") out of the custom-font rules.
private val nativePayloadPatch = chromiumFontEnginePatch(
    port,
    assets = listOf("manifest.json", "ligature.js").associate { "fontism_ligature/$it" to "helium/ligature/$it" },
)

@Suppress("unused")
val fontismNativeFontPatch = chromiumWebpageFontsPatch(port, nativePayloadPatch)

@Suppress("unused")
val customFontSettingsPatch = resourcePatch(
    name = "Titanium font picker in settings",
    description = "Adds Settings > Appearance > Custom font. Use a font APK or a TTF, OTF or TTC file.",
    default = false,
) {
    compatibleWith(port.compatibility)
    dependsOn(fontismNativeFontPatch)

    execute {
        addFontPicker(
            port,
            screen = "Appearance",
            neighbours = listOf("ui_theme", "toolbar_shortcut", "bookmark_bar"),
            attributes = mapOf(
                "title" to "Custom font",
                "summary" to "Font for webpages",
                "order" to "3",
            ),
        )
    }
}
