import java.io.File

/**
 * The apps the patches are for, from .github/scripts/apps.json: folder name to the app's name in
 * Morphe Manager. app-scope.mjs reads the same file, so a new app is known to both.
 */
fun releaseApps(json: String): Map<String, String> {
    val apps = Regex(""""([^"]+)"\s*:\s*"([^"]+)"""").findAll(json)
        .associate { it.groupValues[1] to it.groupValues[2] }
    check(apps.isNotEmpty()) { "No apps in apps.json" }
    return apps
}

/** [instagramChangelog] of the CHANGELOG.md at [changelog], or "" without one. */
fun instagramChangelog(changelog: File, apps: File): String {
    if (!changelog.exists()) return ""
    val otherApps = releaseApps(apps.readText()).values - "Instagram"
    return instagramChangelog(changelog.readText(), otherApps)
}

/**
 * CHANGELOG.md, cut down to what an Instagram user needs, one line per item:
 * "# version date", "= kind" (new, fix, better) and "- text". No links, no other apps.
 *
 * A line is another app's when its scope is that app or "app - patch", the way app-scope.mjs reads
 * scopes. Spotify is gone, but older releases in CHANGELOG.md still have its lines.
 */
fun instagramChangelog(changelog: String, otherApps: Collection<String>): String {
    val out = StringBuilder()
    var version: String? = null
    var kind: String? = null
    val items = mutableListOf<Pair<String, String>>()
    fun flush() {
        val v = version ?: return
        if (items.isEmpty()) return
        out.append("# ").append(v).append('\n')
        var last: String? = null
        for ((k, text) in items) {
            if (k != last) out.append("= ").append(k).append('\n')
            last = k
            out.append("- ").append(text).append('\n')
        }
    }
    val heading = Regex("""^#{1,2} \[?([0-9][^\]\s]*)\]?(?:\([^)]*\))?\s*\(([0-9-]+)\)""")
    for (raw in changelog.lines()) {
        val line = raw.trimEnd()
        val h = heading.find(line)
        if (h != null) {
            flush()
            version = h.groupValues[1] + " " + h.groupValues[2]
            items.clear()
            kind = null
            continue
        }
        if (line.startsWith("### ")) {
            kind = when {
                line.contains("Fix") -> "fix"
                line.contains("Feature") -> "new"
                else -> "better"
            }
            continue
        }
        if (!line.startsWith("* ") || kind == null) continue
        var text = line.removePrefix("* ")
        // The commit link and any "closes #n" after it.
        text = text.replace(Regex("""\s*\(\[[0-9a-f]{7,}\]\([^)]*\)\).*$"""), "")
        text = text.replace(Regex("""\[([^\]]*)\]\([^)]*\)"""), "$1")
        val scope = Regex("""^\*\*([^*]+):\*\*\s*""").find(text)
        if (scope != null) {
            val name = scope.groupValues[1]
            if (otherApps.any { name.equals(it, ignoreCase = true) || name.startsWith("$it - ", ignoreCase = true) }) continue
            text = text.removeRange(scope.range)
            // "Instagram - Mascot" reads as "Mascot: ..." here, where everything is Instagram.
            val patch = name.removePrefix("Instagram - ")
            if (!name.equals("Instagram", ignoreCase = true)) text = "$patch: $text"
        }
        if (text.isNotBlank()) items.add(kind!! to text.trim())
    }
    flush()
    return out.toString()
}
