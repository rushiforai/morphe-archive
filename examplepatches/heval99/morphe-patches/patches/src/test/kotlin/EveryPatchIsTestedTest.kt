import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** A patch no smoke test names would ship without anyone having seen it applied: nothing else notices that. */
class EveryPatchIsTestedTest {

    /** Class files by the source file they come from: FooTest, FooTest$1 and FooTestKt are one. */
    private val sources: Map<String, List<String>> = File(javaClass.protectionDomain.codeSource.location.toURI()).listFiles().orEmpty()
        .filter { it.extension == "class" }
        .groupBy({ it.nameWithoutExtension.substringBefore('$').removeSuffix("Kt") }, { it.readBytes().toString(Charsets.ISO_8859_1) })

    /** Whether one of [files] has exactly [text] as a constant: tag 1, the length, the bytes. Kotlin copies a const val in there. */
    private fun has(files: List<String>, text: String): Boolean {
        val bytes = text.toByteArray()
        val entry = (byteArrayOf(1, (bytes.size shr 8).toByte(), bytes.size.toByte()) + bytes).toString(Charsets.ISO_8859_1)
        return files.any { entry in it }
    }

    /** The class files of every smoke test, with those of the support files it calls. */
    private val tests: List<List<String>> = sources.filterKeys { it.endsWith("SmokeTest") }.map { (_, files) ->
        files + sources.filterKeys { !it.endsWith("Test") && has(files, "${it}Kt") }.values.flatten()
    }

    private fun untested(name: String, packages: List<String>): List<String> = when {
        packages.isEmpty() -> if (tests.any { has(it, name) }) emptyList() else listOf(name)
        else -> packages.filter { pkg -> tests.none { has(it, pkg) && has(it, name) } }.map { "$name ($it)" }
    }

    @Test
    fun `every patch in the bundle is named by a smoke test of its app`() {
        assertEquals(listOf("No such patch (com.brave.browser)"), untested("No such patch", listOf("com.brave.browser")), "the search accepts anything")
        val patches = loadAllPatches(newestPatchBundle(repoRoot())).filter { it.name != null }
        assertTrue(patches.size > 500, "only ${patches.size} patches in the bundle")
        val missing = patches.flatMap { patch -> untested(patch.name!!, patch.compatibility.orEmpty().mapNotNull { it.packageName }.distinct()) }
        assertEquals(emptyList<String>(), missing.sorted(), "patches without a smoke test")
    }
}
