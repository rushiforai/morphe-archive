package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchManifestPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributions1803Patch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardFloatingWebSearchPatchContractTest {
    @Test
    fun publicPatchIsIndependentDefaultOnAndOwnsTheRequiredClosure() {
        val patch = GboardPublishedPatchCatalog.morpheRegistrations.single { it.name == "Floating Web Search" }
        assertSame(gboardFloatingWebSearchPatch, patch)
        assertTrue(patch.default)
        assertEquals(
            "直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。\nOpen a floating web page directly from Gboard to quickly search for the information you need.",
            patch.description,
        )
        listOf(gboardPatchesSettingsPatch, gboardFloatingWebSearchFeatureMarkerPatch, gboardFloatingWebSearchManifestPatch, gboardAccessPointContributions1803Patch)
            .forEach { dep -> assertTrue(patch.dependencies.any { it === dep }) }
        val publicNames = GboardPublishedPatchCatalog.morpheRegistrations.mapNotNull { it.name }.toSet()
        assertTrue(patch.dependencies.mapNotNull { it.name }.none { it in publicNames })
    }

    @Test
    fun manifestContractAddsOnlyMarkerAndBrowserVisibilityQueries() {
        val source = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/websearch/GboardFloatingWebSearchManifestPatch.kt", false)
        listOf("android.support.customtabs.action.CustomTabsService", "android.intent.action.VIEW", "android.intent.category.BROWSABLE", "HTTPS_SCHEME = \"https\"")
            .forEach { assertTrue(source.contains(it)) }
        assertFalse(source.contains("WebView") || source.contains("ensureActivity"))
    }
}
