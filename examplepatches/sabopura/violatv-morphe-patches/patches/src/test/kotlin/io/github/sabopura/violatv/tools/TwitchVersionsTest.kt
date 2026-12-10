package io.github.sabopura.violatv.tools

import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.TwitchVersion
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.supportedTwitch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TwitchVersionsTest {
    private fun parts(version: String) = version.split('.').map(String::toInt)

    @Test
    fun theNewestAndTheOneBeforeAreDeclaredNewestFirst() {
        assertTrue(supportedTwitch.size >= 2, "the newest Twitch and the one before")
        val sorted = supportedTwitch.sortedWith { a, b ->
            parts(b.version).zip(parts(a.version)).map { (x, y) -> x.compareTo(y) }.firstOrNull { it != 0 } ?: 0
        }
        assertEquals(sorted.map { it.version }, supportedTwitch.map { it.version })
        assertEquals(supportedTwitch.map { it.version }.distinct(), supportedTwitch.map { it.version })
    }

    @Test
    fun everyFeatureWorksOnTheNewest() {
        assertEquals(listOf(), supportedTwitch.first().leftOut)
        assertNull(supportedTwitch.first().description)
    }

    @Test
    fun morpheManagerOffersTheSameVersionsWithWhatTheyGoWithout() {
        assertEquals(supportedTwitch.map { it.version }, TWITCH.targets.map { it.version })
        assertEquals(supportedTwitch.map { it.description }, TWITCH.targets.map { it.description })
        assertTrue(TWITCH.targets.none { it.isExperimental }, "Manager hides experimental versions from most viewers")
    }

    @Test
    fun anOlderVersionNamesWhatItGoesWithoutButNotThePlumbing() {
        val older = TwitchVersion("1.0.0", listOf(Registry.drops, Registry.messageMenu, Registry.gestures))
        assertTrue(Registry.messageMenu.internal)
        assertEquals(
            "Works without: ${Registry.drops.title.en}, ${Registry.gestures.title.en}. Every feature works on ${supportedTwitch.first().version}.",
            older.description,
        )
    }

    @Test
    fun theGateReadsEachVersionAndTheIdsItLeavesOut() {
        val json = versionsJson()
        assertTrue(json.startsWith("[{\"version\":\"${supportedTwitch.first().version}\",\"leftOut\":[]}"), json)
        for (version in supportedTwitch) {
            assertTrue(json.contains("{\"version\":\"${version.version}\",\"leftOut\":[" + version.leftOut.joinToString(",") { "\"${it.id}\"" } + "]}"), json)
        }
    }
}
