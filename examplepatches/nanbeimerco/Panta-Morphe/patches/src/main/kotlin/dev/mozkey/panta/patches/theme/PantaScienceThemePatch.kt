package dev.mozkey.panta.patches.theme

import com.akshaykadam.pixelboard.patches.gboard.shared.childElements
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.ResourcePatchContext
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Gboard's Blue theme spec: the picker arrays that list it are the ones the new themes join. */
private const val BLUE_THEME_SPEC_VALUE = "assets:theme_package_metadata_color_blue.binarypb"

/**
 * A built-in color theme made from one of Gboard's own: [base] gives the layout and whether the
 * keys' text is light or dark (Blue: light text, Light Pink: dark text); [colors] recolors it.
 */
internal class ScienceTheme(
    val name: String,
    val title: String,
    val base: String,
    val specString: String,
    val titleString: String,
    val gestureTrail: Long,
    val colors: Map<String, Long>,
) {
    val spec get() = "assets:theme_package_metadata_color_$name.binarypb"
}

/** The Science family, after Science Tokyo's palette (Science Blue #1C3177, its sub #7F96C2). */
internal val SCIENCE_THEMES: List<ScienceTheme> = listOf(
    ScienceTheme(
        "science", "Science", "blue", "mozkey_theme_spec", "mozkey_theme_title", 0xFF7F96C2L,
        mapOf(
            "default_keyboard_background_secondary_color" to 0xFF13235AL,
            "default_keyboard_background_primary_color" to 0xFF1C3177L,
            "default_generic_accent_color" to 0xFF7F96C2L,
            "default_generic_accent_color_pressed" to 0xFF5D75A8L,
            "default_bordered_key_color" to 0xFF2E4488L,
            "default_bordered_key_color_pressed" to 0xFFC9D2E6L,
            "default_bordered_key_dark_color" to 0xFF253A80L,
            "default_bordered_key_dark_color_pressed" to 0xFFBCC6DFL,
            "color_generic_extension_background_activated" to 0xFF0F1D4AL,
            "color_bottom_indicator_active" to 0xFFF7BB25L,
            "inline_space_animation_color" to 0xFFFFFFFFL,
        ),
    ),
    ScienceTheme(
        "science_light", "Science Light", "light_pink",
        "mozkey_theme_spec_light", "mozkey_theme_title_light", 0xFF1C3177L,
        mapOf(
            "default_keyboard_background_secondary_color" to 0xFFDCE2EEL,
            "default_keyboard_background_primary_color" to 0xFFF2F4F9L,
            "default_generic_accent_color" to 0xFF1C3177L,
            "default_generic_accent_color_pressed" to 0xFF13235AL,
            "default_bordered_key_color" to 0xFFFFFFFFL,
            "default_bordered_key_color_pressed" to 0xFFE9EDF6L,
            "default_bordered_key_dark_color" to 0xFFDCE2EEL,
            "default_bordered_key_dark_color_pressed" to 0xFFEEF1F7L,
            "color_generic_extension_background_activated" to 0xFF5D75A8L,
        ),
    ),
    ScienceTheme(
        "science_paper", "Science Paper", "light_pink",
        "mozkey_theme_spec_paper", "mozkey_theme_title_paper", 0xFF1C3177L,
        mapOf(
            "default_keyboard_background_secondary_color" to 0xFFE9EDF6L,
            "default_keyboard_background_primary_color" to 0xFFFFFFFFL,
            "default_generic_accent_color" to 0xFF1C3177L,
            "default_generic_accent_color_pressed" to 0xFF13235AL,
            "default_bordered_key_color" to 0xFFE9EDF6L,
            "default_bordered_key_color_pressed" to 0xFFFFFFFFL,
            "default_bordered_key_dark_color" to 0xFFC9D2E6L,
            "default_bordered_key_dark_color_pressed" to 0xFFE9EDF6L,
            "color_generic_extension_background_activated" to 0xFF5D75A8L,
        ),
    ),
    ScienceTheme(
        "science_midnight", "Science Midnight", "blue",
        "mozkey_theme_spec_midnight", "mozkey_theme_title_midnight", 0xFF7F96C2L,
        mapOf(
            "default_keyboard_background_secondary_color" to 0xFF08102AL,
            "default_keyboard_background_primary_color" to 0xFF0D1838L,
            "default_generic_accent_color" to 0xFF7F96C2L,
            "default_generic_accent_color_pressed" to 0xFF5D75A8L,
            "default_bordered_key_color" to 0xFF1B2A57L,
            "default_bordered_key_color_pressed" to 0xFF3A4C80L,
            "default_bordered_key_dark_color" to 0xFF142146L,
            "default_bordered_key_dark_color_pressed" to 0xFF33446FL,
            "color_generic_extension_background_activated" to 0xFF060C20L,
            "color_bottom_indicator_active" to 0xFFF7BB25L,
            "inline_space_animation_color" to 0xFFFFFFFFL,
        ),
    ),
    ScienceTheme(
        "science_ink", "Science Ink", "blue",
        "mozkey_theme_spec_ink", "mozkey_theme_title_ink", 0xFFF7BB25L,
        mapOf(
            "default_keyboard_background_secondary_color" to 0xFF03060FL,
            "default_keyboard_background_primary_color" to 0xFF070B18L,
            "default_generic_accent_color" to 0xFF1C3177L,
            "default_generic_accent_color_pressed" to 0xFF2E4488L,
            "default_bordered_key_color" to 0xFF151D36L,
            "default_bordered_key_color_pressed" to 0xFF2E3A60L,
            "default_bordered_key_dark_color" to 0xFF0E1528L,
            "default_bordered_key_dark_color_pressed" to 0xFF26314FL,
            "color_generic_extension_background_activated" to 0xFF03060FL,
            "color_bottom_indicator_active" to 0xFFF7BB25L,
            "inline_space_animation_color" to 0xFFF7BB25L,
        ),
    ),
)

