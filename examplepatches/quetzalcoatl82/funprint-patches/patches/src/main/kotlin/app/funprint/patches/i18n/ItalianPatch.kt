package app.funprint.patches.i18n

import app.funprint.patches.shared.FUNPRINT_COMPATIBILITY
import app.funprint.patches.shared.patchWwwFiles
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private val LOCALE_MODULE = Regex(
    """case\s*"it"\s*:[A-Za-z_$][\w$]*\.it\s*=\s*a\(\s*"([A-Za-z0-9_]+)"\s*\)"""
)

private fun loadTranslations(): Map<String, String> {
    val stream = ItalianPatch::class.java.getResourceAsStream("/funprint/it.tsv")
        ?: throw PatchException("Manca la tabella delle traduzioni italiane.")
    return stream.bufferedReader(Charsets.UTF_8).useLines { lines ->
        lines.filter { it.isNotEmpty() }.associate { line ->
            val tab = line.indexOf('\t')
            if (tab < 0) throw PatchException("Riga di traduzione senza tabulazione.")
            line.substring(0, tab) to unescape(line.substring(tab + 1))
        }
    }
}

private object ItalianPatch

private fun unescape(value: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < value.length) {
        val char = value[i]
        if (char == '\\' && i + 1 < value.length) {
            when (value[i + 1]) {
                '\\' -> out.append('\\')
                't' -> out.append('\t')
                'n' -> out.append('\n')
                'r' -> out.append('\r')
                else -> out.append(value[i + 1])
            }
            i += 2
        } else {
            out.append(char)
            i++
        }
    }
    return out.toString()
}

private fun jsEscape(value: String): String {
    val out = StringBuilder()
    for (char in value) {
        when {
            char == '\\' -> out.append("\\\\")
            char == '"' -> out.append("\\\"")
            char == '\n' -> out.append("\\n")
            char == '\r' -> out.append("\\r")
            char == '\t' -> out.append("\\t")
            char.code < 0x20 || char.code > 0x7e -> out.append("\\u%04x".format(char.code))
            else -> out.append(char)
        }
    }
    return out.toString()
}

private fun jsUnescape(value: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < value.length) {
        if (value[i] != '\\' || i + 1 >= value.length) {
            out.append(value[i])
            i++
            continue
        }
        when (value[i + 1]) {
            'u' -> if (i + 5 < value.length) {
                out.append(value.substring(i + 2, i + 6).toInt(16).toChar())
                i += 6
            } else {
                out.append(value[i])
                i++
            }
            'x' -> if (i + 3 < value.length) {
                out.append(value.substring(i + 2, i + 4).toInt(16).toChar())
                i += 4
            } else {
                out.append(value[i])
                i++
            }
            'n' -> { out.append('\n'); i += 2 }
            'r' -> { out.append('\r'); i += 2 }
            't' -> { out.append('\t'); i += 2 }
            else -> { out.append(value[i + 1]); i += 2 }
        }
    }
    return out.toString()
}

private fun objectEnd(text: String, open: Int): Int {
    var depth = 0
    var i = open
    var quote: Char? = null
    var escaped = false
    while (i < text.length) {
        val char = text[i]
        if (quote != null) {
            if (escaped) escaped = false
            else if (char == '\\') escaped = true
            else if (char == quote) quote = null
        } else when (char) {
            '"', '\'' -> quote = char
            '{' -> depth++
            '}' -> {
                depth--
                if (depth == 0) return i + 1
            }
        }
        i++
    }
    throw PatchException("Oggetto della lingua italiana non chiuso.")
}

private class Translation(val text: String, val found: Boolean, val replaced: Int)

private fun translateModule(text: String, translations: Map<String, String>): Translation {
    val locale = LOCALE_MODULE.find(text) ?: return Translation(text, false, 0)
    val moduleId = locale.groupValues[1]
    val marker = "\"$moduleId\":function"
    val module = text.indexOf(marker)
    if (module < 0) return Translation(text, false, 0)
    val exports = text.indexOf("e.exports=", module)
    if (exports < 0 || exports - module > 800) return Translation(text, false, 0)
    val open = exports + "e.exports=".length
    if (text.getOrNull(open) != '{') return Translation(text, false, 0)
    return translateObject(text, open, translations)
}

/**
 * 8.12 keeps each language in `static/languages/<code>.json` instead of a webpack module.
 * The file is `{ "message": { "ytb": "...", ... } }`.
 */
private fun translateLanguageFile(text: String, translations: Map<String, String>): Translation {
    val marker = "\"message\""
    val at = text.indexOf(marker)
    if (at < 0) return Translation(text, false, 0)
    val open = text.indexOf('{', at + marker.length)
    if (open < 0 || open - at > 40) return Translation(text, false, 0)
    return translateObject(text, open, translations)
}

private fun translateObject(text: String, open: Int, translations: Map<String, String>): Translation {
    val end = objectEnd(text, open)
    val blob = StringBuilder(text.substring(open, end))
    var replaced = 0
    for ((key, value) in translations.entries.sortedByDescending { it.key.length }) {
        val keyPattern = Regex(
            """(?<=[{,])\s*(?:"${Regex.escape(key)}"|'${Regex.escape(key)}'|${Regex.escape(key)})(?=\s*:)"""
        )
        val found = keyPattern.find(blob) ?: continue
        var colon = found.range.last + 1
        while (colon < blob.length && blob[colon].isWhitespace()) colon++
        if (colon >= blob.length || blob[colon] != ':') continue
        var quoteAt = colon + 1
        while (quoteAt < blob.length && blob[quoteAt].isWhitespace()) quoteAt++
        if (quoteAt >= blob.length) continue
        val quote = blob[quoteAt]
        if (quote != '"' && quote != '\'') continue
        var cursor = quoteAt + 1
        val raw = StringBuilder()
        var escaped = false
        while (cursor < blob.length) {
            val char = blob[cursor]
            if (escaped) {
                raw.append('\\').append(char)
                escaped = false
                cursor++
                continue
            }
            if (char == '\\') {
                escaped = true
                cursor++
                continue
            }
            if (char == quote) break
            raw.append(char)
            cursor++
        }
        if (cursor >= blob.length) continue
        if (jsUnescape(raw.toString()) == value) continue
        blob.replace(quoteAt, cursor + 1, "\"${jsEscape(value)}\"")
        replaced++
    }
    return Translation(text.substring(0, open) + blob + text.substring(end), true, replaced)
}

@Suppress("unused")
val italianPatch = patch(
    name = "Italiano",
    description = "Sostituisce le stringhe della lingua italiana con la traduzione sistemata sulla 8.10.01. Nella 8.12 sta in static/languages/it.json; le chiavi nuove restano quelle dell'app.",
    default = true,
) {
    compatibleWith(FUNPRINT_COMPATIBILITY)

    execute {
        val translations = loadTranslations()
        var modules = 0
        patchWwwFiles(setOf(".js", ".json")) { path, text ->
            val result = when {
                path.endsWith("/languages/it.json") -> translateLanguageFile(text, translations)
                path.endsWith(".js") -> translateModule(text, translations)
                else -> Translation(text, false, 0)
            }
            if (result.found) modules++
            result.text
        }
        if (modules == 0) {
            throw PatchException(
                "Modulo della lingua italiana non trovato. Non c'è né case\"it\" né static/languages/it.json."
            )
        }
    }
}
