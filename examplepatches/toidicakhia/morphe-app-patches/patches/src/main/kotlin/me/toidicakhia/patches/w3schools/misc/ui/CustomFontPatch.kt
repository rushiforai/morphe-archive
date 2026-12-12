// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/CustomFontPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraChoiceSpec
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Custom font"
private const val CUSTOM_FONT_MARKER = "html.akira-ui-sans{"

internal val VALID_UI_FONTS = linkedSetOf("sans", "mono", "pixel")
internal val VALID_CODE_FONTS = linkedSetOf("jetbrains", "sysmono", "sans")

internal fun isValidUiFont(value: String?): Boolean =
    value?.trim() in VALID_UI_FONTS

internal fun isValidCodeFont(value: String?): Boolean =
    value?.trim() in VALID_CODE_FONTS

internal const val CUSTOM_FONT_CSS =
    "html.akira-ui-sans{--font-pixel:var(--font-geist,-apple-system,BlinkMacSystemFont,\"Segoe UI\",\"Roboto\",sans-serif);--font-font-pixel:var(--font-geist,-apple-system,BlinkMacSystemFont,\"Segoe UI\",\"Roboto\",sans-serif)}" +
        "html.akira-ui-mono{--font-pixel:var(--font-mono);--font-font-pixel:var(--font-mono)}" +
        "html.akira-ui-sans .font-pixel,html.akira-ui-mono .font-pixel,html.akira-ui-sans .advent-title,html.akira-ui-mono .advent-title,html.akira-ui-sans .advent-eyebrow,html.akira-ui-mono .advent-eyebrow,html.akira-ui-sans .advent-btn,html.akira-ui-mono .advent-btn,html.akira-ui-sans .clash-tag,html.akira-ui-mono .clash-tag{letter-spacing:normal}" +
        "html.akira-code-sysmono{--font-mono:ui-monospace,\"Roboto Mono\",monospace;--font-font-mono:ui-monospace,\"Roboto Mono\",monospace}" +
        "html.akira-code-sans{--font-mono:var(--font-geist,-apple-system,BlinkMacSystemFont,\"Segoe UI\",\"Roboto\",sans-serif);--font-font-mono:var(--font-geist,-apple-system,BlinkMacSystemFont,\"Segoe UI\",\"Roboto\",sans-serif)}"

internal fun customFontBootstrapSnippet(
    defaultUi: String = "sans",
    defaultCode: String = "jetbrains",
): String {
    val safeUi = if (defaultUi in VALID_UI_FONTS) defaultUi else "sans"
    val safeCode = if (defaultCode in VALID_CODE_FONTS) defaultCode else "jetbrains"
    return """let a=globalThis.${AkiraRuntime.HELPER_GLOBAL},f=()=>{let c=document.documentElement?.classList;if(!c)return;let e=!!a?.g("${AkiraRuntime.KEY_CUSTOM_FONT}",!0),ru=String(a?.v("${AkiraRuntime.SUBKEY_CUSTOM_FONT_UI}","$safeUi")||"$safeUi"),rc=String(a?.v("${AkiraRuntime.SUBKEY_CUSTOM_FONT_CODE}","$safeCode")||"$safeCode"),u="sans"===ru||"mono"===ru||"pixel"===ru?ru:"$safeUi",d="jetbrains"===rc||"sysmono"===rc||"sans"===rc?rc:"$safeCode";c.toggle("akira-ui-sans",e&&"sans"===u),c.toggle("akira-ui-mono",e&&"mono"===u),c.toggle("akira-code-sysmono",e&&"sysmono"===d),c.toggle("akira-code-sans",e&&"sans"===d)};f(),document.addEventListener("DOMContentLoaded",f,{once:!0}),a?.sub(f)"""
}

internal val CUSTOM_FONT_BOOTSTRAP_SNIPPET: String = customFontBootstrapSnippet()

internal fun customFontToggle(
    defaultUi: String = "sans",
    defaultCode: String = "jetbrains",
): AkiraToggleSpec {
    val safeUi = if (defaultUi in VALID_UI_FONTS) defaultUi else "sans"
    val safeCode = if (defaultCode in VALID_CODE_FONTS) defaultCode else "jetbrains"
    return AkiraToggleSpec(
        key = AkiraRuntime.KEY_CUSTOM_FONT,
        title = "Custom font",
        description = "Replace OverPixel headings/buttons or customize code & body font",
        category = CATEGORY_INTERFACE,
        defaultEnabled = true,
        requiresReload = false,
        subOptions = listOf(
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_CUSTOM_FONT_UI,
                title = "UI & heading font",
                defaultValue = safeUi,
                choices = listOf(
                    AkiraChoiceSpec("Clean Sans", "sans"),
                    AkiraChoiceSpec("JetBrains Mono", "mono"),
                    AkiraChoiceSpec("OverPixel", "pixel"),
                ),
            ),
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_CUSTOM_FONT_CODE,
                title = "Code & body font",
                defaultValue = safeCode,
                choices = listOf(
                    AkiraChoiceSpec("JetBrains Mono", "jetbrains"),
                    AkiraChoiceSpec("System Mono", "sysmono"),
                    AkiraChoiceSpec("Clean Sans", "sans"),
                ),
            ),
        ),
    )
}

internal val CUSTOM_FONT_TOGGLE: AkiraToggleSpec = customFontToggle()

@Suppress("unused")
val customFontPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Overrides W3Schools' --font-pixel and --font-mono CSS variables so headings, buttons, and code blocks can use Clean Sans, JetBrains Mono, System Monospace, or stock OverPixel. Can be switched live in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val uiFont by stringOption(
        key = "uiFont",
        default = "sans",
        values = mapOf(
            "Clean Sans (Default)" to "sans",
            "JetBrains Mono" to "mono",
            "Keep OverPixel" to "pixel",
        ),
        title = "UI & heading font",
        description = "Initial font family for OverPixel headings and buttons (can also be switched live in Settings -> W3Schools patches).",
        validator = { isValidUiFont(it) },
    )

    val codeFont by stringOption(
        key = "codeFont",
        default = "jetbrains",
        values = mapOf(
            "JetBrains Mono (Default)" to "jetbrains",
            "System Monospace" to "sysmono",
            "Clean Sans" to "sans",
        ),
        title = "Code & body font",
        description = "Initial font family for code blocks and monospace body text (can also be switched live in Settings -> W3Schools patches).",
        validator = { isValidCodeFont(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val resolvedUi = uiFont?.trim()?.takeIf { it in VALID_UI_FONTS } ?: "sans"
        val resolvedCode = codeFont?.trim()?.takeIf { it in VALID_CODE_FONTS } ?: "jetbrains"

        CssWorkspace.appendToPrimaryStylesheet(this, CUSTOM_FONT_MARKER, CUSTOM_FONT_CSS)
        JsChunkWorkspace.registerToggle(customFontToggle(resolvedUi, resolvedCode))
        JsChunkWorkspace.registerBootstrapSnippet(
            "customFont",
            customFontBootstrapSnippet(resolvedUi, resolvedCode),
        )
    }
}
