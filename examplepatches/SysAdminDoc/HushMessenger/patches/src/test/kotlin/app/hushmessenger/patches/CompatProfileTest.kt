package app.hushmessenger.patches

import app.hushmessenger.patches.coexist.expectedDexSitesFor
import app.hushmessenger.patches.controls.BASE_PROFILE
import app.hushmessenger.patches.controls.ControlProfile
import app.hushmessenger.patches.controls.PROFILE_348119478
import app.hushmessenger.patches.controls.PROFILE_348119500
import app.hushmessenger.patches.controls.controlProfileFor
import app.hushmessenger.tools.CompatTool
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createDirectories
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.readLines
import kotlin.io.path.readText
import kotlin.io.path.writeLines
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.jupiter.api.io.TempDir

/**
 * scripts/profiles records each build CompatTool checked. The Kotlin tables must say the
 * same, and CompatTool must turn a record back into the Kotlin that's in the source.
 */
class CompatProfileTest {
    private val profiles = Path.of("../scripts/profiles")

    private fun record(code: Int) = profiles.resolve("$code.txt").readLines().filter { it.isNotBlank() && !it.startsWith("#") }

    private fun controlLines(code: Int) = record(code).filter { it.substringBefore(' ') !in setOf("version", "code", "sha256", "dexSite") }

    /** A profile as the record writes it: hooks sorted by control and method, then the other values in constructor order. */
    private fun ControlProfile.lines() = hooks.toSortedMap().flatMap { (key, ids) -> ids.sorted().map { "hook $key $it" } } + listOf(
        "pluginSentinel $pluginSentinel",
        "preferenceGetter $preferenceGetter",
        "peopleKey $peopleKey",
        "peopleFlagCheck $peopleFlagCheck",
        "subtabsSupplier $subtabsSupplier",
        "browserPreferenceKey $browserPreferenceKey",
        "browserPreferenceIndex $browserPreferenceIndex",
        "bubbleCapabilityGetter $bubbleCapabilityGetter",
        "bubbleRolloutGetter $bubbleRolloutGetter",
        "nativeBubbleRoutes $nativeBubbleRoutes",
        "nativeCommunityInbox $nativeCommunityInbox",
    )

    private fun source(file: String) =
        Path.of("src/main/kotlin/app/hushmessenger/patches/$file").readText().replace("\r\n", "\n")

    /** Runs one CompatTool command in this JVM: its exit code and what it printed. */
    private fun compatTool(vararg args: String): Pair<Int, String> {
        val lines = mutableListOf<String>()
        val exit = CompatTool.run(args.toList(), { lines += it }, { lines += it })
        return exit to lines.joinToString("\n", postfix = "\n")
    }

    /** A copy of [codes]' records in [dir]/scripts/profiles, a repository root with no patch sources, so every block prints. */
    private fun recordsIn(dir: Path, vararg codes: Int): Path {
        val records = dir.resolve("scripts/profiles").createDirectories()
        for (code in codes) Files.copy(profiles.resolve("$code.txt"), records.resolve("$code.txt"))
        return records
    }

    @Test fun everyRecordedBuildMatchesTheKotlinTables() {
        assertEquals(
            MessengerTarget.VERSION_CODES.sorted(),
            profiles.listDirectoryEntries("*.txt").map { it.nameWithoutExtension.toInt() }.sorted(),
        )
        for ((version, codes) in MessengerTarget.VERSIONS) for (code in codes) {
            assertEquals(listOf("version $version", "code $code"), record(code).take(2), "$code")
            assertEquals(controlProfileFor("$code").lines(), controlLines(code), "$code")
            assertEquals(
                expectedDexSitesFor("$code").toSortedMap().map { (site, name) -> "dexSite $site $name" },
                record(code).filter { it.startsWith("dexSite ") },
                "$code",
            )
        }
    }

    @Test fun record348119500GeneratesItsProfileAndSitesExactlyAsInTheSource(@TempDir dir: Path) =
        assertRecordGeneratesTheSource(348119500, PROFILE_348119500, dir)

    @Test fun record348119478GeneratesItsProfileAndSitesExactlyAsInTheSource(@TempDir dir: Path) =
        assertRecordGeneratesTheSource(348119478, PROFILE_348119478, dir)

    private fun assertRecordGeneratesTheSource(code: Int, profile: ControlProfile, dir: Path) {
        assertSame(profile, controlProfileFor("$code"))
        // A root that knows only this record and has no patch sources prints the blocks.
        val (exit, output) = compatTool("kotlin", recordsIn(dir, code).resolve("$code.txt").toString(), dir.toString())
        assertEquals(0, exit, output)
        val blocks = output.split("\n\n").filter { it.startsWith("internal val ") }.map { it.trimEnd() + "\n" }
        assertEquals(2, blocks.size, output)
        assertTrue(blocks[0].startsWith("internal val PROFILE_$code = ControlProfile("), blocks[0])
        assertContains(source("controls/ControlProfiles.kt"), blocks[0])
        assertTrue(blocks[1].startsWith("internal val expectedDexSites$code = mapOf("), blocks[1])
        assertContains(source("coexist/InstallBesideMetaAppsPatch.kt"), blocks[1])
    }

    @Test fun readmeListsEveryRecordedBuildWithItsChecksum() {
        val readme = Path.of("../README.md").readText().replace("\r\n", "\n")
        for (code in MessengerTarget.VERSION_CODES) {
            val sha = record(code).single { it.startsWith("sha256 ") }.substringAfter(' ')
            assertContains(readme, "\n$code  $sha\n")
            assertContains(readme, "`$code`")
        }
    }

