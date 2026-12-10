/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared

import app.morphe.patcher.patch.resourceFile
import java.io.File
import java.io.StringWriter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.Element

/**
 * Keeps the resource edits of a patch out of the app's own resources, so a runtime switch can turn them on and off.
 *
 * Every edit is made in place as usual. [move] then puts each edited file into a folder whose name carries a
 * configuration [qualifier] (`layout-mnc999`, `values-mnc999-night`) and gives the original file back. The folder
 * matches only while the app sets that qualifier on its own configuration, which it does while the switch is on.
 *
 * @param decode decodes the resource files matching a path pattern of the patch context.
 * @param qualifier the qualifier of the folders the edits are moved to, such as `mcc999`.
 */
class Variants(private val decode: (String) -> Unit, private val qualifier: String) {
    private val res: File get() = resourceFile("res")
    private val originals = mutableMapOf<File, String>()
    private var patterns = emptyList<Regex>()

    /** Folders that already carry a qualifier of this kind of switch, which hold edits moved earlier. */
    private fun qualified(directory: String) = directory.split('-').any { Regex("m[cn]c\\d+").matches(it) }

    /** Whether [file] matches a pattern given to [snapshot]. */
    private fun covered(file: File) =
        file.extension == "xml" && !qualified(file.parentFile.name) && patterns.any { it.matches("${file.parentFile.name}/${file.name}") }

    private fun pattern(path: String): Regex {
        val glob = path.removePrefix("res/")
        return Regex(glob.split('*').joinToString(".*") { Regex.escape(it) })
    }

    /** Decodes the files of [paths] (patterns such as `res/layout&#42;/&#42;.xml`) and remembers their text before any edit. */
    fun snapshot(vararg paths: String) {
        paths.forEach { decode(it) }
        patterns = patterns + paths.map { pattern(it) }
        res.listFiles().orEmpty().flatMap { it.listFiles().orEmpty().toList() }
            .filter { covered(it) }
            .forEach { originals[it] = it.readText() }
    }

    /** [directory] with the qualifier after its resource type, the place the qualifier has in a folder name. */
    private fun qualify(directory: String, with: String = qualifier): String {
        val dash = directory.indexOf('-')
        return if (dash < 0) "$directory-$with" else "${directory.substring(0, dash)}-$with${directory.substring(dash)}"
    }

    private fun write(directory: String, name: String, text: String) {
        val file = res.resolve(directory).resolve(name)
        file.parentFile.mkdirs()
        file.writeText(text)
    }

    /**
     * Moves every edit made since [snapshot] into the qualified folders and restores the files. A layout or a drawable
     * is copied whole, with the copies of its other variants (`layout-land`) so those still apply while the switch is
     * on. A values file keeps only the entries that changed.
     *
     * @param skip files, as `folder/name.xml`, whose edit is dropped instead of moved.
     * @param also files, as `name.xml`, that another switch edits as well, which are also written for both
     *   qualifiers on at once, into folders named with [both].
     * @param both the qualifiers of the folders for both switches, such as `mcc999-mnc999`.
     * @return how many files were moved.
     */
    fun move(skip: Set<String> = emptySet(), also: Set<String> = emptySet(), both: String = ""): Int {
        val files = res.listFiles().orEmpty().flatMap { it.listFiles().orEmpty().toList() }.filter { covered(it) }
        val changed = files.filter { originals[it] != it.readText() }
        var moved = 0
        changed.forEach { file ->
            val directory = file.parentFile.name
            val edited = file.readText()
            val original = originals[file]
            if (original != null) file.writeText(original) else file.delete()
            if ("$directory/${file.name}" in skip) return@forEach
            if (directory.startsWith("values")) {
                valuesEntries(file, directory, original, edited)
            } else {
                write(qualify(directory), file.name, edited)
                if (file.name in also) write(qualify(directory, both), file.name, edited)
                // The variants of the file keep applying while the qualifier is set.
                files.filter { it.name == file.name && it.parentFile.name != directory && it !in changed }
                    .filter { it.parentFile.name.substringBefore('-') == directory.substringBefore('-') }
                    .forEach { write(qualify(it.parentFile.name), it.name, originals.getValue(it)) }
            }
            moved++
        }
        return moved
    }

    private fun parse(text: String) =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(text.byteInputStream()).documentElement

    private fun outer(element: Element): String = StringWriter().also {
        TransformerFactory.newInstance().newTransformer()
            .apply { setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes") }
            .transform(DOMSource(element), StreamResult(it))
    }.toString()

    private fun entries(root: Element): Map<String, Element> {
        val children = root.childNodes
        return (0 until children.length).map { children.item(it) }.filterIsInstance<Element>()
            .associateBy { "${it.tagName}/${it.getAttribute("name")}" }
    }

    /** Writes the entries of a values file that differ from [original] to the qualified folder. */
    private fun valuesEntries(file: File, directory: String, original: String?, edited: String) {
        val root = parse(edited)
        val before = original?.let { entries(parse(it)) }.orEmpty()
        val differing = entries(root).filter { (key, element) -> before[key]?.let { outer(it) } != outer(element) }
        if (differing.isEmpty()) return
        // A qualifier outranks the version and night folders, so an entry they also define would be hidden by this one.
        // Their entries are copied into qualified folders of their own, which are the more specific there.
        val locale = Regex("[a-z]{2,3}(-r[A-Z]{2})?|b\\+.*")
        val siblings = if (file.name == "strings.xml") emptyList() else res.listFiles().orEmpty()
            .filter { it.name.startsWith("values-") && !qualified(it.name) && !locale.matches(it.name.removePrefix("values-")) }
            .map { it.resolve(file.name) }.filter { it.exists() && it != file }
        siblings.forEach { sibling ->
            val own = entries(parse(sibling.readText()))
            val clash = own.filterKeys { it in differing }
            if (clash.isEmpty()) return@forEach
            val header = parse(sibling.readText()).attributes
            val opening = (0 until header.length).joinToString("") { " ${header.item(it).nodeName}=\"${header.item(it).nodeValue}\"" }
            write(
                qualify(sibling.parentFile.name),
                sibling.name,
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources$opening>\n${clash.values.joinToString("\n") { outer(it) }}\n</resources>\n",
            )
        }
        val attributes = root.attributes
        val opening = (0 until attributes.length).joinToString("") { " ${attributes.item(it).nodeName}=\"${attributes.item(it).nodeValue}\"" }
        write(
            qualify(directory),
            file.name,
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources$opening>\n${differing.values.joinToString("\n") { outer(it) }}\n</resources>\n",
        )
    }
}
