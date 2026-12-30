import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** The Release workflow runs the unit tests of every extension that has some (six were missing until 2026-12-22). */
class ExtensionTestsInReleaseTest {
    @Test
    fun `every extension with unit tests is run by the Release workflow`() {
        val root = repoRoot()
        val workflow = File(root, ".github/workflows/release.yml").readText()
        val extensions = File(root, "extensions")
        val modules = extensions.walkTopDown().onEnter { it.name != "build" }
            .filter { it.isFile && it.name.endsWith("Test.java") }
            .map { it.relativeTo(extensions).invariantSeparatorsPath.substringBefore("/src/").replace('/', ':') }
            .toSet()
        assertTrue(modules.size > 10, "extension tests not found: $modules")
        val missing = modules.filterNot { ":extensions:$it:testDebugUnitTest" in workflow }
        assertTrue(missing.isEmpty(), "release.yml does not run the unit tests of $missing")
    }
}
