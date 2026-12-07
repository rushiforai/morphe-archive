package app.stationtv.patches.shared

import app.morphe.patcher.patch.resourceFile

object ConfigEditor {
    private const val CONFIG_PATH = "assets/app_settings.dat"

    fun edit(vararg entries: Pair<String, String>) {
        val file = resourceFile(CONFIG_PATH, true)
        var content = file.readText()

        entries.forEach { (key, value) ->
            val regex = Regex("""(<entry key="$key">)[^<]*(</entry>)""")
            content = if (regex.containsMatchIn(content)) {
                regex.replace(content) { match ->
                    "${match.groupValues[1]}$value${match.groupValues[2]}"
                }
            } else {
                val entry = "<entry key=\"$key\">$value</entry>"
                if (content.contains("</properties>")) {
                    content.replace("</properties>", "\t$entry\n</properties>")
                } else {
                    content + entry
                }
            }
        }

        file.writeText(content)
    }
}
