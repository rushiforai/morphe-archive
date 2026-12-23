package app.template.patches.opera.gx

/**
 * Splits the top-level JSON array into its member objects (brace-depth scan that
 * is tolerant of strings containing braces) and drops sponsored objects.
 *
 * Sponsored markers:
 *  - `"realUrl"` key present (partner tiles disclose their destination);
 *  - `url` points at the `operagx.gg` redirector (Opera's sponsored-link domain);
 *  - `url` contains an `operagx` affiliate tag (`?tag=operagx...`, Amazon et al.).
 *
 * @return null when nothing needed to change, otherwise the rewritten JSON and
 *         the number of removed entries.
 */
internal fun stripSponsoredEntries(content: String): Pair<String, Int>? {
    val arrayStart = content.indexOf('[')
    val arrayEnd = content.lastIndexOf(']')
    if (arrayStart < 0 || arrayEnd <= arrayStart) return null

    require(content.take(arrayStart).isBlank() && content.drop(arrayEnd + 1).isBlank()) {
        "Unexpected GX tile document"
    }
    val body = content.substring(arrayStart + 1, arrayEnd)
    val entries = mutableListOf<String>()
    var depth = 0
    var inString = false
    var escaped = false
    var objectStart = -1

    for (index in body.indices) {
        val char = body[index]
        when {
            escaped -> escaped = false
            inString && char == '\\' -> escaped = true
            char == '"' -> inString = !inString
            !inString && char == '{' -> {
                if (depth == 0) objectStart = index
                depth++
            }
            !inString && char == '}' -> {
                depth--
                if (depth == 0 && objectStart >= 0) {
                    entries += body.substring(objectStart, index + 1)
                    objectStart = -1
                }
            }
        }
    }

    require(depth == 0 && !inString && !escaped) { "Incomplete GX tile list" }
    var cursor = 0
    for ((index, entry) in entries.withIndex()) {
        val offset = body.indexOf(entry, cursor)
        require(body.substring(cursor, offset).trim() == if (index == 0) "" else ",") {
            "Unexpected GX array element"
        }
        cursor = offset + entry.length
    }
    require(body.substring(cursor).isBlank()) { "Unexpected GX array suffix" }
    val fields = Regex("""("(?:\\.|[^"\\])*")\s*:\s*("(?:\\.|[^"\\])*")""")
    val affiliateTag = Regex("[?&]tag=operagx")
    val kept = entries.filterNot { entry ->
        // Only use string-valued fields in the documented flat tile schema.
        // Leave titles alone, even if they contain partner-like text.
        val pairs = fields.findAll(entry).toList()
        val values = pairs.associate { it.groupValues[1] to it.groupValues[2] }
        val url = values["\"url\""]?.removeSurrounding("\"")?.replace("\\/", "/")
        require(url != null && values.size == pairs.size) { "Unexpected GX tile schema" }
        "\"realUrl\"" in values || url.startsWith("https://operagx.gg/") ||
            affiliateTag.containsMatchIn(url.substringBefore('#'))
    }

    if (kept.size == entries.size) return null

    val rebuilt = if (kept.isEmpty()) "[]" else kept.joinToString(",", prefix = "[", postfix = "]")
    return rebuilt to (entries.size - kept.size)
}
