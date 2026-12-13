/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.layout.density.compactFeedDensityPatch
import app.morphe.patches.reddit.layout.density.resolveListingViewModeToEnum
import app.morphe.patches.reddit.layout.filter.mainFeedSubredditFilterPatch
import app.morphe.patches.reddit.layout.filter.resolveListingConstructor
import app.morphe.patches.reddit.layout.media.disableAutoplayPatch
import app.morphe.patches.reddit.layout.media.resolveDisableAutoplayTargets
import app.morphe.patches.reddit.layout.navigation.disableAutoRefreshPatch
import app.morphe.patches.reddit.layout.navigation.resolveDisableAutoRefreshTargets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FeedPatchesTest {
    @Test
    fun `feed and media patches are enabled by default and fail loudly on missing targets`() {
        assertEquals("Disable video autoplay", disableAutoplayPatch.name)
        assertTrue(disableAutoplayPatch.default)

        assertEquals("Compact feed density", compactFeedDensityPatch.name)
        assertTrue(compactFeedDensityPatch.default)
        assertNotNull(compactFeedDensityPatch.options["feed-density"])

        assertEquals("Disable auto-refresh and back-to-exit refresh", disableAutoRefreshPatch.name)
        assertFalse(disableAutoRefreshPatch.default)

        assertFailsWith<PatchException> { resolveDisableAutoplayTargets(emptyList()) }
        assertFailsWith<PatchException> { resolveListingViewModeToEnum(emptyList()) }
        assertFailsWith<PatchException> { resolveDisableAutoRefreshTargets(emptyList()) }

        assertEquals("Filter subreddits in Home and Popular", mainFeedSubredditFilterPatch.name)
        assertTrue(mainFeedSubredditFilterPatch.default)
        assertFailsWith<PatchException> { resolveListingConstructor(emptyList()) }
    }

    @Test
    fun `listing constructor resolves in the real APK`() {
        val ctor = resolveListingConstructor(RedditApkmTestFixture.loadStockClasses())
        assertEquals("<init>", ctor.name)
    }
}
