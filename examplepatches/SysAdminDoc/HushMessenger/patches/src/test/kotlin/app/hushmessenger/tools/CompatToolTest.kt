package app.hushmessenger.tools

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.controls.BASE_PROFILE
import app.hushmessenger.patches.controls.ControlProfile
import app.hushmessenger.patches.controls.controlHooks
import app.hushmessenger.patches.controls.findControls
import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.patches.stockControls
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.io.TempDir

/** CompatTool writes the build records and ControlProfiles.kt's profiles from what the patches' own finders resolve. */
class CompatToolTest {
    private val root = Path.of("..").toAbsolutePath().normalize()
    private val profiles = root.resolve("scripts/profiles")
    private val controlProfiles = "patches/src/main/kotlin/app/hushmessenger/patches/controls/ControlProfiles.kt"

    private fun Path.text() = readText().replace("\r\n", "\n")

    /** A repository with only the records and ControlProfiles.kt, for record-control to write into. */
    private fun copyRepository(dir: Path) {
        val records = dir.resolve("scripts/profiles").createDirectories()
        for (file in profiles.listDirectoryEntries("*.txt")) records.resolve(file.fileName).writeText(file.text())
        dir.resolve(controlProfiles).parent.createDirectories()
        dir.resolve(controlProfiles).writeText(root.resolve(controlProfiles).text())
    }

    /** Stand-ins for the stock APKs, by each record's SHA-256, and a search that answers with [hooks] of each build. */
    private fun stock(hooks: (String) -> Map<String, Set<String>>): Pair<Map<String, File>, (File, String) -> Discovery> {
        val apks = records(profiles).values.associate { (_, build) -> build.sha256 to File("${build.code}.apk") }
        return apks to { _, code -> Discovery(hooks(code), emptyMap(), emptyMap(), emptyMap()) }
    }

    private fun recorded(code: String) = BuildRecord.read(profiles.resolve("$code.txt")).hooks

    /**
     * release.ps1 runs CompatTool on the classpath `:patches:compatToolClasspath` prints: the tool and the patch classes
     * whose finders it runs, without the tests.
     */
    @Test fun compatToolsClasspathHoldsTheToolAndThePatchesButNoTestClasses() {
        val entries = requireNotNull(System.getProperty("hush.compatToolClasspath")) { "run this through :patches:test" }
            .split(File.pathSeparator).map { File(it).canonicalFile }
        fun home(type: Class<*>) = File(type.protectionDomain.codeSource.location.toURI()).canonicalFile
        assertContains(entries, home(CompatTool::class.java))
        assertContains(entries, home(ControlProfile::class.java))
        val testOutput = Regex(".*/build/(classes/[^/]+|resources)/test")
        assertEquals(emptyList(), entries.filter { testOutput.matches(it.invariantSeparatorsPath) })
    }

    @Test fun everyRecordReadsBackAsItsOwnText() {
        for (file in profiles.listDirectoryEntries("*.txt")) assertEquals(file.text(), BuildRecord.read(file).text(), file.name)
    }

    /**
     * The report and record hold a build to the other recorded builds' hook counts, so each recorded build must pass
     * that check against the rest: Keep the old icons' 14 or 15 hooks differ between 591's mappings (#386).
     */
    @Test fun everyRecordedBuildResolvesAgainstTheOtherRecords() {
        val builds = records(profiles).values.map { it.second }
        for (build in builds) assertEquals(emptyList(), unresolved(build, builds.filter { it.code != build.code }), build.code)
    }

    @Test fun aHookAControlPatchDeclaresIsSearchedBeforeAnyProfileRecordsIt() {
        controlHooks["unrecorded_control"] = setOf("unrecorded_hook")
        try {
            val found = findControls(emptyList())
            assertEquals(BASE_PROFILE.hooks.keys + "unrecorded_hook", found.keys)
            assertEquals(emptyList(), found.getValue("unrecorded_hook"))
        } finally {
            controlHooks.remove("unrecorded_control")
        }
    }

    @Test fun recordingAControlNoRecordHasYetWritesTheRecordsAndProfilesAsCommitted(@TempDir dir: Path) {
        copyRepository(dir)
        // The ad banner gate as a new control: no record or profile holds it, the way a new hook starts out.
        val key = "ad_context_banner"
        val stripped = records(dir.resolve("scripts/profiles"))
        for ((_, entry) in stripped) {
            entry.second.hooks.remove(key)
            entry.first.writeText(entry.second.text())
        }
        val kotlin = dir.resolve(controlProfiles).text()
        val families = Regex("(?m)^\\s*\\d+ to PROFILE_(\\d+),$").findAll(kotlin).map { it.groupValues[1] }.toSortedSet()
        dir.resolve(controlProfiles).writeText(replaceProfiles(kotlin, families.associateWith { kotlinProfile(stripped.getValue(it).second) }) {}!!)
        assertTrue("\"$key\" to setOf(" !in dir.resolve(controlProfiles).text())

        val (apks, search) = stock { code -> mapOf(key to recorded(code).getValue(key)) }
        val lines = mutableListOf<String>()
        assertEquals(0, recordControl(listOf(key), apks, dir, { lines += it }, { lines += it }, search), lines.joinToString("\n"))
        assertContains(lines, "348119500: ${recorded("348119500").getValue(key).single()}")
        assertEquals(root.resolve(controlProfiles).text(), dir.resolve(controlProfiles).text())
        for (file in profiles.listDirectoryEntries("*.txt")) assertEquals(file.text(), dir.resolve("scripts/profiles/${file.fileName}").text(), file.name)
    }

