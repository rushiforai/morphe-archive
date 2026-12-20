package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardOcrPatchContractTest {
    @Test
    fun `ocr is one independent public patch with settings marker and runtime slices`() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
        val wiring = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardContributionWiring.kt", false)
        val group = repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/keyboard/GboardKeyboardToolsSettingsGroupFeature.java", false)
        val avail = repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesFeatureAvailability.java", false)
        val text = listOf(
            "extensions/extension/src/main/settings-text/values/gboard_settings_strings.xml",
            "extensions/extension/src/main/settings-text/values-b+zh+Hant/gboard_settings_strings.xml",
        ).joinToString("\n") { repoText(it, false) }
        val readme = repoText("README.md", false)

        listOf(
            "val gboardOcrScanTextPatch = gboardPublicResourcePatch(",
            "name = \"Enable OCR / Scan Text\"",
            "Enable the OCR / Scan Text feature with Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.",
            "gboardOcrFeatureMarkerPatch",
        ).forEach { assertTrue(registry.contains(it)) }
        assertTrue(wiring.contains("gboardOcrFlagValuePatch") && wiring.contains("gboardOcrRuntimePatch"))
        assertTrue(group.contains("new GboardOcrSettingsFeature(context)"))
        assertTrue(group.indexOf("new GboardLongPressQuickActionsSettingsFeature(context)") < group.indexOf("new GboardOcrSettingsFeature(context)"))
        assertFalse(group.contains("GboardLatinGlobeKeyIgnoreIntervalSettingsFeature"))
        assertTrue(avail.contains("FEATURE_OCR_SCAN_TEXT") && avail.contains("dev.jason.gboardpatches.feature.ocr_scan_text"))
        listOf(
            ">OCR / 掃描文字</string>", ">Control the backend engine used for text recognition.</string>",
            ">控制文字辨識的後端引擎。</string>", ">文字辨識後端引擎</string>", "gboard_patches_ocr_header_summary",
            ">Official models must be downloaded through Google Play services.</string>",
            ">需要透過 Google Play services 下載官方模型</string>",
        ).forEach { assertTrue(text.contains(it)) }
        assertFalse(text.contains("gboard_patches_ocr_engine_summary"))
        assertTrue(readme.contains("`Long-Press Editing Shortcuts`") && readme.contains("`Enable OCR / Scan Text`"))
    }
}
