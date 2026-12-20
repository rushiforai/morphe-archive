package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardCapturePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardManifestPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardWebClipboardPatchRegistrySourceTest {
    @Test
    fun actualPublicPatchHasExactMetadataDependenciesAnd1853Compatibility() = assertGboardPublicPatch(
        gboardWebClipboardPatch,
        "Web Clipboard",
        listOf(gboardPatchesSettingsPatch, gboardWebClipboardFeatureMarkerPatch, gboardWebClipboardManifestPatch, gboardWebClipboardAssetsPatch, gboardWebClipboardCapturePatch),
        WEB_CLIPBOARD_DESCRIPTION,
        emptyOptions = true,
    )

    @Test
    fun generatedInventoryMatchesRegistrationsAndHasExactlyOneWebClipboard() {
        assertPublishedInventoryRow("Web Clipboard", WEB_CLIPBOARD_DESCRIPTION)
        assertEquals(1, generatedPublishedPatches().count { it.get("name").asString == "Clipboard Enhancements" })
    }

    @Test
    fun webClipboardUsesTheReviewed1853LifecycleBindingWithoutFlagFactory() {
        val bindings = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json").getAsJsonObject("bindings")
        assertFalse(bindings.has("flag_factory"))
        val lifecycle = bindings.getAsJsonObject("web_clipboard_create")
        assertEquals("method", lifecycle["kind"].asString)
        assertEquals("Lphr;", lifecycle["class_type"].asString)
        assertEquals("onCreate", lifecycle["method_name"].asString)
        assertTrue(lifecycle.getAsJsonArray("parameter_types").isEmpty)
        assertEquals("V", lifecycle["return_type"].asString)
    }

    private companion object {
        const val WEB_CLIPBOARD_DESCRIPTION =
            "新增手機自架的 Web Clipboard，支援瀏覽器同步、配對碼與快速設定開關\n" +
                "Add the phone-hosted Web Clipboard with browser sync, pairing, and a Quick Settings Tile."
    }
}