    @Test fun aControlWhoseBuildsOfOneProfileDisagreeWritesNothing(@TempDir dir: Path) {
        copyRepository(dir)
        val (apks, search) = stock { code ->
            mapOf("ad_events" to recorded(code).getValue("ad_events"),
                "ad_context_banner" to if (code == "348119513") setOf("LX/Other;->A00()Z") else recorded(code).getValue("ad_context_banner"))
        }
        val lines = mutableListOf<String>()
        assertEquals(1, recordControl(listOf("ad_events", "ad_context_banner"), apks, dir, { lines += it }, { lines += it }, search))
        assertContains(lines, "Nothing written:")
        assertTrue(lines.any { "PROFILE_348119480 serves " in it && "which don't resolve to the same ad_context_banner methods" in it }, lines.joinToString("\n"))
        assertEquals(root.resolve(controlProfiles).text(), dir.resolve(controlProfiles).text())
        for (file in profiles.listDirectoryEntries("*.txt")) assertEquals(file.text(), dir.resolve("scripts/profiles/${file.fileName}").text(), file.name)
    }

    @Test fun aBuildThatFindsNothingOrRefusesItsHookWritesNothing(@TempDir dir: Path) {
        copyRepository(dir)
        val apks = records(profiles).values.associate { (_, build) -> build.sha256 to File("${build.code}.apk") }
        val lines = mutableListOf<String>()
        val refusing = { _: File, code: String ->
            val banner = recorded(code).getValue("ad_context_banner")
            if (code == "348119500") Discovery(emptyMap(), emptyMap(), emptyMap(), mapOf("ad_context_banner" to banner))
            else Discovery(mapOf("ad_context_banner" to banner), emptyMap(), emptyMap(), emptyMap())
        }
        assertEquals(1, recordControl(listOf("ad_context_banner"), apks, dir, { lines += it }, { lines += it }, refusing))
        assertContains(lines, "348119500: nothing found (found ${recorded("348119500").getValue("ad_context_banner").single()}, but validateHook refuses it)")
        assertContains(lines, "       348119500 has no ad_context_banner hook")
        assertEquals(root.resolve(controlProfiles).text(), dir.resolve(controlProfiles).text())
    }

    @Test fun aKeyNoControlDeclaresIsRefusedBeforeAnySearch(@TempDir dir: Path) {
        copyRepository(dir)
        val errors = mutableListOf<String>()
        val (apks, _) = stock { emptyMap() }
        assertEquals(2, recordControl(listOf("no_such_control"), apks, dir, {}, { errors += it }) { _, _ -> error("searched") })
        assertContains(errors.single(), "no_such_control isn't a control.")
    }

    @Test fun recordingNeedsEveryRecordedBuildsApk(@TempDir dir: Path) {
        copyRepository(dir)
        val errors = mutableListOf<String>()
        val apks = records(profiles).values.filter { it.second.code != "348119494" }.associate { (_, build) -> build.sha256 to File("${build.code}.apk") }
        assertEquals(2, recordControl(listOf("ad_events"), apks, dir, {}, { errors += it }) { _, _ -> error("searched") })
        assertEquals("No stock APK has the recorded SHA-256 of build 348119494", errors.single())
    }

    /** The finders and validateHook on each profile's stock APK give back its record line for line, pinned values included. */
    @Tag("native") @Test fun everyProfilesStockApkResolvesToItsRecord() {
        for (apk in stockApksByProfile()) {
            val code = apk.nameWithoutExtension.substringAfterLast('-')
            val record = BuildRecord.read(profiles.resolve("$code.txt"))
            // The memo walks with the community inbox findControls finds by itself, the one discover hands it.
            val found = discover(StockFixtureCache.classes(apk), code) { classes, _ -> stockControls(classes) }
            assertEquals(emptyMap(), found.unproved, code)
            val build = BuildRecord().apply {
                version = record.version
                this.code = code
                sha256 = record.sha256
                hooks.putAll(found.hooks)
                fields.putAll(found.fields)
                dexSites.putAll(found.dexSites)
            }
            assertEquals(record.lines(), build.lines(), code)
        }
    }
}
