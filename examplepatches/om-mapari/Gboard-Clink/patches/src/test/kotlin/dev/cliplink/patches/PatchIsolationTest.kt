package dev.cliplink.patches

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path

/**
 * Keeps the image history callback as the only bytecode edit and forbids a runtime
 * dependency on another patch's classes.
 */
class PatchIsolationTest {
    private val bytecodeEdits = listOf(
        "addInstructions",
        "removeInstructions",
        "replaceInstruction",
        "mutableClass",
        "MutableMethod",
        "fingerprint",
        "Lpki;",
        "ClipboardContentProvider",
    )

    @Test
    fun onlyHistoryCaptureMayEditBytecode() {
        Files.walk(Path.of("src/main/kotlin")).use { stream ->
            stream.filter { it.toString().endsWith(".kt") }.forEach { file ->
                val text = Files.readString(file)
                val otherDevNamespace = Regex("""\bdev\.(?!cliplink\.)[A-Za-z_]""")
                assertFalse("$file refers to another dev namespace", otherDevNamespace.containsMatchIn(text))
                val forbidden = if (file.fileName.toString() == "ClinkHistoryCapturePatch.kt") {
                    assertEquals(1, Regex("""method\.addInstructions\(""").findAll(text).count())
                    listOf("replaceInstruction", "removeInstructions")
                } else {
                    bytecodeEdits
                }
                forbidden.forEach { word ->
                    assertFalse("$file must not contain '$word'", text.contains(word))
                }
            }
        }
    }
}
