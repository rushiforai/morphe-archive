package dev.jason.gboardpatches.patches.gboard.shared

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardPreviewAssetsSourceTest {
    @Test
    fun everyPreviewPathInTheSettingsHasAnImage() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "settings.gradle.kts").isFile }
        val quotedPath = Regex("\"(settings-previews/[^\"]+\\.\\w+)\"")
        val paths = File(root, "extensions/extension/src/main/java").walkTopDown()
            .filter { it.extension == "java" }
            .flatMap { file -> quotedPath.findAll(file.readText()).map { it.groupValues[1] } }
            .toSet()

        assertTrue(paths.isNotEmpty())
        assertEquals(
            emptyList<String>(),
            paths.filterNot { File(root, "patches/src/main/resources/$it").isFile },
        )
    }
}
