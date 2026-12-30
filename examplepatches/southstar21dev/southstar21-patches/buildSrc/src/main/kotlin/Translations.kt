import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

/**
 * Builds the settings menus' translations (i18n/<code>.json, named in i18n/languages.json) into
 * TrData.java, which the shared kit's Tr reads. The language files hold both apps' strings; each app
 * keeps only those its own [code] has, so one app doesn't carry the other's. Without [withLanguages] it
 * is an empty table.
 */
@CacheableTask
abstract class TranslationsTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val source: DirectoryProperty

    @get:Input
    abstract val withLanguages: Property<Boolean>

    /** The app's Java source folders (its own and the shared kit). */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val code: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        val dir = output.get().asFile
        dir.deleteRecursively()
        val file = File(dir, "app/southstar21/extension/shared/settings/TrData.java")
        file.parentFile.mkdirs()
        val all = if (withLanguages.get()) readLanguages(source.get().asFile) { logger.warn(it) } else emptyList()
        val text = code.asFileTree.matching { include("**/*.java") }.files.joinToString("\n") { it.readText() }
        // Looked up once for each text, not for each language: the sources are several MB.
        val used = usedIn(text, all.flatMapTo(LinkedHashSet()) { it.table.keys })
        val languages = all.map { lang -> Language(lang.code, lang.name, lang.table.filterKeys { it in used }) }
        file.writeText(trDataSource(languages))
    }
}

/**
 * Those of [keys] that are text in [code] (Java sources): as a literal, or literals joined with +. A key found
 * nowhere is another app's. Finding a key that isn't used only costs a little room.
 */
fun usedIn(code: String, keys: Collection<String>): Set<String> {
    val text = joined(code)
    return keys.filterTo(LinkedHashSet()) { javaLiteral(it).removeSurrounding("\"") in text }
}

/** [code] with "a" + "b" joined into "ab" and \uXXXX escapes read, as javac sees the literals. */
private fun joined(code: String): String = Regex("""\\u([0-9a-fA-F]{4})""").replace(Regex(""""\s*\+\s*"""").replace(code, "")) {
    it.groupValues[1].toInt(16).toChar().toString()
}

/** One translation: its code, its name in itself, and English to translated text. */
class Language(val code: String, val name: String, val table: Map<String, String>)

/** The languages in [dir], each with only the translations that are filled in and keep their placeholders. */
fun readLanguages(dir: File, warn: (String) -> Unit = {}): List<Language> {
    val meta = File(dir, "languages.json")
    if (!meta.exists()) return emptyList()
    return parseJsonObject(meta.readText()).map { (code, name) ->
        val file = File(dir, "$code.json")
        val raw = if (file.exists()) parseJsonObject(file.readText()) else emptyMap()
        val table = LinkedHashMap<String, String>()
        for ((english, translated) in raw) {
            if (translated.isEmpty()) continue
            if (placeholders(english) != placeholders(translated)) {
                warn("i18n/$code.json: placeholders differ, kept English for ${english.take(60)}")
                continue
            }
            table[english] = translated
        }
        Language(code, name, table)
    }
}

/** The format placeholders in [s] (%s, %d, %1$s...), sorted, so their order may change. */
fun placeholders(s: String): List<String> = // Only the conversions the menu uses: "%0 dışında" or "%86'sı" in a translation is a plain percent sign.
    Regex("""%(\d+\$)?[-#+0,(]*\d*(\.\d+)?[sdfxc%]""").findAll(s).map { it.value }.filter { it != "%%" }
        .map { it.replace(Regex("""^%\d+\$"""), "%") }.sorted().toList()

private const val SEP = '\u0001'

/** Java string literals stay under the class file's 64 KB limit: chunks of at most this many UTF-8 bytes. */
private const val CHUNK_BYTES = 30_000

fun trDataSource(languages: List<Language>): String {
    val out = StringBuilder()
    out.append("package app.southstar21.extension.shared.settings;\n\n")
    out.append("// Made by the build from i18n/*.json (buildSrc/src/main/kotlin/Translations.kt). Don't edit.\n")
    out.append("final class TrData {\n")
    out.append("    static final String[] CODES = {").append(languages.joinToString(", ") { javaLiteral(it.code) }).append("};\n")
    out.append("    static final String[] NAMES = {").append(languages.joinToString(", ") { javaLiteral(it.name) }).append("};\n\n")
    out.append("    private TrData() {\n    }\n\n")
    out.append("    static String[] chunks(String code) {\n        switch (code) {\n")
    for (lang in languages) {
        out.append("            case ").append(javaLiteral(lang.code)).append(":\n                return new String[]{\n")
        for (chunk in chunks(lang.table)) out.append("                        ").append(javaLiteral(chunk)).append(",\n")
        out.append("                };\n")
    }
    out.append("            default:\n                return new String[0];\n        }\n    }\n}\n")
    return out.toString()
}

private fun chunks(table: Map<String, String>): List<String> {
    val out = mutableListOf<String>()
    val cur = StringBuilder()
    var bytes = 0
    for ((k, v) in table) {
        val entry = "$k$SEP$v$SEP"
        val size = entry.toByteArray(Charsets.UTF_8).size
        if (bytes + size > CHUNK_BYTES && cur.isNotEmpty()) {
            out += cur.toString()
            cur.clear()
            bytes = 0
        }
        cur.append(entry)
        bytes += size
    }
    if (cur.isNotEmpty()) out += cur.toString()
    return out
}

fun javaLiteral(s: String): String {
    val b = StringBuilder("\"")
    for (c in s) {
        when {
            c == '\\' -> b.append("\\\\")
            c == '"' -> b.append("\\\"")
            c == '\n' -> b.append("\\n")
            c == '\r' -> b.append("\\r")
            c == '\t' -> b.append("\\t")
            c < ' ' || c in '\u007f'..'\u009f' || c == '\u2028' || c == '\u2029' -> b.append(String.format("\\u%04x", c.code))
            else -> b.append(c)
        }
    }
    return b.append('"').toString()
}

/** A flat JSON object of strings, in file order. */
fun parseJsonObject(json: String): LinkedHashMap<String, String> {
    val out = LinkedHashMap<String, String>()
    var i = 0
    fun ws() {
        while (i < json.length && json[i].isWhitespace()) i++
    }
    fun str(): String {
        check(json[i] == '"') { "Expected a string at $i" }
        i++
        val b = StringBuilder()
        while (json[i] != '"') {
            val c = json[i++]
            if (c != '\\') {
                b.append(c)
                continue
            }
            when (val e = json[i++]) {
                'n' -> b.append('\n')

                't' -> b.append('\t')

                'r' -> b.append('\r')

                'b' -> b.append('\b')

                'f' -> b.append('\u000c')

                'u' -> {
                    b.append(json.substring(i, i + 4).toInt(16).toChar())
                    i += 4
                }

                else -> b.append(e)
            }
        }
        i++
        return b.toString()
    }
    ws()
    check(json[i] == '{') { "Expected an object" }
    i++
    ws()
    if (json[i] == '}') return out
    while (true) {
        ws()
        val k = str()
        ws()
        check(json[i] == ':') { "Expected : at $i" }
        i++
        ws()
        out[k] = str()
        ws()
        if (json[i] == ',') {
            i++
            continue
        }
        check(json[i] == '}') { "Expected , or } at $i" }
        return out
    }
}
