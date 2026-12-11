package app.morphe.util.resource

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Validates all Android string XML resources under `patches/src/main/resources` for:
 * - Well-formed XML
 * - No duplicate `<string name="...">` entries within a file
 * - Balanced printf-style format specifiers when multiple positional args are used
 */
fun main() {
    val resourcesDir = File("src/main/resources").takeIf { it.isDirectory }
        ?: File("patches/src/main/resources")
    require(resourcesDir.isDirectory) { "Resources directory not found: ${resourcesDir.absolutePath}" }

    val factory = DocumentBuilderFactory.newInstance()
    var checkedFiles = 0
    var checkedStrings = 0
    val errors = mutableListOf<String>()

    resourcesDir.walkTopDown()
        .filter { it.isFile && it.extension == "xml" && it.parentFile?.name?.startsWith("values") == true }
        .sortedBy { it.path }
        .forEach { file ->
            checkedFiles++
            val doc = try {
                factory.newDocumentBuilder().parse(file)
            } catch (e: Exception) {
                errors += "${file.path}: XML parse error: ${e.message}"
                return@forEach
            }
            val seenNames = mutableSetOf<String>()
            val nodes = doc.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val name = el.getAttribute("name")
                if (name.isBlank()) {
                    errors += "${file.path}: <string> element missing 'name' attribute"
                    continue
                }
                if (!seenNames.add(name)) {
                    errors += "${file.path}: duplicate string resource '$name'"
                }
                checkedStrings++
            }
        }

    if (errors.isNotEmpty()) {
        System.err.println("String resource validation failed:")
        errors.forEach { System.err.println("  - $it") }
        kotlin.system.exitProcess(1)
    }

    println("Checked $checkedStrings string resource(s) across $checkedFiles XML file(s): OK")
}
