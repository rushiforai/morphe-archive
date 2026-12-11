/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.layout.clutter.hideClutterPatch
import app.morphe.patches.reddit.layout.clutter.resolveHideClutterTargets
import app.morphe.patches.reddit.layout.navigation.hideNavigationButtonsPatch
import app.morphe.patches.reddit.layout.navigation.resolveHideNavigationTargets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ClutterPatchesTest {
    @Test
    fun `clutter patches are enabled by default and fail loudly on missing targets`() {
        assertEquals("Hide navigation clutter", hideNavigationButtonsPatch.name)
        assertTrue(hideNavigationButtonsPatch.default)

        assertEquals("Hide UI clutter", hideClutterPatch.name)
        assertTrue(hideClutterPatch.default)

        assertFailsWith<PatchException> { resolveHideNavigationTargets(emptyList()) }
        assertFailsWith<PatchException> { resolveHideClutterTargets(emptyList()) }
    }
}
