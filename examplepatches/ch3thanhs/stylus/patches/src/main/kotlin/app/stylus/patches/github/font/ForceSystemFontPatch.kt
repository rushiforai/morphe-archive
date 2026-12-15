package app.stylus.patches.github.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.stylus.patches.github.shared.Constants.COMPATIBILITY_GITHUB

private const val EXTENSION_CLASS =
    "Lapp/stylus/extension/github/patches/ForceSystemFontPatch;"

private const val SYSTEM_SANS_FAMILY = "sans-serif"

private data class SystemFontReplacement(
    val family: String,
    val extraStyle: String? = null,
)

private val fontReferenceRegex = Regex("""@font/([a-z0-9_]+)""")

private val styleBlockRegex = Regex(
    """<style\s+[^>]*>.*?</style>""",
    setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
)

private val fontFamilyItemValueRegex = Regex(
    """(<item\s+name="android:fontFamily"\s*>)([^<]*)(</item>)""",
    RegexOption.IGNORE_CASE,
)

private val fontFamilyAttributeRegex = Regex(
    """android:fontFamily="@font/([a-z0-9_]+)"""",
    RegexOption.IGNORE_CASE,
)

private val xmlTagRegex = Regex("""<[^<>]+>""", RegexOption.DOT_MATCHES_ALL)

private fun systemFontReplacement(
    resourceName: String,
    includeMonospace: Boolean,
    hasExistingTextStyle: Boolean,
): SystemFontReplacement? {
    if (resourceName.startsWith("roboto_mono")) {
        return if (includeMonospace) SystemFontReplacement("monospace") else null
    }
    if (!resourceName.startsWith("inter") && !resourceName.startsWith("monasans")) {
        return null
    }

    val isSemibold = resourceName.contains("semibold")
    val isBold = resourceName.contains("bold") && !isSemibold

    // There is no semibold system family. Map it to bold when the surrounding
    // text style is free to choose; if the style already pins a textStyle
    // (for example normal), keep the medium family instead of overriding it.
    val useBold = isBold || (isSemibold && !hasExistingTextStyle)
    val family = when {
        useBold -> SYSTEM_SANS_FAMILY
        isSemibold || resourceName.contains("medium") -> "sans-serif-medium"
        else -> SYSTEM_SANS_FAMILY
    }
    return SystemFontReplacement(
        family = family,
        extraStyle = if (useBold) "bold" else null,
    )
}

private fun rewriteStyleBlock(style: String, includeMonospace: Boolean): String {
    val hasTextStyle = style.contains("android:textStyle")
    val extraStyles = linkedSetOf<String>()
    var changed = false
    val updated = fontFamilyItemValueRegex.replace(style) { match ->
        val resourceName = fontReferenceRegex.matchEntire(match.groupValues[2].trim())
            ?.groupValues
            ?.get(1)
        val replacement = resourceName?.let {
            systemFontReplacement(it, includeMonospace, hasTextStyle)
        }
        if (replacement == null) {
            match.value
        } else {
            changed = true
            replacement.extraStyle?.let { extraStyles.add(it) }
            match.groupValues[1] + replacement.family + match.groupValues[3]
        }
    }
    if (!changed || extraStyles.isEmpty() || hasTextStyle) {
        return updated
    }
    val textStyle = extraStyles.joinToString("|")
    return updated.replace(
        "</style>",
        "    <item name=\"android:textStyle\">$textStyle</item>\n    </style>",
    )
}

private fun rewriteStylesFile(content: String, includeMonospace: Boolean): String =
    styleBlockRegex.replace(content) { match ->
        rewriteStyleBlock(match.value, includeMonospace)
    }

