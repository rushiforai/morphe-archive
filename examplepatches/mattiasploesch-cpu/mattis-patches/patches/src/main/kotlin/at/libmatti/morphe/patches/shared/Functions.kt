package at.libmatti.morphe.patches.shared

import app.morphe.patcher.patch.resourceFile
import java.io.File

fun replaceValue(key: String, newValue: String, languages: String) {
    languages.split(",").map { it.trim() }.forEach { lang ->
        val path = if (lang == "en") {
            "res/values/strings.xml"
        } else {
            "res/values-$lang/strings.xml"
        }

        val file = resourceFile(path)
        if (!file.exists()) return@forEach

        val regex = Regex("""(<string name="$key">).*?(</string>)""")
        file.writeText(
            file.readText().replace(regex) {
                "${it.groupValues[1]}$newValue${it.groupValues[2]}"
            }
        )
    }
}

fun replaceValues(key: String, newValue: String) {
    val resDir = resourceFile("res")
    resDir.listFiles()
        ?.filter { it.isDirectory && (it.name == "values" || it.name.startsWith("values-")) }
        ?.forEach { dir ->
            val file = File(dir, "strings.xml")
            if (!file.exists()) return@forEach

            val regex = Regex("""(<string name="$key">).*?(</string>)""")
            file.writeText(
                file.readText().replace(regex) {
                    "${it.groupValues[1]}$newValue${it.groupValues[2]}"
                }
            )
        }
}