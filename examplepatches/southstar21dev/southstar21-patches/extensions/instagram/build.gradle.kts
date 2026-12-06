extension {
    name = "extensions/instagram.mpe"
}

/**
 * CHANGELOG.md, cut down to what an Instagram user needs, one line per item:
 * "# version date", "= kind" (new, fix, better) and "- text". No links, no other apps.
 */
fun instagramChangelog(): String {
    val file = rootProject.file("CHANGELOG.md")
    if (!file.exists()) return ""
    // Spotify is gone, but older releases in CHANGELOG.md still have its lines.
    val otherApps = listOf("YouTube Music", "Spotify")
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
    for (raw in file.readLines()) {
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
            if (otherApps.any { name.equals(it, ignoreCase = true) }) continue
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

fun javaString(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""

android {
    namespace = "app.southstar21.extension.instagram"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Shown at the top of the settings menu.
        buildConfigField("String", "PATCHES_VERSION", "\"${rootProject.version}\"")
        // The changelog page and the banner after an update.
        buildConfigField("String", "CHANGELOG", javaString(instagramChangelog()))
    }
}
