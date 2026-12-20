package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1803AutoFixAcceptancePatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1803AutoFixRoutePatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1803GenAiInitPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1803GenAiRefreshPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1803SmartEditInitPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1853PreferenceObserverPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardAiWritingToolsPatchRegistrySourceTest {
    @Test
    fun registryDefinesDedicatedAiWritingToolsPatch() {
        val source = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
        val wiring = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardContributionWiring.kt", false)
        listOf(
            "val gboardAiWritingToolsPatch = gboardPublicResourcePatch(",
            "name = \"AI Writing Tools\"",
            "description = \"啟用 AI 撰寫工具，支援所有語言\\nEnable AI writing tools with support for all languages.\"",
            "default = true", "gboardAiWritingToolsFeatureMarkerPatch", "gboardAiWritingToolsFlagValuePatch",
        ).forEach { assertTrue(source.contains(it)) }
        listOf("gboardAiWritingTools1803AutoFixRoutePatch", "gboardAiWritingTools1803GenAiRefreshPatch", "gboardAiWritingToolsDependencyPatch", "gboardAiWritingToolsTracePatch")
            .forEach { assertFalse(source.contains(it)) }
        listOf("gboardAiWritingToolsFlagValuePatch", "gboardAiWritingTools1853PreferenceObserverPatch").forEach { assertTrue(wiring.contains(it)) }
        listOf(
            "gboardAiWritingToolsSettingsVisibilityPatch", "gboardAiWritingToolsSignalPatch",
            "gboardAiWritingToolsVoiceCommandPatch", "gboardAiWritingToolsOfficialPreferencesPatch", "gboardAiWritingToolsBackendFactoryPatch",
        ).forEach { assertFalse(wiring.contains(it)) }
    }

    @Test
    fun formal1853AdmissionKeepsTypedFlagsAndExactPreferenceObservationOnly() {
        assertEquals(setOf("ai_writing_tools.flag", "ai_writing_tools.preference_observer"), GboardTargetAdmission.admittedContributionIdsByFeature.getValue("ai_writing_tools"))
        assertEquals(
            listOf(gboardPatchesSettingsPatch, gboardAiWritingToolsFeatureMarkerPatch, gboardAiWritingToolsFlagValuePatch, gboardAiWritingTools1853PreferenceObserverPatch),
            gboardAiWritingToolsPatch.dependencies.toList(),
        )
        val retired = setOf(
            gboardAiWritingTools1803AutoFixRoutePatch, gboardAiWritingTools1803AutoFixAcceptancePatch,
            gboardAiWritingTools1803GenAiInitPatch, gboardAiWritingTools1803GenAiRefreshPatch, gboardAiWritingTools1803SmartEditInitPatch,
        )
        assertTrue(gboardAiWritingToolsPatch.dependencies.none { it in retired })
    }

    @Test
    fun aiWritingToolsInventoryAndActiveSourcesHaveNoRetiredFallbackContracts() {
        val writingTools = assertPublishedInventoryRow("AI Writing Tools")
        assertTrue(writingTools.getAsJsonArray("dependencies").isEmpty)
        val bindings = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json").getAsJsonObject("bindings")
        assertFalse(bindings.has("flag_factory"))
        assertTrue(bindings.keySet().none { it.startsWith("ai_writing_tools_") })
        val pref = bindings.getAsJsonObject("writing_official_preference")
        assertEquals("Lcht;", pref.get("class_type").asString)
        assertEquals("x", pref.get("method_name").asString)
        assertEquals(listOf("I", "Z"), pref.getAsJsonArray("parameter_types").map { it.asString })
        assertEquals("Z", pref.get("return_type").asString)
        assertFalse(repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardContributionWiring.kt", false).contains("ai_writing_tools.bytecode"))
    }
}
