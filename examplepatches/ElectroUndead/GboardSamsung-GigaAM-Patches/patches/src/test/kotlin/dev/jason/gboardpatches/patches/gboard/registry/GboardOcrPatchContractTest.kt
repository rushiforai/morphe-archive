package dev.jason.gboardpatches.patches.gboard.registry

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardOcrPatchContractTest {
    @Test
    fun `ocr is one independent public patch with settings marker and runtime slices`() {
        val root = repositoryRoot()
        val registry = read(root, REGISTRY)
        val contributionWiring = read(root, CONTRIBUTION_WIRING)
        val keyboardGroup = read(root, KEYBOARD_GROUP)
        val availability = read(root, AVAILABILITY)
        val settingsText = read(root, SETTINGS_TEXT)

        assertTrue(registry.contains("val gboardOcrScanTextPatch = gboardPublicResourcePatch("))
        assertTrue(registry.contains("name = \"Enable OCR / Scan Text\""))
        assertTrue(registry.contains("gboardOcrFeatureMarkerPatch"))
        assertTrue(contributionWiring.contains("gboardOcrFlagValuePatch"))
        assertTrue(contributionWiring.contains("gboardOcrRuntimePatch"))
        assertTrue(keyboardGroup.contains("new GboardOcrSettingsFeature(context)"))
        assertTrue(availability.contains("FEATURE_OCR_SCAN_TEXT"))
        assertTrue(availability.contains("dev.jason.gboardpatches.feature.ocr_scan_text"))
        assertTrue(settingsText.contains("gboard_patches_ocr_title"))
        assertTrue(settingsText.contains("gboard_patches_ocr_header_summary"))
        assertTrue(settingsText.contains(">OCR / Scan Text</translation>"))
        assertTrue(settingsText.contains(">OCR / Сканирование текста</translation>"))
    }

    private fun read(root: Path, relative: String): String =
        Files.readString(root.resolve(relative), StandardCharsets.UTF_8)

    private fun repositoryRoot(): Path {
        val workingDirectory = Path.of("").toAbsolutePath().normalize()
        return generateSequence(workingDirectory) { it.parent }
            .first { Files.isRegularFile(it.resolve("settings.gradle.kts")) }
    }

    private companion object {
        const val REGISTRY =
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/" +
                "GboardPatchRegistry.kt"
        const val CONTRIBUTION_WIRING =
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/" +
                "GboardContributionWiring.kt"
        const val KEYBOARD_GROUP =
            "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/keyboard/" +
                "GboardKeyboardToolsSettingsGroupFeature.java"
        const val AVAILABILITY =
            "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/" +
                "GboardPatchesFeatureAvailability.java"
        const val SETTINGS_TEXT =
            "extensions/extension/src/main/settings-text/gboard_settings_text.xml"
    }
}