    @Test fun aRecordLikeAnotherBuildsReusesItsProfileAndSites(@TempDir dir: Path) {
        assertEquals(BASE_PROFILE.lines(), controlLines(348119500))
        val twin = recordsIn(dir, 348119500).resolve("348119502.txt")
        twin.writeLines(record(348119500).map { if (it == "code 348119500") "code 348119502" else it })
        val (exit, output) = compatTool("kotlin", twin.toString(), dir.toString())
        assertEquals(0, exit, output)
        assertFalse("internal val" in output, output)
        assertContains(output, "the controls match build 348119500.")
        assertContains(output, "the permission loads match build 348119500.")
    }

    @Test fun aRecordWithUnresolvedControlsListsThemAndGeneratesNothing(@TempDir dir: Path) {
        val broken = dir.resolve("346999999.txt")
        broken.writeLines(profiles.resolve("348119500.txt").readLines()
            .filterNot { it.startsWith("hook ai_fab ") || it.startsWith("browserPreferenceIndex ") }
            .map { if (it == "code 348119500") "code 346999999" else it } + "hook people LX/Extra;->A00()Z")
        val (exit, output) = compatTool("kotlin", broken.toString(), "..")
        assertEquals(1, exit, output)
        assertContains(output, "No profile generated. These controls did not resolve:")
        assertContains(output, "ai_fab: expected 1 hooks, found 0")
        assertContains(output, "people: expected 2 hooks, found 3")
        assertContains(output, "browser: browserPreferenceIndex not found")
        assertFalse("internal val" in output, output)
    }

    @Test fun anApkWhoseControlsDontResolveListsThemAndWritesNoRecord(@TempDir dir: Path) {
        val apk = dir.resolve("changed.apk")
        ZipOutputStream(Files.newOutputStream(apk)).use { it.putNextEntry(ZipEntry("resources.arsc")); it.closeEntry() }
        val saved = dir.resolve("saved").createDirectories()
        val (exit, output) = compatTool("report", apk.toString(), "..", "--save", saved.toString())
        assertEquals(1, exit, output)
        assertContains(output, "PROFILE: not written. These controls did not resolve:")
        for (key in listOf("ai_fab", "stories", "menu_settings")) assertContains(output, "       $key: expected")
        assertContains(output, "Install beside Meta apps: expected 3 permission loads, found 0")
        // Each check is named after the patch it stands for.
        assertContains(output, "[FAIL] Clone install under another package name\n       no clone sites\n")
        assertEquals(emptyList(), saved.listDirectoryEntries())
    }

    @Test fun saveRefusesAnApkWhoseSignerIsntProvenStock(@TempDir dir: Path) {
        val apk = dir.resolve("unsigned.apk")
        ZipOutputStream(Files.newOutputStream(apk)).use { it.putNextEntry(ZipEntry("resources.arsc")); it.closeEntry() }
        val saved = dir.resolve("saved").createDirectories()
        val (exit, output) = compatTool("report", apk.toString(), "..", "--save", saved.toString())
        assertEquals(1, exit, output)
        assertContains(output, "[FAIL] Signer: apksigner couldn't read it, and --save records only an APK signed by Facebook or Meta")
        assertEquals(emptyList(), saved.listDirectoryEntries())
        // Without --save the report only reads the APK, so the signer stays a warning there.
        val (_, report) = compatTool("report", apk.toString(), "..")
        assertFalse("[FAIL] Signer" in report, report)
    }

    @Test fun aTruncatedApkIsNamedInOneLineAndExitsTwo(@TempDir dir: Path) {
        val apk = dir.resolve("truncated.apk")
        Files.write(apk, byteArrayOf(0x50, 0x4b, 0x03, 0x04, 0x14, 0x00, 0x00, 0x00))
        val (exit, output) = compatTool("report", apk.toString(), "..")
        assertEquals(2, exit, output)
        assertContains(output, "$apk: isn't a readable APK")
        assertFalse("\tat " in output || "Exception in thread" in output, output)
    }

    @Test fun aMalformedRecordIsNamedInOneLineAndExitsTwo(@TempDir dir: Path) {
        val record = recordsIn(dir).resolve("348119500.txt")
        record.writeLines(profiles.resolve("348119500.txt").readLines() + "hook people")
        val apk = dir.resolve("any.apk")
        ZipOutputStream(Files.newOutputStream(apk)).use { it.putNextEntry(ZipEntry("resources.arsc")); it.closeEntry() }
        val (exit, output) = compatTool("report", apk.toString(), dir.toString())
        assertEquals(2, exit, output)
        assertContains(output, "$record: malformed line hook people")
        assertFalse("\tat " in output || "Exception in thread" in output, output)
    }

    @Test fun aMalformedRecordIsNamedInOneLineAndRefusedForItsKotlin(@TempDir dir: Path) {
        val record = recordsIn(dir).resolve("348119500.txt")
        record.writeLines(profiles.resolve("348119500.txt").readLines() + "hook people")
        val (exit, output) = compatTool("kotlin", record.toString(), dir.toString())
        assertEquals(2, exit, output)
        assertEquals("$record: malformed line hook people\n", output)
    }

    @Test fun anUnknownCommandPrintsTheUsageAndExitsTwo() {
        val (exit, output) = compatTool("--kotlin")
        assertEquals(2, exit, output)
        assertContains(output, "Usage: CompatTool record-control <control>")
    }
}
