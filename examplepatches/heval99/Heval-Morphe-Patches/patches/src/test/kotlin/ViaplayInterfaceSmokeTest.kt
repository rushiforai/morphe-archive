import app.template.patches.viaplay.misc.rating.VIAPLAY_REVIEW
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ViaplayInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable rating prompts stops the Play review request`() {
        val root = repoRoot()
        val apk = File(root, "apks/viaplay/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.viaplay.android", version = "26.50.0",
            patchNames = setOf("Disable rating prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        assertInserted("review request", classes.theMethod("review request") { VIAPLAY_REVIEW in it.strings() }, mapOf(0 to listOf("return-void")))
    }
}
