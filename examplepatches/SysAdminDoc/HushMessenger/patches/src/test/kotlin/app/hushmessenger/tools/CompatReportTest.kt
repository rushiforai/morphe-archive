package app.hushmessenger.tools

import app.hushmessenger.patches.controls.controlHooks
import app.hushmessenger.patches.controls.controlTitles
import app.hushmessenger.patches.controls.fixtureClass
import app.hushmessenger.patches.controls.fixtureMethod
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.patches.stockControls
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import org.w3c.dom.Element

/** CompatTool's report: whether every patch can patch an APK, checked with the patches' own finders and checks. */
class CompatReportTest {
    private val root = Path.of("..").toAbsolutePath().normalize()

    @Test fun aapt2sManifestDumpReadsAsTheDocumentThePatchesCheck() {
        val dump = """
            N: amazon=http://schemas.amazon.com/apk/res/android (line=1)
              E: manifest (line=1)
                A: http://schemas.android.com/apk/res/android:versionCode(0x0101021b)=348119500
                A: http://schemas.android.com/apk/res/android:requiredSplitTypes(0x0101064e)=""
                A: package="com.facebook.orca" (Raw: "com.facebook.orca")
                  E: permission (line=1)
                    A: http://schemas.android.com/apk/res/android:name(0x01010003)="com.facebook.orca.permission.A" (Raw: "com.facebook.orca.permission.A")
                    A: http://schemas.android.com/apk/res/android:protectionLevel(0x01010009)=0x00000002
                  E: application (line=1)
                    A: http://schemas.android.com/apk/res/android:theme(0x01010000)=@0x7f150123
                      E: activity (line=1)
                        A: http://schemas.android.com/apk/res/android:exported(0x01010010)=false
                        A: http://schemas.android.com/apk/res/android:label(0x01010001)="a \"quoted\" label" (Raw: "a \"quoted\" label")
                          E: intent-filter (line=1)
                      E: service (line=1)
                  E: http://schemas.amazon.com/apk/res/android:enable-feature (line=1)
                    A: http://schemas.android.com/apk/res/android:name(0x01010003)="com.amazon.x" (Raw: "com.amazon.x")
        """.trimIndent()
        val manifest = assertNotNull(xmlTreeDocument(dump)).documentElement
        assertEquals("manifest", manifest.tagName)
        assertEquals("348119500", manifest.getAttribute("android:versionCode"))
        assertEquals("", manifest.getAttribute("android:requiredSplitTypes"))
        assertTrue(manifest.hasAttribute("android:requiredSplitTypes"))
        assertEquals("com.facebook.orca", manifest.getAttribute("package"))
        // A namespaced element takes the prefix the dump declares, as a decoded manifest names it.
        assertEquals(listOf("permission", "application", "amazon:enable-feature"), manifest.children().map { it.tagName })
        assertEquals("com.amazon.x", manifest.children()[2].getAttribute("android:name"))
        val (permission, application) = manifest.children()
        assertEquals("com.facebook.orca.permission.A", permission.getAttribute("android:name"))
        assertEquals("0x00000002", permission.getAttribute("android:protectionLevel"))
        assertEquals("@0x7f150123", application.getAttribute("android:theme"))
        assertEquals(listOf("activity", "service"), application.children().map { it.tagName })
        val activity = application.children().first()
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("a \"quoted\" label", activity.getAttribute("android:label"))
        assertEquals(listOf("intent-filter"), activity.children().map { it.tagName })
        // A dump of anything but a manifest isn't one.
        assertNull(xmlTreeDocument("E: application (line=1)\n"))
        assertNull(xmlTreeDocument(""))
    }

    @Test fun theNewestBuildToolsWinByNumberAndAFinalBuildOutranksItsCandidates() = assertEquals(
        listOf("37.0.0", "37.0.0-rc1", "36.1.0", "9.0.0"),
        listOf("9.0.0", "37.0.0-rc1", "36.1.0", "37.0.0").sortedByDescending(::versionKey),
    )

    @Test fun everyProfileHookIsReportedUnderThePatchThatReadsIt() {
        val patches = profilePatches()
        assertEquals(CONTROL_KEYS, patches.values.flatten().toSortedSet())
        // A control patch is reported under its title, so a new one needs no row here.
        for ((key, hooks) in controlHooks) assertEquals(hooks.toList(), patches[controlTitles.getValue(key)], key)
        assertEquals(controlHooks.keys, controlTitles.keys)
        assertTrue(patches.keys.containsAll(listOf("View stories anonymously", "Open settings from menu")), "${patches.keys}")
    }

    @Test fun materialYouCountsTheConstantsAndCallsThePatchRewritesAndNamesWhatIsMissing() {
        val screen = fixtureClass("LX/Screen;", listOf(fixtureMethod("LX/Screen;->colors(Landroid/content/Context;)I", """
            const v0, 0xff1c1c1d
            const-string v1, "#ffffff"
            invoke-static {v1}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I
            move-result v1
            invoke-virtual {p1, v0}, Landroid/content/Context;->getColor(I)I
            move-result v0
            return v0
        """.trimIndent(), 3)))
        val unrelated = fixtureClass("LX/Other;", listOf(fixtureMethod("LX/Other;->run()I", "const v0, 0xff1c1c1e\nreturn v0", 1)))
        val targets = mutableListOf<String>()
        val problems = materialYouProblems(listOf(screen, unrelated), targets)
        // verify_patch_heap.py reads these three counts.
        assertEquals(listOf("1 dark surface constants", "2 Color.parseColor and Context.getColor calls", "1 Material You editable classes"), targets)
        assertContains(problems, "no Lcom/facebook/mig/scheme/schemes/DarkColorScheme;")
        assertContains(problems, "no Lcom/facebook/fds/core/theme/component/FDSColors;, and 0 classes shaped like it")
    }

    @Tag("native") @Test fun everyProfilesStockApkReportsCompatibleWithItsRecord() {
        for (apk in stockApksByProfile()) {
            val lines = mutableListOf<String>()
            // The cached build and its walk, which the other native tests share.
            val exit = CompatTool.run(listOf("report", apk.toString(), root.toString()), { lines += it }, { lines += it },
                load = { StockFixtureCache.classes(it.toPath()) }) { classes, _ -> stockControls(classes) }
            val output = lines.joinToString("\n")
            assertEquals(0, exit, output)
            assertContains(output, "PROFILE: matches scripts/profiles/")
            assertContains(output, "RESULT: PASS")
            assertContains(output, " dark surface constants")
            assertContains(output, " Color.parseColor and Context.getColor calls")
        }
    }

    private fun Element.children() = (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
}
