package app.morphe.extension.shared.patches.flags

import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import org.json.JSONObject
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource

/** One override to write: a flag key and its value. */
data class FlagEntry(val key: String, val value: FlagValue)

/** What reading import text gave. */
sealed interface ImportOutcome {
    data class Parsed(val entries: List<FlagEntry>) : ImportOutcome

    data class Rejected(val reason: ImportError) : ImportOutcome
}

/** Why import text was refused, with the message shown for it. */
enum class ImportError(val message: String) {
    TOO_LARGE("The flags are too large to import"),
    MALFORMED("The JSON or XML could not be read"),
    UNREADABLE("The file could not be read"),
}

/** Reads pasted or imported flag text: a JSON object, Phenotype XML, or `key=value` lines. */
object FlagImport {
    /** Imports beyond this many characters are refused; Photos' full flag baseline is ~230 KB. */
    const val MAX_TEXT_CHARS = 4_194_304

    private val COMMENT_PREFIXES = listOf("#", "//", ";", "<!--")
    private val XML_STARTS = listOf("<?xml", "<map", "<package")
    private val XML_TYPES =
        mapOf(
            "boolean" to ValueKind.BOOLEAN,
            "float" to ValueKind.DECIMAL,
            "double" to ValueKind.DECIMAL,
            "long" to ValueKind.WHOLE,
            "int" to ValueKind.WHOLE,
            "integer" to ValueKind.WHOLE,
        )

    private enum class Format {
        JSON,
        XML,
        LINES,
    }

    /** Every entry [text] holds, skipping empty keys and Morphe's own `_` keys. */
    fun parse(text: String): ImportOutcome {
        if (text.length > MAX_TEXT_CHARS) {
            return ImportOutcome.Rejected(ImportError.TOO_LARGE)
        }
        val entries =
            when (formatOf(text)) {
                Format.JSON -> runCatching { json(text) }
                Format.XML -> runCatching { xml(text) }
                Format.LINES -> Result.success(text.lineSequence().mapNotNull(::line).toList())
            }
        return entries.fold(
            onSuccess = { parsed ->
                ImportOutcome.Parsed(
                    parsed.filterNot { it.key.isEmpty() || it.key.startsWith("_") }
                )
            },
            onFailure = { ImportOutcome.Rejected(ImportError.MALFORMED) },
        )
    }

    private fun formatOf(text: String): Format {
        val first = text.lineSequence().map { it.trim() }.firstOrNull { !isComment(it) }.orEmpty()
        return when {
            first.startsWith("{") -> Format.JSON
            first.contains("<flag") || XML_STARTS.any { first.startsWith(it) } -> Format.XML
            else -> Format.LINES
        }
    }

    private fun isComment(line: String): Boolean =
        line.isEmpty() || COMMENT_PREFIXES.any { line.startsWith(it) }

    private fun line(raw: String): FlagEntry? {
        val line = raw.trim()
        val key = line.substringBefore('=', "").trim()
        if (isComment(line) || isComment(key)) {
            return null
        }
        return FlagValue.parse(line.substringAfter('='))?.let { FlagEntry(key, it) }
    }

    private fun json(text: String): List<FlagEntry> {
        val json = JSONObject(text)
        return json.keys().asSequence().map { FlagEntry(it, FlagValue.from(json.get(it))) }.toList()
    }

    private fun xml(text: String): List<FlagEntry> {
        val doc =
            DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(InputSource(StringReader(text)))
        return elements(doc, "flag").map { FlagEntry(it.getAttribute(NAME_ATTR), typed(it)) } +
            elements(doc, "boolean").map {
                FlagEntry(
                    it.getAttribute(NAME_ATTR),
                    FlagValue.Bool(it.getAttribute(VALUE_ATTR).toBoolean()),
                )
            } +
            elements(doc, "long").mapNotNull { el ->
                el.getAttribute(VALUE_ATTR).toLongOrNull()?.let {
                    FlagEntry(el.getAttribute(NAME_ATTR), FlagValue.Whole(it))
                }
            } +
            elements(doc, "string").map {
                FlagEntry(it.getAttribute(NAME_ATTR), FlagValue.Text(it.textContent.orEmpty()))
            }
    }

    private fun typed(flag: Element): FlagValue {
        val kind = XML_TYPES[flag.getAttribute("type").lowercase()] ?: ValueKind.TEXT
        return kind.parse(flag.getAttribute(VALUE_ATTR))
    }

    private fun elements(doc: Document, tag: String): List<Element> {
        val nodes = doc.getElementsByTagName(tag)
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
    }
}

private const val NAME_ATTR = "name"
private const val VALUE_ATTR = "value"
