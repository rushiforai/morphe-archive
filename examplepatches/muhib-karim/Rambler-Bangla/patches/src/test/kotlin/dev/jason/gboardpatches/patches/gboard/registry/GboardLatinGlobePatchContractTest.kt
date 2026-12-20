package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.latinglobe.gboardLatinGlobeKeyIgnoreIntervalBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.latinglobe.gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardLatinGlobePatchContractTest {
    @Test
    fun publicPatchHasExactMetadataDependenciesAnd1803Compatibility() = assertGboardPublicPatch(
        gboardLatinGlobeKeyIgnoreIntervalPatch,
        "Latin Globe Key Ignore Interval",
        listOf(gboardPatchesSettingsPatch, gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch, gboardLatinGlobeKeyIgnoreIntervalBytecodePatch),
        LATIN_GLOBE_DESCRIPTION,
        emptyOptions = true,
    )

    @Test
    fun generatedInventoryMatchesRegistrationsAndContainsExactlyOneLatinGlobe() {
        assertPublishedInventoryRow("Latin Globe Key Ignore Interval", LATIN_GLOBE_DESCRIPTION)
    }

    @Test
    fun readmeListsLatinGlobeWithThePublicEnglishDescription() {
        val readme = repoText("README.md", normalizeCrlf = false)
        assertTrue(readme.contains("`Latin Globe Key Ignore Interval`"))
        assertTrue(readme.contains("patches-list.json"))
    }

    @Test
    fun latinGlobeAdmitsOnlyReviewedFactoryAndIntervalBindingsWithoutFlagFactory() {
        val profile = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json")
        assertEquals("18.5.4", profile.get("target_version").asString)
        val bindings = profile.getAsJsonObject("bindings")
        assertFalse(bindings.has("flag_factory"))
        assertEquals(setOf("latin_globe_factory", "latin_globe_interval_field"), bindings.keySet().filter { it.contains("latin_globe") }.toSet())
        assertTrue(bindings.getAsJsonObject("latin_globe_factory").toString().contains("Lyrt;"))
        assertTrue(bindings.toString().contains("flag_bool_getter"))
        assertFalse(bindings.toString().contains("vky"))
    }

    private companion object {
        const val LATIN_GLOBE_DESCRIPTION =
            "新增英文鍵盤地球鍵忽略時間覆寫，可獨立控制輸入後切語言延遲\n" +
                "Add an independent English globe key ignore interval override for post-typing language-switch delay."
    }
}
