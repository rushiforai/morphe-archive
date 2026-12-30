import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.flyersoft.moonreader"
private const val MR_AD = "Lr3/e;" // com.flyersoft.components.MrAd up to 10.8
private const val TOOLS_A = "LC3/g;" // com.flyersoft.tools.A up to 10.8
private const val INIT_PROVIDER = "Lcom/google/android/gms/ads/MobileAdsInitProvider;"

class MoonReaderSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.code(): List<String> = instructions().map { insn ->
        insn.opcode.name + ((insn as? ReferenceInstruction)?.let { " " + ReferenceUtil.getReferenceString(it.reference) } ?: "")
    }

    @Test
    fun `Disable ads forces the ad gate true, keeps the ad SDK from starting at launch, and Enable Premium forces the Pro gate true`() {
        val root = repoRoot()
        val apk = File(root, "apks/moonreader/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "11.0",
            patchNames = setOf("Disable ads", "Enable Premium"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        fun cls(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // Disable ads: the gate lives on the app's ad manager, the only app class that
        // touches the ad SDK.
        val gate = cls(MR_AD).method("t", emptyList())
        assertForcedBoolean(gate, expected = true, label = "the ad gate")
        val stockGate = StockMethods.find(gate) ?: error("stock ad gate not found")
        assertEquals(stockGate.code(), gate.code().drop(2), "the ad gate: the stock body behind the early return changed")
        assertEquals(
            listOf("$TOOLS_A->e:Z", "$TOOLS_A->A0:I"),
            stockGate.instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let(ReferenceUtil::getFieldDescriptor) },
            "the ad gate does not read subscribeAdFree and runCount",
        )
        // The ad manager's constructor asks the gate, so the forced answer keeps the ad SDK from starting.
        assertTrue(
            cls(MR_AD).methods.filter { it.name == "<init>" }.any { m -> m.code().any { it.endsWith("$MR_AD->t()Z") } },
            "the ad manager's constructor does not ask the ad gate",
        )

        // Disable ads step 2: MobileAdsInitProvider.attachInfo only calls ContentProvider.attachInfo
        // with its own this/context/info registers and returns; the stock body (app-id check and the
        // app-measurement thread) stays intact behind the early return.
        val attachInfo = cls(INIT_PROVIDER).method(
            "attachInfo", listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
        )
        val stockAttachInfo = StockMethods.find(attachInfo) ?: error("stock MobileAdsInitProvider.attachInfo not found")
        val attachCode = attachInfo.instructions()
        val superCall = attachCode.getOrNull(0) as? FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_SUPER, attachCode.getOrNull(0)?.opcode, "attachInfo does not start with invoke-super")
        assertEquals(
            "Landroid/content/ContentProvider;->attachInfo(Landroid/content/Context;Landroid/content/pm/ProviderInfo;)V",
            ReferenceUtil.getReferenceString((attachCode[0] as ReferenceInstruction).reference),
            "attachInfo does not call ContentProvider.attachInfo first",
        )
        val regs = attachInfo.implementation!!.registerCount
        assertEquals(
            listOf(regs - 3, regs - 2, regs - 1),
            listOf(superCall!!.registerC, superCall.registerD, superCall.registerE),
            "attachInfo's super call does not pass p0, p1, p2",
        )
        assertEquals(3, superCall.registerCount, "attachInfo's super call has the wrong argument count")
        assertEquals(Opcode.RETURN_VOID, attachCode.getOrNull(1)?.opcode, "attachInfo does not return after the super call")
        assertEquals(stockAttachInfo.code(), attachInfo.code().drop(2), "attachInfo: the stock body behind the early return changed")

        // Disable ads step 3: the side menu's "Remove Ads" row and the line above it are hidden once they are looked up.
        val ids = resourceTable(apk)
        val views = listOf("removeAdButton", "adLine").map { ids.getLocalResource("id", it)?.resourceId ?: error("id/$it is gone") }
        val stockClasses = patchedApkClasses(apk).associateBy { it.type }
        fun Instruction.idValue(): Int? = fieldRef()?.takeIf { opcode == Opcode.SGET }?.let { f ->
            (stockClasses[f.definingClass]?.staticFields?.firstOrNull { it.name == f.name }?.initialValue as? IntEncodedValue)?.value
        }
        fun Method.kept(id: Int) = instructions().let { code -> (0 until code.size - 3).filter { code[it + 3].opcode == Opcode.IPUT_OBJECT && code[it].idValue() == id } }
        val drawer = cls("Lcom/flyersoft/moonreader/ActivityMain;").methods.single { m -> m.implementation != null && m.kept(views[0]).isNotEmpty() }
        val stockDrawer = stockOf(drawer)
        val stockCode = stockDrawer.instructions()
        assertInserted(
            "the side menu", drawer,
            views.associate { id ->
                val at = stockDrawer.kept(id).single()
                val view = stockCode[at + 3].registerOf()
                val scratch = stockCode[at].registerOf()
                assertEquals(listOf(view, scratch), listOf(stockCode[at + 4].registerOf(), stockCode[at + 5].registerOf()), "the registers are not loaded again")
                at + 4 to listOf("const/16 v$scratch #8", "invoke-virtual[$view, $scratch] Landroid/view/View;->setVisibility(I)V")
            },
            takesJumps = false,
        )

        // Enable Premium: A.isPro() (k6 in 11.0) answers true before its stock body, which stays intact behind
        // the early return (isProVersion || subscribeAdFree).
        val a = cls(TOOLS_A)
        val isPro = a.method("k6", emptyList())
        assertForcedBoolean(isPro, expected = true, label = "A.isPro()")
        val stockIsPro = StockMethods.find(isPro) ?: error("stock A.isPro() not found")
        assertEquals(stockIsPro.code(), isPro.code().drop(2), "A.isPro(): the stock body behind the early return changed")

        // The isProVersion field stays untouched: none of its readers (backup suffixes, file names,
        // wording for the paid Pro listing) is changed, and nothing writes a new value into it.
        val isProVersion = "$TOOLS_A->a:Z"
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
