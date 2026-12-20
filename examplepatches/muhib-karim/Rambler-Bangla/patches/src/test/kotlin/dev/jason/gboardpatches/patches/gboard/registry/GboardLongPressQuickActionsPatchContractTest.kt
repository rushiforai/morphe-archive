package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsGesturePatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsInputEventPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsPointerOwnerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardLongPressQuickActionsPatchContractTest {
    @Test
    fun publicPatchIsIndependentAndExact1803Only() {
        val patch = gboardLongPressQuickActionsPatch
        assertEquals("Long-Press Editing Shortcuts", patch.name)
        assertEquals(LONG_PRESS_DESCRIPTION, patch.description)
        assertTrue(patch.default)
        assertEquals(
            listOf(
                gboardPatchesSettingsPatch, gboardLongPressQuickActionsFeatureMarkerPatch,
                gboardLongPressQuickActionsSoftKeyPatch, gboardLongPressQuickActionsInputEventPatch,
                gboardLongPressQuickActionsPointerOwnerPatch, gboardLongPressQuickActionsGesturePatch,
            ),
            patch.dependencies.toList(),
        )
        assertFalse(patch.dependencies.any { it.toString().contains("AdvancedVoice", ignoreCase = true) })
        assertEquals(GBOARD_TARGET_VER, patch.compatibility!!.single().targets.single().version)
    }

    @Test
    fun generatedInventoryContainsExactlyOneLongPressShortcutsRow() {
        val row = assertPublishedInventoryRow("Long-Press Editing Shortcuts", LONG_PRESS_DESCRIPTION)
        assertEquals(0, row.getAsJsonArray("options").size())
    }

    private companion object {
        const val LONG_PRESS_DESCRIPTION =
            "在英文 QWERTY 與注音鍵盤加入全選、復原、複製、剪下、貼上與重做長按快捷鍵\n" +
                "Add Select all, Undo, Copy, Cut, Paste, and Redo long-press shortcuts to English QWERTY and Zhuyin."
    }
}
