package io.github.wunderwungiel.patches

import java.io.File
import kotlin.test.*

/** Checks the rules in AGENTS.md that can be read from the sources. */
class ConventionsTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { it.resolve("settings.gradle.kts").isFile }
    private val main = root.resolve("patches/src/main/kotlin/$PACKAGE_PATH")
    private val tests = root.resolve("patches/src/test/kotlin/$PACKAGE_PATH")
    private val extensions = root.resolve("extensions")
    private val apps = folders(main) - setOf("shared", "util")

    @Test
    fun `patches use the current patch builder`() {
        val deprecated = Regex("""\b(bytecodePatch|resourcePatch|rawResourcePatch)\b""")
        assertEquals(emptyList(), filesMatching(main, "kt", deprecated), "Declare patches with patch()")
    }

    @Test
    fun `app packages do not refer to one another`() {
        for (app in apps) {
            val others = Regex("""\bio\.github\.wunderwungiel\.patches\.(${(apps - app).joinToString("|")})\b""")
            val sources = filesMatching(main.resolve(app), "kt", others) +
                filesMatching(extensions.resolve(app), "java", others)
            assertEquals(emptyList(), sources, "$app refers to another app")
        }
    }

    @Test
    fun `every app has tests, an analysis and an entry in the guidelines`() {
        val guidelines = root.resolve("AGENTS.md").readText()
        for (app in apps) {
            assertTrue(files(tests.resolve(app), "kt").any { it.name.endsWith("Test.kt") }, "$app has no tests")
            assertTrue(root.resolve("docs/$app-analysis.md").isFile, "docs/$app-analysis.md is missing")
            assertContains(guidelines, "`$app/`", message = "AGENTS.md does not list $app/")
        }
    }

    @Test
    fun `every extension belongs to an app`() {
        assertEquals(emptySet(), folders(extensions) - apps)
    }

    /** Add a file here only if it reflects on Android, vendor or unobfuscated classes. */
    @Test
    fun `extensions reach obfuscated classes without reflection`() {
        val reflection = Regex(
            """\bjava\.lang\.reflect\b|\bClass\.forName\(|\.loadClass\(|""" +
                """\.get(Declared)?(Method|Field|Constructor)s?\(""",
        )
        val allowed = listOf(
            "extensions/eduvulcan/src/main/java/$PACKAGE_PATH/eduvulcan/runtime/WebMessages.java",
            "extensions/niagara/src/main/java/$PACKAGE_PATH/niagara/runtime/IconFinder.java",
            "extensions/niagara/src/main/java/$PACKAGE_PATH/niagara/runtime/ShellService.java",
        )
        assertEquals(allowed, filesMatching(extensions, "java", reflection), "Use addPatchInterface()")
    }

    private fun folders(parent: File) = parent.listFiles { file -> file.isDirectory }!!.map { it.name }.toSet()

    private fun files(folder: File, extension: String) =
        folder.walkTopDown().filter { it.isFile && it.extension == extension }.toList()

    private fun filesMatching(folder: File, extension: String, pattern: Regex) = files(folder, extension)
        .filter { pattern.containsMatchIn(it.readText()) }
        .map { it.relativeTo(root).invariantSeparatorsPath }
        .sorted()

    private companion object {
        const val PACKAGE_PATH = "io/github/wunderwungiel/patches"
    }
}
