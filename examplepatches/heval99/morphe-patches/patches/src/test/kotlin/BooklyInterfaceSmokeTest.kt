import app.template.patches.bookly.tabs.BOOKLY_BARS
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class BooklyInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide main tabs makes the chosen tabs invisible in every library view`() {
        val root = repoRoot()
        val apk = File(root, "apks/bookly/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        applyPatches(
            apk = apk, workDir = workDir, pkg = "com.twodoor.bookly", version = "2.4.7",
            patchNames = setOf("Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            expectDex = false,
            options = mapOf("Hide main tabs" to mapOf("hideGoals" to true)),
        )

        // Store is the default; Goals is added.
        for ((view, menu) in BOOKLY_BARS) {
            val tabs = listOf("${view}_menu_item", "goals_menu_item", "progress_menu_item", "assistant_menu_item", "store_menu_item")
            assertHiddenMenuItems(workDir, menu, tabs, setOf("goals_menu_item", "store_menu_item"))
            val order = decodedViews(workDir, "menu", menu).filter { it.tagName == "item" }.map { it.getAttribute("android:orderInCategory") }
            check(order == listOf("0", "1", "2", "3", "4")) { "$menu: the page numbers are $order" }
        }
    }
}
