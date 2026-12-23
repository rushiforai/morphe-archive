package sofabaton.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml

private object Strings

internal fun addStrings(group: String) {
    for (suffix in listOf("", "-en-rUS", "-de", "-fr", "-ja-rJP", "-zh-rCN", "-zh-rTW")) {
        val path = "addresources/values$suffix/$group/strings.xml"
        val stream = Strings::class.java.classLoader!!.getResourceAsStream(path)
            ?: throw PatchException("Missing $path")
        stream.use {
            readXml(it).use { source ->
                resourceXml("res/values$suffix/strings.xml").use { target ->
                    for (string in source.root.children("string")) {
                        val name = string.attribute("name") ?: throw PatchException("Unnamed string in $path")
                        if (target.resourceOrNull(name) != null) throw PatchException("Duplicate $name in $path")
                        target.root.appendCopy(string)
                    }
                }
            }
        }
    }
}