internal val pantaScienceThemeResourcePatch = resourcePatch(
    description = "Generate the built-in Science color themes from Gboard's Blue and Light Pink themes.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        SCIENCE_THEMES.forEach { generateThemeAssets(it) }
        registerScienceThemeInResources()
    }
}

context(context: ResourcePatchContext)
private fun generateThemeAssets(theme: ScienceTheme) = with(context) {
    val base = theme.base
    val baseSheetFile = get("assets/theme/style_sheet_color_$base.binarypb", false)
    val baseBorderFile = get("assets/theme/style_sheet_color_${base}_border.binarypb", false)
    val baseMetaFile = get("assets/theme/theme_package_metadata_color_$base.binarypb", false)

    check(baseSheetFile.isFile && baseBorderFile.isFile && baseMetaFile.isFile) {
        "Base Gboard theme assets for '$base' not found under assets/theme/"
    }

    val sheet = buildScienceStyleSheet(baseSheetFile.readBytes(), theme.colors, theme.gestureTrail)
    val meta = renameMetadataTheme(baseMetaFile.readBytes(), base, theme.name)

    get("assets/theme/style_sheet_color_${theme.name}.binarypb", false).writeBytes(sheet)
    get("assets/theme/style_sheet_color_${theme.name}_border.binarypb", false).writeBytes(baseBorderFile.readBytes())
    get("assets/theme/theme_package_metadata_color_${theme.name}.binarypb", false).writeBytes(meta)
}

context(context: ResourcePatchContext)
private fun registerScienceThemeInResources() = with(context) {
    val stringMap = mutableMapOf<String, String>()
    document("res/values/strings.xml").use { stringsDoc ->
        val root = stringsDoc.documentElement
        root.childElements("string").forEach { el ->
            stringMap[el.getAttribute("name")] = el.textContent.trim()
        }
        SCIENCE_THEMES.forEach { theme ->
            ensureString(stringsDoc, root, theme.specString, theme.spec)
            ensureString(stringsDoc, root, theme.titleString, theme.title)
            stringMap[theme.specString] = theme.spec
            stringMap[theme.titleString] = theme.title
        }
    }

    document("res/values/arrays.xml").use { arraysDoc ->
        val registered = registerScienceThemeInArrays(arraysDoc, stringMap)
        check(registered > 0) {
            "Could not locate Gboard color theme arrays referencing $BLUE_THEME_SPEC_VALUE in res/values/arrays.xml"
        }
    }
}

