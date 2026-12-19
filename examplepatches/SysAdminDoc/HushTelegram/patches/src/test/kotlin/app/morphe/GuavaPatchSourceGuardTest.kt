package app.morphe

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The bundle runs on Manager's Guava, which can be an older version than the one the build
 * compiles against (33.5.0 vs 33.7.1 at the time of writing). A patch that calls a method
 * added in a newer Guava would compile and pass every test here, then crash at runtime on
 * Manager's copy. This test makes that gap visible before it ships.
 */
class GuavaPatchSourceGuardTest {
    @Test
    fun patchSourcesDoNotImportGuavaDirectly() {
        // Gradle runs this with patches/ as the working directory; an IDE may use the repo root.
        val root = listOf(File("src/main"), File("patches/src/main")).firstOrNull { it.isDirectory }
            ?: throw AssertionError(
                "patches/src/main not found from ${File(".").absolutePath}; the guard would check nothing"
            )
        val sources = root.walk().filter { it.extension == "kt" || it.extension == "java" }.toList()
        assertTrue("No patch sources found under ${root.absolutePath}", sources.isNotEmpty())
        val violations = sources.asSequence()
            .flatMap { file ->
                file.readLines()
                    .filter { it.trimStart().startsWith("import com.google.common") }
                    .map { "${file.relativeTo(root)}: ${it.trim()}" }
            }
            .toList()
        assertTrue(
            "Patch sources import Guava directly. The bundle runs on Manager's Guava, " +
                "which may be an older version than the compile classpath. Use the standard " +
                "library or the patcher's own API instead.\n${violations.joinToString("\n")}",
            violations.isEmpty()
        )
    }
}
