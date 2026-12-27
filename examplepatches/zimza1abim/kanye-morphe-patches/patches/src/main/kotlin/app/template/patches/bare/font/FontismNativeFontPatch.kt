package app.template.patches.bare.font

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.bare.BARE_PACKAGE_NAME
import app.template.patches.bare.bareCompatibility
import app.template.patches.shared.chromium.ChromiumFontPort
import app.template.patches.shared.chromium.addFontPicker
import app.template.patches.shared.chromium.chromiumFontEnginePatch
import app.template.patches.shared.chromium.chromiumWebpageFontsPatch

private val port = ChromiumFontPort(
    key = "bare",
    browser = "Bare",
    packageName = BARE_PACKAGE_NAME,
    library = "bare/native/arm64-v8a/libfontism_bare_233.so",
    compatibility = bareCompatibility(),
)

private val nativePayloadPatch = chromiumFontEnginePatch(port)

@Suppress("unused")
val fontismNativeFontPatch = chromiumWebpageFontsPatch(port, nativePayloadPatch)

@Suppress("unused")
val customFontSettingsPatch = resourcePatch(
    name = "Bare font picker in settings",
    description = "Adds Settings > Appearance > Look & feel > Custom font. Use a font APK or a TTF, OTF or TTC file.",
    default = false,
) {
    compatibleWith(port.compatibility)
    dependsOn(fontismNativeFontPatch)

    execute {
        // Bare phones hide Chromium Appearance (Korean: 디자인) from the
        // settings list; Look & feel is the visible Appearance child.
        addFontPicker(
            port,
            screen = "Look & feel",
            neighbours = listOf("bare_app_icon", "bare_ntp_logo", "bare_glass"),
            attributes = mapOf(
                "title" to "Custom font",
                "summary" to "Font for webpages",
                "order" to "16",
            ),
        )
    }
}
