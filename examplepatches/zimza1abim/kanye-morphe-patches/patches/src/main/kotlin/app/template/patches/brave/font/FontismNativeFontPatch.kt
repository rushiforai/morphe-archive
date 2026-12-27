package app.template.patches.brave.font

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.brave.BRAVE_PACKAGE_NAME
import app.template.patches.brave.addStrings
import app.template.patches.brave.braveCompatibility
import app.template.patches.brave.setAppearanceSummary
import app.template.patches.shared.chromium.ChromiumFontPort
import app.template.patches.shared.chromium.addFontPicker
import app.template.patches.shared.chromium.chromiumFontEnginePatch
import app.template.patches.shared.chromium.chromiumWebpageFontsPatch
import java.io.File

private val port = ChromiumFontPort(
    key = "brave",
    browser = "Brave",
    packageName = BRAVE_PACKAGE_NAME,
    library = "brave/native/arm64-v8a/libfontism_brave_233.so",
    compatibility = braveCompatibility(),
)

private val nativePayloadPatch = chromiumFontEnginePatch(port)

@Suppress("unused")
val fontismNativeFontPatch = chromiumWebpageFontsPatch(port, nativePayloadPatch)

private const val CUSTOM_FONT_ICON_NAME = "fontism_custom_font"

/**
 * Line-art "Aa" in the same weight as Brave's own Appearance icons. Tinted with the
 * theme's control colour so it stays visible in both light and dark chrome.
 */
private val CUSTOM_FONT_ICON_XML = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="24dp"
        android:height="24dp"
        android:viewportWidth="24"
        android:viewportHeight="24"
        android:tint="?android:attr/colorControlNormal">
        <path
            android:pathData="M2.8,19 L8.3,5 L13.8,19 M5,13.6 L11.6,13.6 M21.2,12.2 L21.2,19 M21.2,15.6 A3.1,3.1 0 1,1 15,15.6 A3.1,3.1 0 1,1 21.2,15.6"
            android:strokeColor="#FF000000"
            android:strokeWidth="1.8"
            android:strokeLineCap="round"
            android:strokeLineJoin="round"
            android:fillColor="#00000000" />
    </vector>
""".trimIndent()

/** Shows the selected font under Settings > Appearance > Font. */
private val fontSummaryPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")
    execute {
        // Cosmetic only: where Appearance does not match, the entry keeps its static
        // "Default" summary instead of failing the font patch.
        runCatching {
            setAppearanceSummary(
                port.preferenceKey,
                "Lapp/fontism/extension/brave/BraveFontSummary;->summary()Ljava/lang/String;",
            )
        }.onFailure { println("Brave font summary skipped: ${it.message}") }
    }
}

@Suppress("unused")
val customFontSettingsPatch = resourcePatch(
    name = "Brave font picker in settings",
    description = "Adds Settings > Appearance > Font. Use a font APK or a TTF, OTF or TTC file.",
    default = false,
) {
    compatibleWith(port.compatibility)
    dependsOn(fontismNativeFontPatch, fontSummaryPatch)

    execute {
        val targetPackage = document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.getAttribute("package")
        }
        if (targetPackage != BRAVE_PACKAGE_NAME) {
            throw PatchException("Unexpected Brave package: $targetPackage")
        }
        addStrings(
            Triple("fontism_font_title", "Font", "글꼴"),
            Triple("fontism_font_default", "Default", "기본"),
        )

        // Brave's Appearance entries each carry a line icon; the setting added below has to
        // ship its own drawable or it stands out as the only row without one.
        val drawableDirectory = File(get("res"), "drawable").apply { mkdirs() }
        File(drawableDirectory, "$CUSTOM_FONT_ICON_NAME.xml").writeText(CUSTOM_FONT_ICON_XML)
        addFontPicker(
            port,
            screen = "Appearance",
            neighbours = listOf("ui_theme", "toolbar_shortcut", "bookmark_bar"),
            attributes = mapOf(
                "title" to "@string/fontism_font_title",
                "icon" to "@drawable/$CUSTOM_FONT_ICON_NAME",
                // fontSummaryPatch replaces it with the selected font when the screen opens.
                "summary" to "@string/fontism_font_default",
                "order" to "16",
            ),
        )
    }
}
