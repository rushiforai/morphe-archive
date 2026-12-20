package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFlagValuePatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardRuntimePatchesContractTest {
    @Test
    fun `remaining features are independently published and enabled by default`() {
        val regs = GboardPublishedPatchCatalog.morpheRegistrations
        assertTrue(regs.none { it.name == "Hyperspeed Typing Animation" })
        val close = regs.single { it.name == "Close Proactive Suggestions" }.also { assertSame(gboardCloseProactiveSuggestionsPatch, it) }
        val quick = regs.single { it.name == "Quick Insert" }.also { assertSame(gboardQuickInsertPatch, it) }
        val generated = generatedPublishedPatches().associateBy { it["name"].asString }
        assertTrue(generated.getValue(close.name!!)["use"].asBoolean)
        assertTrue(generated.getValue(quick.name!!)["use"].asBoolean)
    }

    @Test
    fun `each public patch owns only its feature marker and runtime contributions`() {
        assertTrue(gboardCloseProactiveSuggestionsPatch.dependencies.any { it === gboardCloseProactiveSuggestionsFeatureMarkerPatch })
        assertTrue(gboardCloseProactiveSuggestionsPatch.dependencies.any { it === gboardCloseProactiveSuggestionsFlagValuePatch })
        assertTrue(gboardQuickInsertPatch.dependencies.any { it === gboardQuickInsertFeatureMarkerPatch })
        assertTrue(gboardQuickInsertPatch.dependencies.any { it === gboardQuickInsertFlagValuePatch })
    }

    @Test
    fun `public descriptions match the requested bilingual product copy`() {
        assertEquals("在主動建議列顯示關閉按鈕\nShow a dismiss button in the proactive suggestions bar.", gboardCloseProactiveSuggestionsPatch.description)
        assertEquals("啟用快速插入面板與工具列入口\nEnable the Quick Insert panel and toolbar access point.", gboardQuickInsertPatch.description)
    }
}
