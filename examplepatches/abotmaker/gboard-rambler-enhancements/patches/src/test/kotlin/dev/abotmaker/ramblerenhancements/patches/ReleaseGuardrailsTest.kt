package dev.abotmaker.ramblerenhancements.patches

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ReleaseGuardrailsTest {
    private val modernCutoffVersion = "4.0.1-dev.3"
    private val versionHeaderRegex = Regex("""^## \[([^]]+)]""")
    private val nestedBulletRegex = Regex("""^\s{2,}[-*]\s+""")
    private val numberedListRegex = Regex("""^\s*\d+\.\s+""")
    private val topBulletRegex = Regex("""^\*\s+""")
    // Morphe only needs an "<App> - " prefix from sources that patch several apps. This one patches only Gboard.
    private val morpheBulletRegex = Regex("""^\*\s+\*\*[^*]+:\*\*\s+\S+""")
    private val mentionRegex = Regex("""(?:^|[\s(])@[A-Za-z0-9_-]+""")

    @Test
    fun modernChangelogSectionsUseValidMorpheFormatAndPreReleaseBackupWarning() {
        val changelog = listOf(File("CHANGELOG.md"), File("../CHANGELOG.md"))
            .firstOrNull { it.isFile }
        assertTrue("Could not locate CHANGELOG.md", changelog != null)

        val content = changelog!!.readText()
        val sections = content.split(Regex("""(?m)(?=^## \[)"""))
            .filter { it.startsWith("## [") }
        assertTrue("CHANGELOG.md must contain release sections", sections.isNotEmpty())

        var checkedCount = 0
        for (section in sections) {
            val lines = section.lines()
            val header = lines.first()
            val version = versionHeaderRegex.find(header)?.groupValues?.get(1)
                ?: error("Malformed changelog header: $header")

            checkedCount++
            lines.forEachIndexed { idx, line ->
                assertTrue(
                    "Nested bullet in [$version] (line ${idx + 1}) will be dropped by Morphe: $line",
                    !nestedBulletRegex.containsMatchIn(line),
                )
                assertTrue(
                    "Numbered list in [$version] (line ${idx + 1}) will be dropped by Morphe: $line",
                    !numberedListRegex.containsMatchIn(line),
                )
                if (topBulletRegex.containsMatchIn(line)) {
                    assertTrue(
                        "Bullet in [$version] must use '* **<Topic>:** ...' format: $line",
                        morpheBulletRegex.containsMatchIn(line),
                    )
                    assertTrue(
                        "Bullet in [$version] should link issue numbers, not @usernames: $line",
                        !mentionRegex.containsMatchIn(line),
                    )
                }
            }

            if (version.contains("-dev.") || version.contains("-beta.") || version.contains("-rc.")) {
                assertTrue(
                    "Pre-release [$version] changelog must remind users to save a backup first",
                    section.contains("backup", ignoreCase = true),
                )
            }

            if (version == modernCutoffVersion) {
                break
            }
        }
        assertTrue("Expected at least 1 modern changelog section checked", checkedCount >= 1)
    }
}
