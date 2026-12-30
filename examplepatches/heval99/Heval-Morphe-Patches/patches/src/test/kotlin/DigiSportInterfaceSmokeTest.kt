import app.template.patches.digisport.tabs.DIGISPORT_BAR
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class DigiSportInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide main tabs makes the chosen tabs invisible`() {
        val root = repoRoot()
        val apk = File(root, "apks/digisport/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        applyPatches(
            apk = apk, workDir = workDir, pkg = "ro.rcsrds.digisport", version = "1.1.17",
            patchNames = setOf("Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            expectDex = false,
            options = mapOf("Hide main tabs" to mapOf("hideLiveTv" to true)),
        )

        // The TV guide is the default; Live TV is added.
        assertHiddenMenuItems(workDir, DIGISPORT_BAR, listOf("homeFragment", "resultsFragment", "epgFragment", "liveFragment"), setOf("epgFragment", "liveFragment"))
    }
}
