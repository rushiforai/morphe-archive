package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardClipboardContentLimitPatchContractTest {
    @Test
    fun `content limit stays an independent public patch`() {
        val patch = gboardClipboardContentLimitPatch
        assertEquals("Clipboard Custom Character Limit", patch.name)
        assertEquals(listOf(gboardPatchesSettingsPatch, gboardClipboardContentLimitFeatureMarkerPatch, gboardClipboardContentLimitFlagValuePatch), patch.dependencies.toList())
        assertTrue(patch.dependencies.none { it === gboardClipboardEnhancementsPatch })
        assertSame(patch, GboardPublishedPatchCatalog.morpheRegistrations.single { it.name == "Clipboard Custom Character Limit" })
    }

    @Test
    fun `marker runtime and settings use the dedicated boundary`() {
        assertTrue(repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/clipboardcontentlimit/GboardClipboardContentLimitFeatureMarkerPatch.kt", false)
            .contains("dev.jason.gboardpatches.feature.clipboard_content_limit"))
        assertTrue(repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/clipboardcontentlimit/GboardClipboardContentLimitPolicy.java", false)
            .contains("text_clip_item_char_limit"))
        assertTrue(repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/clipboardcontentlimit/GboardClipboardContentLimitRuntime.java", false)
            .contains("stockResult instanceof Long"))
        val settings = repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/clipboardcontentlimit/GboardClipboardContentLimitSettings.java", false)
        assertTrue(settings.contains("gboard_clipboard_content_limit") && settings.contains("DEFAULT_MAX_CHARACTERS = 20_000"))
    }
}
