/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.misc.settings.FRONTPAGE_APPLICATION
import app.morphe.patches.reddit.misc.settings.crashLogPatch
import app.morphe.patches.reddit.misc.settings.morpheSettingsPatch
import app.morphe.patches.reddit.misc.settings.resolveApplicationOnCreate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SettingsPatchesTest {
    @Test
    fun `settings and crash log patches are enabled by default and fail loudly on missing Application`() {
        assertEquals("Log exceptions", crashLogPatch.name)
        assertTrue(crashLogPatch.default)

        assertEquals("Morphe settings", morpheSettingsPatch.name)
        assertTrue(morpheSettingsPatch.default)

        assertFailsWith<PatchException> { resolveApplicationOnCreate(emptyList()) }
    }

    @Test
    fun `application onCreate resolves uniquely in real Reddit 2026_49_0 APKM`() {
        val stockClasses = RedditApkmTestFixture.loadStockClasses()
        val onCreate = resolveApplicationOnCreate(stockClasses)
        assertEquals(FRONTPAGE_APPLICATION, onCreate.definingClass)
        assertEquals("onCreate", onCreate.name)
    }
}
