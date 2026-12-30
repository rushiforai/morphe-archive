import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class TranslationsTest {
    @Test
    fun placeholdersMayMoveButNotChange() {
        assertEquals(placeholders("%1\$s of %2\$s"), placeholders("%2\$s içinde %1\$s"))
        assertEquals(placeholders("%s%% size"), placeholders("%%%s boyut"))
        assertFalse(placeholders("%s more") == placeholders("daha fazla"))
        // A percent sign before a number is a word, not a placeholder.
        assertEquals(emptyList<String>(), placeholders("%0 onu gizler, %86'dadır"))
    }

    @Test
    fun emptyAndBrokenTranslationsAreLeftOut() {
        val dir = Files.createTempDirectory("i18n").toFile()
        File(dir, "languages.json").writeText("""{"tr": "Türkçe"}""")
        File(dir, "tr.json").writeText("""{"Off": "Kapalı", "On": "", "%s more": "daha fazla", "Line\nbreak": "Satır\nsonu"}""")
        val warnings = mutableListOf<String>()
        val lang = readLanguages(dir) { warnings += it }.single()
        assertEquals("tr", lang.code)
        assertEquals("Türkçe", lang.name)
        assertEquals(mapOf("Off" to "Kapalı", "Line\nbreak" to "Satır\nsonu"), lang.table)
        assertEquals(1, warnings.size)
        dir.deleteRecursively()
    }

    @Test
    fun onlyTheAppsOwnTextsAreUsed() {
        val code = """a("Off"); b("One long " +
            "text"); c("Say \"hi\""); d("Caf\u00e9");"""
        val keys = listOf("Off", "One long text", "Say \"hi\"", "Café", "Another app's")
        assertEquals(keys.dropLast(1).toSet(), usedIn(code, keys))
    }

    @Test
    fun sourceKeepsEveryCharacterEscaped() {
        val src = trDataSource(listOf(Language("tr", "Türkçe", mapOf("A \"quote\"" to "Bir\n\"alıntı\""))))
        assertTrue(src.contains("""static final String[] CODES = {"tr"};"""))
        assertTrue(src.contains("""A \"quote\"\u0001Bir\n\"alıntı\"\u0001"""))
    }

    @Test
    fun longTablesSplitIntoChunks() {
        val big = (0 until 2000).associate { "Key number $it with some words" to "Anahtar $it, biraz kelimeyle" }
        val src = trDataSource(listOf(Language("tr", "Türkçe", big)))
        val literals = Regex("""^\s+"(.*)",$""", RegexOption.MULTILINE).findAll(src).map { it.groupValues[1] }.toList()
        assertTrue(literals.size > 1)
        assertTrue(literals.all { it.toByteArray().size < 65_535 })
    }
}
