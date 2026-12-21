import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class InstagramChangelogTest {
    // Tests run in buildSrc/.
    private val root = File("..")
    private val apps = File(root, ".github/scripts/apps.json")
    private val otherApps = releaseApps(apps.readText()).values - "Instagram"

    private fun bullet(scope: String?, text: String, hash: String = "0123456789abcdef0123456789abcdef01234567"): String {
        val label = if (scope == null) "" else "**$scope:** "
        return "* $label$text ([${hash.take(7)}](https://github.com/southstar21dev/southstar21-patches/commit/$hash))"
    }

    @Test
    fun appsComeFromTheSharedList() {
        val all = releaseApps(apps.readText())
        assertEquals("Instagram", all["instagram"])
        assertEquals("YouTube Music", all["youtubemusic"])
        assertEquals(all.values.toSet() - "Instagram", otherApps.toSet())
    }

    @Test
    fun keepsInstagramAndDropsOtherApps() {
        val changelog = listOf(
            "## [1.7.4-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.3...v1.7.4-dev.1) (2026-12-11)",
            "",
            "### 🐛 Bug Fixes",
            "",
            bullet("YouTube Music - Liquid Glass", "Patch alongside Morphe Patches' Navigation bar"),
            bullet("youtube music - player tweaks", "Lower case is still YouTube Music"),
            bullet("YouTube Music", "A bare app scope"),
            bullet("Spotify - Player", "An app that's gone"),
            bullet("Instagram - Liquid Glass", "Keep the bar sharp"),
            bullet("Instagram", "A shared fix"),
            bullet("YouTube Musicals", "Not an app, so kept"),
            bullet(null, "No scope at all"),
            "",
            "### ✨ New Features",
            "",
            bullet("YouTube Music - Compatibility", "Only another app's, so the section goes"),
            "",
            "### 🔧 Improvements",
            "",
            bullet("Mascot", "An old scope, from before scopes named their app") + ", closes [#12](https://example.com/12)",
            "",
            "## [1.7.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.2...v1.7.3) (2026-12-06)",
            "",
            "### 🐛 Bug Fixes",
            "",
            bullet("YouTube Music - Player tweaks", "A release with only another app's changes is left out"),
            "",
        ).joinToString("\n")
        assertEquals(
            """
            # 1.7.4-dev.1 2026-12-11
            = fix
            - Liquid Glass: Keep the bar sharp
            - A shared fix
            - YouTube Musicals: Not an app, so kept
            - No scope at all
            = better
            - Mascot: An old scope, from before scopes named their app

            """.trimIndent(),
            instagramChangelog(changelog, otherApps),
        )
    }

    @Test
    fun linksInTheTextKeepOnlyTheirWords() {
        val changelog = listOf(
            "# [1.6.0](https://example.com) (2026-11-30)",
            "### Features",
            "* **Instagram - Look:** Pick a [preset](https://example.com/presets) ([#48](https://example.com/48)) " +
                "([abcdef1](https://github.com/southstar21dev/southstar21-patches/commit/abcdef1234))",
        ).joinToString("\n")
        assertEquals("# 1.6.0 2026-11-30\n= new\n- Look: Pick a preset (#48)\n", instagramChangelog(changelog, otherApps))
    }

    /** The release notes put a contributor's handle before the commit link, so it stays here. */
    @Test
    fun keepsTheContributorsHandle() {
        val changelog = listOf(
            "## [1.8.0](https://example.com) (2026-12-11)",
            "### ✨ New Features",
            bullet("Instagram", "add Edge only option for the edge blur by [@someone](https://github.com/someone)"),
        ).joinToString("\n")
        assertEquals(
            "# 1.8.0 2026-12-11\n= new\n- add Edge only option for the edge blur by @someone\n",
            instagramChangelog(changelog, otherApps),
        )
    }

    /** The real CHANGELOG.md: every release that has Instagram lines, and no other app's lines. */
    @Test
    fun realChangelogHasNoOtherApps() {
        val changelog = File(root, "CHANGELOG.md").readText()
        val out = instagramChangelog(changelog, otherApps)
        assertTrue(out.startsWith("# "))
        val items = out.lines().filter { it.startsWith("- ") }
        assertTrue(items.isNotEmpty())
        for (item in items) {
            for (app in otherApps + "Instagram") {
                assertFalse(item, item.startsWith("- $app:", ignoreCase = true))
                assertFalse(item, item.startsWith("- $app - ", ignoreCase = true))
            }
            assertFalse(item, item.contains("](") || item.contains("**"))
        }
    }
}
