// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/HideUiClutterPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for consolidated HideUiClutterPatch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HideUiClutterPatchTest {
    @Test
    fun `patch metadata, category, dependencies, and consolidated boolean options are configured properly`() {
        assertEquals("Hide UI clutter & prompts", hideUiClutterPatch.name)
        assertEquals(Constants.CATEGORY_APPEARANCE, hideUiClutterPatch.category)
        assertTrue(hideUiClutterPatch.default)
        assertEquals(1, hideUiClutterPatch.compatibility?.size)
        assertEquals("com.locket.Locket", hideUiClutterPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in hideUiClutterPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in hideUiClutterPatch.dependencies)
        assertEquals(
            setOf("hideUpgradePrompts", "hideRollcallBanners", "hideHistoryFriendCard"),
            hideUiClutterPatch.options.keys,
        )
        assertEquals(true, hideUiClutterPatch.options["hideUpgradePrompts"]?.default)
        assertEquals(true, hideUiClutterPatch.options["hideRollcallBanners"]?.default)
        assertEquals(true, hideUiClutterPatch.options["hideHistoryFriendCard"]?.default)
    }
}
