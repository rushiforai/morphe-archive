/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patches.reddit.ad.hideAdsPatch
import app.morphe.patches.reddit.layout.clutter.hideClutterPatch
import app.morphe.patches.reddit.layout.density.compactFeedDensityPatch
import app.morphe.patches.reddit.layout.media.disableAutoplayPatch
import app.morphe.patches.reddit.layout.navigation.disableAutoRefreshPatch
import app.morphe.patches.reddit.layout.navigation.hideNavigationButtonsPatch
import app.morphe.patches.reddit.layout.navigation.restoreRAllPatch
import app.morphe.patches.reddit.misc.changeAppNamePatch
import app.morphe.patches.reddit.misc.incognito.persistentIncognitoPatch
import app.morphe.patches.reddit.misc.incognito.quickIncognitoTogglePatch
import app.morphe.patches.reddit.misc.settings.crashLogPatch
import app.morphe.patches.reddit.misc.settings.morpheSettingsPatch
import app.morphe.patches.reddit.misc.tracking.disableTelemetryPatch
import app.morphe.patches.reddit.misc.tracking.sanitizeShareLinksPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Enforces repository-wide patch bundle invariants across all user-facing patches.
 */
class PatchBundleContractTest {
    private val allUserPatches = listOf(
        changeAppNamePatch,
        hideAdsPatch,
        sanitizeShareLinksPatch,
        disableTelemetryPatch,
        persistentIncognitoPatch,
        quickIncognitoTogglePatch,
        hideNavigationButtonsPatch,
        hideClutterPatch,
        restoreRAllPatch,
        crashLogPatch,
        morpheSettingsPatch,
        disableAutoplayPatch,
        compactFeedDensityPatch,
        disableAutoRefreshPatch,
    )

    @Test
    fun `all user-facing patches have unique names, non-blank descriptions, and target Reddit 2026_49_0`() {
        val names = allUserPatches.map { requireNotNull(it.name) { "User-facing patch missing name" } }
        assertEquals(names.distinct().size, names.size, "Duplicate patch names found: $names")

        for (patch in allUserPatches) {
            assertTrue(!patch.description.isNullOrBlank(), "Patch '${patch.name}' must have a description")
            val compat = patch.compatibility?.singleOrNull { it.packageName == "com.reddit.frontpage" }
            assertNotNull(compat, "Patch '${patch.name}' must declare compatibility with com.reddit.frontpage")
            assertTrue(
                compat.targets.any { it.version == "2026.49.0" && it.minSdk == 32 },
                "Patch '${patch.name}' must target Reddit 2026.49.0 with minSdk = 32",
            )
            for (target in compat.targets) {
                // Both 2026.49.0 builds are supported; a pinned build code would also break Morphe's
                // "Help me find it" download lookup.
                assertEquals(null, target.versionCodes, "Patch '${patch.name}' must not pin a Reddit build code")
            }
        }
    }

    @Test
    fun `change app name remains opt-in with side-by-side options`() {
        assertFalse(changeAppNamePatch.default)
        assertNotNull(changeAppNamePatch.options["app-name"])
        assertNotNull(changeAppNamePatch.options["package-name"])
    }
}
