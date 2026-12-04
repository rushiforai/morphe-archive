package app.template.patches.duolingo

import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MppBundleLoaderTest {
    @Test
    fun `built bundle is discovered from the bundle by Morphe patch loader`() {
        val bundleDirectory = File(
            requireNotNull(System.getProperty("mpp.bundle.dir")) {
                "Gradle must provide the absolute .mpp output directory"
            },
        )
        val bundleFiles = bundleDirectory
            .listFiles { file -> file.isFile && file.extension == "mpp" }
            .orEmpty()

        assertTrue(
            bundleFiles.isNotEmpty(),
            "Expected at least one built .mpp bundle in ${bundleDirectory.absolutePath}",
        )

        // Load every generated archive. A bundle can contain many patches,
        // including patches for multiple apps.
        val loadedPatches = loadPatchesFromJar(bundleFiles.toSet())

        val expectedPatchNames = setOf(
            "Linear lesson progress",
            "Constant speed lesson progress",
            "Disable Rive lesson progress bar",
            "Remove leagues",
            "Block leagues notifications",
            "Remove video calls",
            "Remove video call path nodes (experimental)",
            "Hide video call quests",
            "Hide Organic Maps help button",
            "Acode storage improvements",
            "Make Paste a default quick-tool",
        )

        assertEquals(
            expectedPatchNames,
            loadedPatches.map { it.name }.toSet(),
            "The Morphe loader must discover every expected patch from the generated bundle(s)",
        )
        assertEquals(expectedPatchNames.size, loadedPatches.size, "Unexpected duplicate or missing patches")
        loadedPatches.forEach { assertNotNull(it.description, "Patch '${it.name}' must have a description") }
    }
}
