/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patches.reddit.ad.hideAdsPatch
import app.morphe.patches.reddit.layout.clutter.hideClutterPatch
import app.morphe.patches.reddit.layout.density.compactFeedDensityPatch
import app.morphe.patches.reddit.layout.filter.mainFeedSubredditFilterPatch
import app.morphe.patches.reddit.layout.media.disableAutoplayPatch
import app.morphe.patches.reddit.layout.navigation.disableAutoRefreshPatch
import app.morphe.patches.reddit.layout.navigation.hideNavigationButtonsPatch
import app.morphe.patches.reddit.layout.navigation.rAllSidebarPatch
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
        mainFeedSubredditFilterPatch,
        rAllSidebarPatch,
    )

    @Test
    fun `r_all patches are the only ones without a category, so Morphe Manager lists them first`() {
        // Manager shows uncategorized patches first, then each category in alphabetical order.
        for (patch in allUserPatches) {
            val isRAll = patch.name!!.contains("r/all")
            assertEquals(
                isRAll,
                patch.category == null,
                "Patch '${patch.name}' must ${if (isRAll) "have no" else "have a"} category",
            )
        }
    }

    @Test
    fun `all user-facing patches have unique names, non-blank descriptions, and target Reddit 2026_49_0 to 2026_51_0`() {
        val names = allUserPatches.map { requireNotNull(it.name) { "User-facing patch missing name" } }
        assertEquals(names.distinct().size, names.size, "Duplicate patch names found: $names")

        for (patch in allUserPatches) {
            assertTrue(!patch.description.isNullOrBlank(), "Patch '${patch.name}' must have a description")
            val compat = patch.compatibility?.singleOrNull { it.packageName == "com.reddit.frontpage" }
            assertNotNull(compat, "Patch '${patch.name}' must declare compatibility with com.reddit.frontpage")
            for (version in listOf("2026.49.0", "2026.50.0", "2026.51.0")) {
                assertTrue(
                    compat.targets.any { it.version == version && it.minSdk == 32 },
                    "Patch '${patch.name}' must target Reddit $version with minSdk = 32",
                )
            }
            for (target in compat.targets) {
                assertEquals(
                    target.version == "2026.51.0",
                    target.isExperimental,
                    "Patch '${patch.name}' must mark only 2026.51.0 experimental, so Manager recommends 2026.50.0",
                )
                // Every build of each version is supported; a pinned build code would also break Morphe's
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
