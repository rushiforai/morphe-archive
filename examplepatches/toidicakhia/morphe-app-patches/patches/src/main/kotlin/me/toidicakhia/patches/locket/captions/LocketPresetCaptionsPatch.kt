package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.hexToByteArray

/** The bundled `overlay_items` JSON and its getter in untouched 1.247.3. */
private const val OVERLAY_ITEMS_STRING_ID = 20627
private val OVERLAY_ITEMS_GETTER =
    "2900002e000002360100015c7600510201003701020288947300adcc53000102005c00".hexToByteArray()

/**
 * Extra decorative caption cards. Each one is a fixed-text `static_content`
 * overlay with its own emoji, gradient and text colour, exactly like Locket's
 * stock OOTD/Miss you presets. They need no React UI changes: the caption
 * picker reads them from `overlay_items`.
 */
private val EXTRA_PRESETS = listOf(
    CaptionPreset("fit_check", "👕", "Fit check", "#0F2027", "#2C5364", "#FFFFFFE6"),
    CaptionPreset("coffee_run", "☕", "Coffee run", "#3E2723", "#6D4C41", "#FFF8E1E6"),
    CaptionPreset("on_my_way", "🏃", "On my way", "#16222A", "#3A6073", "#E3F2FDE6"),
    CaptionPreset("weekend", "🌴", "Weekend", "#134E5E", "#71B280", "#FFFFFFE6"),
    CaptionPreset("good_vibes", "✨", "Good vibes", "#42275A", "#734B6D", "#FCE4ECE6"),
    CaptionPreset("photo_dump", "📸", "Photo dump", "#232526", "#414345", "#F5F5F5E6"),
    CaptionPreset("sunset", "🌅", "Sunset", "#FF512F", "#F09819", "#FFFFFFE6"),
    CaptionPreset("late_night", "🌙", "Late night", "#0B0F1A", "#243B55", "#DDE6F0E6")
)

private data class CaptionPreset(
    val id: String,
    val emoji: String,
    val text: String,
    val from: String,
    val to: String,
    val textColor: String
) {
    fun json(): String =
        """{"overlay_id":"caption:$id","source":"remote","caption":{"background":{"colors":["$from","$to"]},"icon":{"data":"$emoji","type":"emoji"},"max_lines":1,"text":"$text","text_color":"$textColor","type":"static_content"}}"""
}

/**
 * Adds the [EXTRA_PRESETS] section to the bundled caption list and makes the
 * overlay getter return that local list, so a Remote Config refresh cannot
 * replace it. The stock General/Decorative sections are preserved.
 */
@Suppress("unused")
val locketPresetCaptionsPatch = resourcePatch(
    name = "Extra caption presets",
    description = "Adds decorative caption cards with emoji, gradient colours and text " +
        "colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val original = bytecode.hermesStringValue(OVERLAY_ITEMS_STRING_ID)
        val minified = minifyJson(original)
        if (!minified.endsWith("]")) {
            throw PatchException("Unexpected overlay_items JSON shape.")
        }
        val section = EXTRA_PRESETS.joinToString(
            prefix = """{"section":"✨ Ideas","items":[""",
            separator = ",",
            postfix = "]}"
        ) { it.json() }
        val updated = minified.dropLast(1) + "," + section + "]"
        if (updated.length > original.length) {
            throw PatchException(
                "The caption preset JSON is ${updated.length} chars; the bundle only has " +
                    "${original.length}."
            )
        }
        bytecode.replaceHermesString(
            oldValue = original,
            newValue = updated,
            label = "the bundled caption presets"
        )

        val getter = HermesBytecodeBuilder().apply {
            loadConstString(0, OVERLAY_ITEMS_STRING_ID)
            ret(0)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = OVERLAY_ITEMS_GETTER,
            replacement = getter,
            label = "overlayItems()"
        )
        bundle.writeBytes(bytecode)
    }
}

/** Removes insignificant whitespace without touching quoted strings. */
private fun minifyJson(value: String): String {
    val output = StringBuilder(value.length)
    var inString = false
    var escaped = false
    for (ch in value) {
        if (inString) {
            output.append(ch)
            when {
                escaped -> escaped = false
                ch == '\\' -> escaped = true
                ch == '"' -> inString = false
            }
        } else {
            when (ch) {
                '"' -> {
                    inString = true
                    output.append(ch)
                }
                ' ', '\n', '\r', '\t' -> Unit
                else -> output.append(ch)
            }
        }
    }
    return output.toString()
}
