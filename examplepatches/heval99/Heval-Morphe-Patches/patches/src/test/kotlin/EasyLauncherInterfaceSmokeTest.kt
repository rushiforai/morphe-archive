import app.template.patches.easylauncher.font.EASYLAUNCHER_FONT_LABELS
import app.template.patches.easylauncher.font.EASYLAUNCHER_FONT_VALUES
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class EasyLauncherInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Larger font sizes adds two choices behind the stock ones`() {
        val root = repoRoot()
        val apk = File(root, "apks/easylauncher/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        var patched: File? = null
        applyPatches(
            apk = apk, workDir = workDir, pkg = "easy.launcher", version = "1.10.37",
            patchNames = setOf("Larger font sizes"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patched = it },
            expectDex = false,
        )

        val stockTable = resourceTable(apk)
        val table = resourceTable(patched!!)
        val stockLabels = listOf("Device default", "Large (+10%)", "Larger (+20%)", "Largest (+30%)")
        assertEquals(stockLabels, stockTable.arrayItems(EASYLAUNCHER_FONT_LABELS), "stock labels")
        assertEquals(stockLabels + listOf("Extra large (+50%)", "Maximum (+75%)"), table.arrayItems(EASYLAUNCHER_FONT_LABELS), "labels")
        assertEquals(listOf("1.0", "1.1", "1.2", "1.3", "1.5", "1.75"), table.arrayItems(EASYLAUNCHER_FONT_VALUES), "values")
        // The ids the preference holds still lead to them, and a neighbour in the same file is untouched.
        for (name in listOf(EASYLAUNCHER_FONT_LABELS, EASYLAUNCHER_FONT_VALUES, "hide_fingerprint_instantly_prefixes")) {
            assertEquals(stockTable.getLocalResource("array", name)!!.resourceId, table.getLocalResource("array", name)!!.resourceId, "id of $name")
        }
        assertEquals(
            stockTable.arrayItems("hide_fingerprint_instantly_prefixes"), table.arrayItems("hide_fingerprint_instantly_prefixes"), "another array",
        )
    }
}