private fun rewriteLayoutTag(tag: String, includeMonospace: Boolean): String {
    val hasTextStyle = tag.contains("android:textStyle=")
    val extraStyles = linkedSetOf<String>()
    var changed = false
    val updated = fontFamilyAttributeRegex.replace(tag) { match ->
        val replacement = systemFontReplacement(
            match.groupValues[1],
            includeMonospace,
            hasTextStyle,
        )
        if (replacement == null) {
            match.value
        } else {
            changed = true
            replacement.extraStyle?.let { extraStyles.add(it) }
            """android:fontFamily="${replacement.family}""""
        }
    }
    if (!changed || extraStyles.isEmpty() || hasTextStyle) {
        return updated
    }
    val textStyle = extraStyles.joinToString("|")
    val styleAttribute = """ android:textStyle="$textStyle""""
    return if (updated.endsWith("/>")) {
        updated.removeSuffix("/>") + styleAttribute + "/>"
    } else {
        updated.removeSuffix(">") + styleAttribute + ">"
    }
}

private fun rewriteLayoutFile(content: String, includeMonospace: Boolean): String =
    xmlTagRegex.replace(content) { match ->
        rewriteLayoutTag(match.value, includeMonospace)
    }

/**
 * Framework-loaded views and text appearance spans resolve `@font/...`
 * resources without going through `ResourcesCompat.getFont`, so the method
 * hook cannot intercept them. Rewrite the XML references to the system
 * family instead, preserving the approximate font weight and style.
 */
internal fun replaceBundledFontReferences(includeMonospace: Boolean) {
    decode("res/layout*")
    decode("res/values*/styles.xml")

    val resDir = resourceFile("res")
    val resDirs = resDir.listFiles()
        ?.filter { it.isDirectory }
        ?.sortedBy { it.name }
        ?: emptyList()

    var updated = false

    resDirs
        .filter { it.name.startsWith("layout") }
        .forEach { layoutDir ->
            layoutDir.listFiles()
                ?.filter { it.isFile && it.extension == "xml" }
                ?.sortedBy { it.name }
                ?.forEach { file ->
                    val content = file.readText()
                    val updatedContent = rewriteLayoutFile(content, includeMonospace)
                    if (updatedContent != content) {
                        file.writeText(updatedContent)
                        updated = true
                    }
                }
        }

    resDirs
        .filter { it.name == "values" || it.name.startsWith("values-") }
        .forEach { valuesDir ->
            val stylesFile = valuesDir.resolve("styles.xml")
            if (!stylesFile.isFile) {
                return@forEach
            }
            val content = stylesFile.readText()
            val updatedContent = rewriteStylesFile(content, includeMonospace)
            if (updatedContent != content) {
                stylesFile.writeText(updatedContent)
                updated = true
            }
        }

    if (!updated) {
        throw PatchException(
            "Could not find bundled GitHub fonts to replace with the system font.",
        )
    }
}

private val forceSystemFontGithubCssPatch = patch(
    name = "Force system font web content",
    description = "Internal webview CSS override.",
    default = true,
) {

    compatibleWith(COMPATIBILITY_GITHUB)

    execute {
        val fontCssFile = resourceFile("assets").resolve("webview").resolve("font.css")
        fontCssFile.writeText(
            """@font-face {
    font-family: inter;
    src: local("sans-serif");
}

.markdown-body {
    font-family: sans-serif;
}

pre,
code,
tt,
kbd,
samp {
    font-family: var(--code-font);
}
""".trimIndent() + "\n"
        )
    }
}

@Suppress("unused")
val forceSystemFontGithubPatch = patch(
    name = "Force system font",
    description = "Uses the device's system font for UI text.",
    default = true,
) {
    category("Font")
    compatibleWith(COMPATIBILITY_GITHUB)
    dependsOn(forceSystemFontGithubCssPatch)

    extendWith("extensions/extension.mpe")

    execute {
        replaceBundledFontReferences(includeMonospace = false)
        ResourcesCompatGetFontFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1, p3 }, $EXTENSION_CLASS->getSystemTypeface(Landroid/content/Context;II)Landroid/graphics/Typeface;
                move-result-object t0
                if-eqz t0, :original
                return-object t0
                :original
                nop
            """
        )
    }
}
