package app.sledgesune.extension.pixiv

import app.sledgesune.extension.pixiv.DiscoveryFeedPatch.HomeTabs
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTabsTest {
    @Test
    fun discoveryIsSecondAndPixivKeepsItsOwnNumbers() {
        assertEquals(listOf(0, -1, 1, 2, 3), (0..4).map(HomeTabs::toPixiv))
        (0..3).forEach { assertEquals(it, HomeTabs.toPixiv(HomeTabs.toShown(it))) }
        // Twice: pixiv names the tabs again whenever the home screen is rebuilt.
        repeat(2) {
            assertEquals(
                listOf("Home", "Discovery", "Illust", "Manga", "Novel"),
                listOf("Home", "Illust", "Manga", "Novel", "").mapIndexed(HomeTabs::name),
            )
        }
    }
}
