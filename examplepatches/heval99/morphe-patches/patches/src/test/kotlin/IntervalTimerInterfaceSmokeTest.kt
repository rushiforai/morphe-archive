import app.template.patches.intervaltimer.player.INTERVALTIMER_SKIP_DP
import app.template.patches.intervaltimer.player.INTERVALTIMER_SKIP_SIZE
import app.template.patches.intervaltimer.player.INTERVALTIMER_STOCK_SKIP_DP
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class IntervalTimerInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    /** A dp dimension's value (TypedValue: a 24-bit mantissa, two bits for its scale, the unit in the last four). */
    private fun dp(data: Int): Float {
        assertEquals(1, data and 0xf, "0x%08x is not in dp".format(data))
        return (data shr 8) / listOf(1f, 128f, 32768f, 8388608f)[data shr 4 and 3]
    }

    @Test
    fun `Bigger skip buttons changes one size`() {
        val root = repoRoot()
        val apk = File(root, "apks/intervaltimer/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        var patched: File? = null
        applyPatches(
            apk = apk, workDir = workDir, pkg = "cc.dreamspark.intervaltimer", version = "2.3.31",
            patchNames = setOf("Bigger skip buttons"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patched = it },
            expectDex = false,
        )

        val stockTable = resourceTable(apk)
        val table = resourceTable(patched!!)
        assertEquals(listOf(INTERVALTIMER_STOCK_SKIP_DP), stockTable.rawValues("dimen", INTERVALTIMER_SKIP_SIZE).map(::dp), "stock size")
        assertEquals(listOf(INTERVALTIMER_SKIP_DP), table.rawValues("dimen", INTERVALTIMER_SKIP_SIZE).map(::dp), "size")

        val names = decodedViews(workDir, "values", "dimens.xml").map { it.getAttribute("name") }.filter { it.isNotEmpty() && it != INTERVALTIMER_SKIP_SIZE }
        assertTrue(names.size > 100, "only ${names.size} other sizes")
        for (name in names) assertEquals(stockTable.rawValues("dimen", name), table.rawValues("dimen", name), "dimen/$name changed")
    }
}
