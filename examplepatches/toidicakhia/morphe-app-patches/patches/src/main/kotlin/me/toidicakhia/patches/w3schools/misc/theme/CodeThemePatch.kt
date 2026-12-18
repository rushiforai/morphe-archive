// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/theme/CodeThemePatch.kt
package me.toidicakhia.patches.w3schools.misc.theme

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.shared.option.choiceOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS

private const val PATCH_NAME = "Code syntax theme"
private const val CODE_THEME_MARKER = "html.akira-code-dracula{"

internal data class CodePalette(
    val id: String,
    val label: String,
    val bg: String,
    val gutterBg: String,
    val border: String,
    val accent: String,
    val text: String,
    val comment: String,
    val keyword: String,
    val string: String,
    val number: String,
    val attr: String,
    val builtin: String,
    val tag: String,
    val meta: String,
)

internal val CODE_THEME_PALETTES = listOf(
    CodePalette(
        "dracula",
        "Dracula",
        "#282a36",
        "#21222c",
        "#44475a",
        "#bd93f9",
        "#f8f8f2",
        "#6272a4",
        "#ff79c6",
        "#f1fa8c",
        "#bd93f9",
        "#50fa7b",
        "#8be9fd",
        "#ff79c6",
        "#ffb86c"
    ),
    CodePalette(
        "tokyo-night",
        "Tokyo Night",
        "#1a1b26",
        "#16161e",
        "#292e42",
        "#7aa2f7",
        "#c0caf5",
        "#565f89",
        "#bb9af7",
        "#9ece6a",
        "#ff9e64",
        "#73daca",
        "#2ac3de",
        "#f7768e",
        "#e0af68"
    ),
    CodePalette(
        "one-dark",
        "One Dark",
        "#282c34",
        "#21252b",
        "#3e4451",
        "#61afef",
        "#abb2bf",
        "#5c6370",
        "#c678dd",
        "#98c379",
        "#d19a66",
        "#d19a66",
        "#56b6c2",
        "#e06c75",
        "#e5c07b"
    ),
    CodePalette(
        "monokai",
        "Monokai",
        "#272822",
        "#1e1f1c",
        "#49483e",
        "#a6e22e",
        "#f8f8f2",
        "#75715e",
        "#f92672",
        "#e6db74",
        "#ae81ff",
        "#a6e22e",
        "#66d9ef",
        "#f92672",
        "#fd971f"
    ),
    CodePalette(
        "github-dark",
        "GitHub Dark",
        "#0d1117",
        "#161b22",
        "#30363d",
        "#58a6ff",
        "#e6edf3",
        "#8b949e",
        "#ff7b72",
        "#a5d6ff",
        "#79c0ff",
        "#79c0ff",
        "#ffa657",
        "#7ee787",
        "#d2a8ff"
    ),
)

internal val VALID_CODE_THEME_PALETTES = CODE_THEME_PALETTES.mapTo(LinkedHashSet()) { it.id }
internal val VALID_CODE_FONT_SIZES = linkedSetOf("12", "13", "14", "15", "16")

private val CODE_FONT_SIZE_REMS = mapOf(
    "12" to "0.75rem",
    "13" to "0.8125rem",
    "14" to "0.875rem",
    "15" to "0.9375rem",
    "16" to "1rem",
)

internal fun isValidCodeThemePalette(value: String?): Boolean =
    value?.trim() in VALID_CODE_THEME_PALETTES

internal fun isValidCodeFontSize(value: String?): Boolean =
    value?.trim() in VALID_CODE_FONT_SIZES

internal val CODE_THEME_CSS: String = buildString {
    for (p in CODE_THEME_PALETTES) {
        val sel = "html.akira-code-${p.id}"
        append("$sel{--code-viewer-bg:${p.bg};--code-viewer-gutter-bg:${p.gutterBg};--code-viewer-text:${p.text}}")
        append("$sel .w3s-code-block,$sel .question-code-theme{color-scheme:dark}")
        append("$sel .w3s-code-block,$sel .w3s-code-block .hljs{background:${p.bg}!important;color:${p.text}!important;border-color:${p.border}!important;border-inline-start-color:${p.accent}!important;scrollbar-color:${p.border} ${p.bg}}")
        append("$sel .question-code-theme{background:${p.bg};scrollbar-color:${p.border} ${p.bg}}")
        append("$sel .question-code-theme .hljs{color:${p.text}!important}")
        append("$sel .hljs-comment,$sel .hljs-quote{color:${p.comment}!important;font-style:italic}")
        append("$sel .hljs-keyword,$sel .hljs-selector-tag,$sel .hljs-deletion{color:${p.keyword}!important}")
        append("$sel .hljs-string,$sel .hljs-addition{color:${p.string}!important}")
        append("$sel .hljs-number,$sel .hljs-literal,$sel .hljs-variable,$sel .hljs-template-variable{color:${p.number}!important}")
        append("$sel .hljs-attr,$sel .hljs-attribute{color:${p.attr}!important}")
        append("$sel .hljs-built_in,$sel .hljs-type,$sel .hljs-title{color:${p.builtin}!important}")
        append("$sel .hljs-tag,$sel .hljs-name,$sel .hljs-selector-class,$sel .hljs-selector-id{color:${p.tag}!important}")
        append("$sel .hljs-meta{color:${p.meta}!important}")
    }
    for (sz in VALID_CODE_FONT_SIZES) {
        val rem = CODE_FONT_SIZE_REMS.getValue(sz)
        append("html.akira-codesz-$sz .w3s-code-block code,html.akira-codesz-$sz .question-code-theme code,html.akira-codesz-$sz .question-code-theme pre{font-size:$rem!important}")
    }
}