internal fun registerScienceThemeInArrays(
    arraysDoc: Document,
    stringValues: Map<String, String>,
): Int {
    val root = arraysDoc.documentElement
    var updatedCount = 0
    root.childElements().forEach { arrayEl ->
        if (arrayEl.tagName != "string-array" && arrayEl.tagName != "array") return@forEach
        val items = arrayEl.childElements("item").toList()
        if (items.isEmpty()) return@forEach

        val resolved = items.map { item -> resolveStringValue(item.textContent.trim(), stringValues) }
        if (resolved.none { it == BLUE_THEME_SPEC_VALUE }) return@forEach

        // Distinguish theme-spec list array (almost all entries start with "assets:") from
        // spec/title pair array (alternating "assets:..." and display title).
        val specCount = resolved.count { it.startsWith("assets:") }
        val isPairArray = resolved.size >= 4 && specCount * 2 <= resolved.size + 1

        SCIENCE_THEMES.forEach { theme ->
            if (resolved.any { it == theme.spec }) return@forEach
            arrayEl.appendChild(arraysDoc.createElement("item").apply {
                textContent = "@string/${theme.specString}"
            })
            if (isPairArray) {
                arrayEl.appendChild(arraysDoc.createElement("item").apply {
                    textContent = "@string/${theme.titleString}"
                })
            }
        }
        updatedCount++
    }
    return updatedCount
}

private fun ensureString(doc: Document, root: Element, name: String, value: String) {
    val existing = root.childElements("string").firstOrNull { it.getAttribute("name") == name }
    if (existing != null) {
        existing.textContent = value
        return
    }
    val node = doc.createElement("string")
    node.setAttribute("name", name)
    node.textContent = value
    root.appendChild(node)
}

private fun resolveStringValue(raw: String, stringValues: Map<String, String>): String {
    var cur = raw
    val seen = mutableSetOf<String>()
    while (cur.startsWith("@string/")) {
        val key = cur.removePrefix("@string/")
        if (!seen.add(key)) break
        cur = stringValues[key] ?: break
    }
    return cur
}

// ---- Minimal Protobuf Wire Codec (exact port of make_theme.py) ----

private data class PbField(
    val fieldNumber: Int,
    val wireType: Int,
    val varint: Long = 0L,
    val bytes: ByteArray = ByteArray(0),
)

internal fun buildScienceStyleSheet(
    baseSheetBytes: ByteArray,
    colors: Map<String, Long>,
    gestureTrail: Long,
): ByteArray {
    val parsed = parsePb(baseSheetBytes)
    val seen = mutableSetOf<String>()
    val rebuilt = parsed.map { field ->
        when {
            field.fieldNumber == 1 && field.wireType == 2 -> {
                val inner = recolorPb(parsePb(field.bytes), gestureTrail)
                field.copy(bytes = encodePb(inner))
            }
            field.fieldNumber == 2 && field.wireType == 2 -> {
                val entry = parsePb(field.bytes)
                val name = entry.firstOrNull()?.bytes?.let { String(it, StandardCharsets.UTF_8) }
                val targetColor = if (name != null) colors[name] else null
                if (targetColor != null && name != null) {
                    seen.add(name)
                    field.copy(bytes = encodePb(recolorPb(entry, targetColor)))
                } else {
                    field
                }
            }
            else -> field
        }
    }
    val missing = colors.keys - seen
    check(missing.isEmpty()) {
        "Expected theme color entries missing from Gboard style sheet: ${missing.sorted()}"
    }
    return encodePb(rebuilt)
}

