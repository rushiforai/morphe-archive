import app.template.patches.fishingpoints.menu.FISHINGPOINTS_DRAWER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class FishingPointsInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide menu entries hides the chosen entries and an empty forecast group`() {
        val root = repoRoot()
        val apk = File(root, "apks/fishingpoints/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        applyPatches(
            apk = apk, workDir = workDir, pkg = "com.gregacucnik.fishingpoints", version = "4.8.3",
            patchNames = setOf("Hide menu entries"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            expectDex = false,
            options = mapOf("Hide menu entries" to listOf("hideFishActivity", "hideMarine", "hideTides", "hideWeather", "hideSolunar").associateWith { true }),
        )

        // Every forecast plus About, the default.
        val views = decodedViews(workDir, "layout", FISHINGPOINTS_DRAWER)
        val gone = views.filter { it.getAttribute("android:visibility") == "gone" }
        val hidden = setOf("divFishActivity", "divMarine", "divTides", "divWeather", "divSolunar", "divAbout")
        val stockGone = setOf("divSpecies", "divRiverData", "divDebug")
        assertEquals(hidden, gone.map { it.idName() }.filter { it.isNotEmpty() && it !in stockGone }.toSet(), "hidden entries")
        // The group's line and title have no id and stand right above its first entry.
        val first = views.indexOfFirst { it.idName() == "divFishActivity" }
        assertEquals(listOf("View", "TextView"), views.subList(first - 2, first).map { it.tagName }, "above the forecast group")
        assertEquals(views.subList(first - 2, first), gone.filter { it.idName().isEmpty() }, "the forecast line and title")
        for (id in listOf("divMap", "divLocations", "divCatches", "divSettings")) {
            check(views.single { it.idName() == id } !in gone) { "$id is hidden" }
        }
    }
}
