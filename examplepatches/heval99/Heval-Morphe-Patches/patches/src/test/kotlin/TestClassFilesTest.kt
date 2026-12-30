import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * patches/build.gradle.kts offers Gradle only the class files called ...Test (and tools/): each one it is offered gets a
 * JVM of its own. A test in a class with another name would silently never run, so this looks for one.
 */
class TestClassFilesTest {

    @Test
    fun `every class with a test has a name that is run`() {
        val folder = File(TestClassFilesTest::class.java.protectionDomain.codeSource.location.toURI())
        assertTrue(folder.isDirectory, "not a class folder: $folder")
        val marks = listOf("Test", "RepeatedTest", "TestFactory", "TestTemplate").map { "Lorg/junit/jupiter/api/$it;" } +
            "Lorg/junit/jupiter/params/ParameterizedTest;"
        val withTests = folder.walkTopDown().filter { it.isFile && it.extension == "class" }
            .filter { file -> file.readBytes().toString(Charsets.ISO_8859_1).let { text -> marks.any { it in text } } }
            .map { it.relativeTo(folder).invariantSeparatorsPath }.filterNot { it.startsWith("tools/") }.toList()
        assertTrue("TestClassFilesTest.class" in withTests, "the search does not find this very test")
        // This class names the annotations in strings, which is how it finds itself; the others are annotated.
        assertEquals(emptyList<String>(), withTests.filterNot { it.endsWith("Test.class") && '$' !in it }, "classes with tests that never run")
    }
}