internal fun codeThemeBootstrapSnippet(
    defaultPalette: String = "dracula",
    defaultSize: String = "13",
): String {
    val safePalette = if (defaultPalette in VALID_CODE_THEME_PALETTES) defaultPalette else "dracula"
    val safeSize = if (defaultSize in VALID_CODE_FONT_SIZES) defaultSize else "13"
    val palListJs = CODE_THEME_PALETTES.joinToString(prefix = "[", postfix = "]") { "\"${it.id}\"" }
    val sizeListJs = VALID_CODE_FONT_SIZES.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }
    return """let a=globalThis.${AkiraRuntime.HELPER_GLOBAL},ps=$palListJs,zs=$sizeListJs,f=()=>{let c=document.documentElement?.classList;if(!c)return;let e=!!a?.g("${AkiraRuntime.KEY_CODE_THEME}",!0),rp=String(a?.v("${AkiraRuntime.SUBKEY_CODE_THEME_PALETTE}","$safePalette")||"$safePalette"),rz=String(a?.v("${AkiraRuntime.SUBKEY_CODE_THEME_SIZE}","$safeSize")||"$safeSize"),p=ps.includes(rp)?rp:"$safePalette",z=zs.includes(rz)?rz:"$safeSize";for(let x of ps)c.toggle("akira-code-"+x,e&&x===p);for(let x of zs)c.toggle("akira-codesz-"+x,e&&x===z)};${AkiraRuntime.domReadyCall()},a?.sub(f)"""
}

internal val CODE_THEME_BOOTSTRAP_SNIPPET: String = codeThemeBootstrapSnippet()

internal fun codeThemeToggle(
    defaultPalette: String = "dracula",
    defaultSize: String = "13",
): AkiraToggleSpec {
    val safePalette = if (defaultPalette in VALID_CODE_THEME_PALETTES) defaultPalette else "dracula"
    val safeSize = if (defaultSize in VALID_CODE_FONT_SIZES) defaultSize else "13"
    return AkiraToggleSpec(
        key = AkiraRuntime.KEY_CODE_THEME,
        title = "Code syntax theme",
        description = "Apply a custom syntax highlighting palette and font size to code blocks",
        category = CATEGORY_INTERFACE,
        defaultEnabled = true,
        requiresReload = false,
        subOptions = listOf(
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_CODE_THEME_PALETTE,
                title = "Syntax palette",
                defaultValue = safePalette,
                choices = CODE_THEME_PALETTES.map { AkiraChoiceSpec(it.label, it.id) },
            ),
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_CODE_THEME_SIZE,
                title = "Code font size",
                defaultValue = safeSize,
                choices = VALID_CODE_FONT_SIZES.map { AkiraChoiceSpec("${it}px", it) },
            ),
        ),
    )
}

internal val CODE_THEME_TOGGLE: AkiraToggleSpec = codeThemeToggle()

@Suppress("unused")
val codeThemePatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Overrides lesson, quiz, exam, and duel code-block highlight.js token colors with 5 developer syntax palettes (Dracula, Tokyo Night, One Dark, Monokai, GitHub Dark) and a live 12px-16px code font-size selector in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val defaultPalette by choiceOption(
        key = "defaultPalette",
        default = "dracula",
        values = CODE_THEME_PALETTES.associate { p ->
            val label = if (p.id == "dracula") "${p.label} (Default)" else p.label
            label to p.id
        },
        title = "Default syntax palette",
        description = "Initial code-block syntax theme when Code syntax theme is enabled (can be switched live in Settings -> W3Schools patches).",
        validator = { isValidCodeThemePalette(it) },
    )

    val defaultFontSize by choiceOption(
        key = "defaultFontSize",
        default = "13",
        values = mapOf(
            "12px (Compact)" to "12",
            "13px (Default)" to "13",
            "14px (Comfortable)" to "14",
            "15px (Large)" to "15",
            "16px (Extra Large)" to "16",
        ),
        title = "Default code font size",
        description = "Initial font size for lesson and quiz code blocks (can be switched live in Settings -> W3Schools patches).",
        validator = { isValidCodeFontSize(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val resolvedPalette = defaultPalette
        val resolvedSize = defaultFontSize

        CssWorkspace.appendToPrimaryStylesheet(this, CODE_THEME_MARKER, CODE_THEME_CSS)
        JsChunkWorkspace.registerToggle(codeThemeToggle(resolvedPalette, resolvedSize))
        JsChunkWorkspace.registerBootstrapSnippet(
            "codeTheme",
            codeThemeBootstrapSnippet(resolvedPalette, resolvedSize),
        )
    }
}
