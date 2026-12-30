import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ProLauncherSearchSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable search auto-launch stops before the part for one result`() {
        assertEquals(false, app.template.patches.prolauncher.search.disableSearchAutoLaunchPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/prolauncher/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "app.prolauncher", version = "v2.4.6",
            patchNames = setOf("Disable search auto-launch", "Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val list = "Ljava/util/List;"
        val method = classes.theMethod("search results") {
            it.isStatic() && it.returnType == "V" && it.params().size == 5 && it.params().drop(1) == listOf("I", "Z", "Z", list) &&
                "LAUNCH" in it.strings()
        }
        val stock = stockOf(method).instructions()
        fun callOf(name: String) = stock.indices.single { stock[it].methodRef()?.let { call -> call.definingClass == list && call.name == name } == true }
        val oneResult = callOf("size") - 1
        assertEquals(Opcode.IF_NE, stock[oneResult].opcode, "the start of the part for one result")
        assertEquals(Opcode.RETURN_VOID, stock[oneResult - 1].opcode, "the end of the part for no result")
        assertTrue(callOf("isEmpty") < oneResult, "the part for no result comes first")

        // Every jump out of the first part (no result, wrong flags) now ends at the new return, the first part is stock.
        assertInserted("search results", method, mapOf(oneResult to listOf("return-void")))
        val insns = method.instructions()
        val into = insns.indices.filter {
            (insns[it].opcode.name.startsWith("if-") || insns[it].opcode.name.startsWith("goto")) && it < oneResult && branchTargetOf(insns, it) > oneResult
        }
        assertEquals(emptyList<Int>(), into, "jumps past the new return")
    }
}