internal fun renameMetadataTheme(metaBytes: ByteArray, baseName: String, newName: String): ByteArray {
    val from = "style_sheet_color_$baseName".toByteArray(StandardCharsets.UTF_8)
    val to = "style_sheet_color_$newName".toByteArray(StandardCharsets.UTF_8)
    val prefix = "style_sheet_color_".toByteArray(StandardCharsets.UTF_8)

    fun transform(fields: List<PbField>): List<PbField> = fields.map { f ->
        if (f.wireType != 2) return@map f
        when {
            startsWithBytes(f.bytes, prefix) -> {
                val text = String(f.bytes, StandardCharsets.UTF_8)
                    .replace(String(from, StandardCharsets.UTF_8), String(to, StandardCharsets.UTF_8))
                f.copy(bytes = text.toByteArray(StandardCharsets.UTF_8))
            }
            f.fieldNumber == 3 -> f.copy(bytes = encodePb(transform(parsePb(f.bytes))))
            else -> f
        }
    }

    return encodePb(transform(parsePb(metaBytes)))
}

private fun recolorPb(fields: List<PbField>, argb: Long): List<PbField> = fields.map { f ->
    if (f.wireType == 2 && f.fieldNumber != 1) {
        val inner = parsePb(f.bytes)
        if (inner.isNotEmpty() && inner[0].fieldNumber == 1 && inner[0].wireType == 0) {
            val updated = listOf(PbField(1, 0, varint = argb)) + inner.drop(1)
            return@map f.copy(bytes = encodePb(updated))
        }
    }
    f
}

private fun parsePb(data: ByteArray): List<PbField> {
    val out = mutableListOf<PbField>()
    var i = 0
    while (i < data.size) {
        val (key, next) = readVarint(data, i)
        i = next
        val fieldNumber = (key ushr 3).toInt()
        val wireType = (key and 7L).toInt()
        when (wireType) {
            0 -> {
                val (v, n) = readVarint(data, i)
                i = n
                out.add(PbField(fieldNumber, wireType, varint = v))
            }
            2 -> {
                val (len, n) = readVarint(data, i)
                i = n
                val slice = data.copyOfRange(i, i + len.toInt())
                i += len.toInt()
                out.add(PbField(fieldNumber, wireType, bytes = slice))
            }
            5 -> {
                out.add(PbField(fieldNumber, wireType, bytes = data.copyOfRange(i, i + 4)))
                i += 4
            }
            1 -> {
                out.add(PbField(fieldNumber, wireType, bytes = data.copyOfRange(i, i + 8)))
                i += 8
            }
            else -> error("Unsupported protobuf wire type: $wireType")
        }
    }
    return out
}

private fun encodePb(fields: List<PbField>): ByteArray {
    val out = ByteArrayOutputStream()
    for (f in fields) {
        writeVarint(out, ((f.fieldNumber.toLong() shl 3) or f.wireType.toLong()))
        when (f.wireType) {
            0 -> writeVarint(out, f.varint)
            2 -> {
                writeVarint(out, f.bytes.size.toLong())
                out.write(f.bytes)
            }
            else -> out.write(f.bytes)
        }
    }
    return out.toByteArray()
}

private fun readVarint(data: ByteArray, start: Int): Pair<Long, Int> {
    var result = 0L
    var shift = 0
    var i = start
    while (true) {
        val b = data[i++].toInt() and 0xFF
        result = result or ((b and 0x7F).toLong() shl shift)
        if ((b and 0x80) == 0) return result to i
        shift += 7
    }
}

private fun writeVarint(out: ByteArrayOutputStream, value: Long) {
    var v = value
    while (true) {
        val c = (v and 0x7FL).toInt()
        v = v ushr 7
        if (v == 0L) {
            out.write(c)
            return
        }
        out.write(c or 0x80)
    }
}

private fun startsWithBytes(data: ByteArray, prefix: ByteArray): Boolean {
    if (data.size < prefix.size) return false
    for (idx in prefix.indices) {
        if (data[idx] != prefix[idx]) return false
    }
    return true
}
