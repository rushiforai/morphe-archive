package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.collectRepoSources
import dev.jason.gboardpatches.patches.gboard.shared.countExact
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardSettingsHomepagePatchContractTest {
    @Test
    fun actualPublicPatchKeepsExactDependenciesMarkerAndSingleRegistryRow() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt")
        val start = registry.indexOf("val gboardSettingsHomepagePatch = gboardPublicResourcePatch(")
        val patchBlock = registry.substring(start, registry.indexOf("@Suppress(\"unused\")", start + 1))

        assertEquals(1, registry.countExact("name = \"Settings Homepage Override\""))
        listOf("gboardPatchesSettingsPatch", "gboardSettingsHomepageFeatureMarkerPatch", "gboardSettingsHomepageBytecodePatch", "gboardHelpFeedbackBytecodePatch")
            .forEach { assertTrue(patchBlock.contains(it)) }
        assertEquals(4, Regex("gboard[A-Za-z]+Patch").findAll(patchBlock.substringAfter("dependsOn(").substringBeforeLast(")")).count())

        val marker = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/settingshomepage/GboardSettingsHomepageFeatureMarkerPatch.kt")
        assertTrue(marker.contains("dev.jason.gboardpatches.feature.settings_homepage"))
        assertTrue(marker.contains("setAndroidAttribute(\"value\", \"true\")"))
    }

    @Test
    fun generatedInventoryMatchesRegistrationsWithSettingsOnceAndTargetOnlyCompatibility() {
        assertPublishedInventoryRow("Settings Homepage Override")
        val constants = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/shared/Constants.kt")
        assertEquals(1, constants.countExact("GboardTargetAdmission.versionNames"))
        assertFalse(constants.contains("17.0.10"))
    }

    @Test
    fun generatedBindingsStayOnCurrentTargetWithoutRetiredFlagFactory() {
        val text = repoText("patches/src/main/resources/gboard/gboard-version-bindings.json")
        assertFalse(repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json").getAsJsonObject("bindings").has("flag_factory"))
        assertFalse(text.contains("17.0.10"))
    }

    @Test
    fun activeProductionContainsOnlyTheEntryVoidDelegateAndNoStaleSelectorTokens() {
        val sources = collectRepoSources("patches/src/main/kotlin", "extensions/extension/src/main/java")
        assertTrue(sources.contains("applySettingsHomepagePolicy(Ljava/lang/Object;)V"))
        listOf("Lddg;", "shouldUseNewSettingsStyle", "Ldgj;->a(Landroid/content/Context;)Z", "SettingsActivity;->t()I", "0x7f170e7e", "0x7f170e7f", "returnAndSkip")
            .forEach { assertFalse(sources.contains(it)) }
        assertFalse(Regex("\\bddg\\b").containsMatchIn(sources))
    }
}
