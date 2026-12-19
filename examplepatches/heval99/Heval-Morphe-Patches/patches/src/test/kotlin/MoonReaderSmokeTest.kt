import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.flyersoft.moonreader"
private const val MR_AD = "Lcom/flyersoft/components/MrAd;"
private const val TOOLS_A = "Lcom/flyersoft/tools/A;"

class MoonReaderSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.code(): List<String> = instructions().map { insn ->
        insn.opcode.name + ((insn as? ReferenceInstruction)?.let { " " + ReferenceUtil.getReferenceString(it.reference) } ?: "")
    }

    @Test
    fun `Disable ads forces the ad gate true and Enable Premium forces the Pro gate true`() {
        val root = repoRoot()
        val apk = File(root, "apks/moonreader/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "10.8",
            patchNames = setOf("Disable ads", "Enable Premium"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        fun cls(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // Disable ads: the gate lives on the app's ad manager, the only app class that
        // touches the ad SDK.
        val gate = cls(MR_AD).methods.firstOrNull { it.name == "disableAds" && it.returnType == "Z" }
            ?: error("MrAd.disableAds()Z not found")
        assertForcedBoolean(gate, expected = true, label = "MrAd.disableAds()")

        // Enable Premium: A.isPro() answers true before its stock body, which stays intact behind
        // the early return (isProVersion || subscribeAdFree).
        val a = cls(TOOLS_A)
        val isPro = a.method("isPro", emptyList())
        assertForcedBoolean(isPro, expected = true, label = "A.isPro()")
        val stockIsPro = StockMethods.find(isPro) ?: error("stock A.isPro() not found")
        assertEquals(stockIsPro.code(), isPro.code().drop(2), "A.isPro(): the stock body behind the early return changed")

        // The isProVersion field stays untouched: none of its readers (backup suffixes, file names,
        // wording for the paid Pro listing) is changed, and nothing writes a new value into it.
        val isProVersion = "$TOOLS_A->isProVersion:Z"
        val readers = classes.flatMap { it.methods }.filter { m ->
            m.instructions().any {
                val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
                ref != null && ReferenceUtil.getFieldDescriptor(ref) == isProVersion
            }
        }
        assertTrue(readers.size >= 8, "expected the isProVersion readers, found ${readers.size}")
        readers.filter { it != isPro }.forEach { m ->
            val stock = StockMethods.find(m) ?: error("stock ${m.definingClass}->${m.name} not found")
            assertEquals(stock.code(), m.code(), "${m.definingClass}->${m.name} changed; isProVersion readers must stay stock")
        }
    }
}
