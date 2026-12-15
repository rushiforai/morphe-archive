import app.template.patches.shared.hevalcontrols.HEVAL_REGISTRY_CLASS
import app.template.patches.shared.hevalcontrols.HevalRegistryCodec
import app.template.patches.truecaller.layout.navigation.FLOATING_NAVIGATION_BAR
import app.template.patches.truecaller.layout.navigation.FLOATING_NAVIGATION_BAR_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val FNB_PKG = "com.truecaller"
private const val FNB_TRUECALLER_INIT = "Lcom/truecaller/ui/TruecallerInit;"
private const val FNB_BOTTOM_BAR_VIEW = "Lcom/truecaller/bottombar/BottomBarView;"
private const val FNB_GLASS_PACKAGE = "Lapp/template/extension/truecaller/glass/"

// Every class of the ported glass bar (extensions/truecaller, glass/).
private val FNB_GLASS_CLASSES = listOf(
    "BottomSpace", "FloatingNavigationBar", "GlassFailure", "FloatingNavigationView", "GlassBackdrop", "GlassConfig", "GlassLens",
    "GlassRim", "GlassShaders", "GlassSurface", "GlassUnits", "LabelsMode", "LensLayer", "NavigationTabs", "Spring",
    "TabBadges", "TabIndicator", "TabLens",
)

/**
 * Focused test of "Floating navigation bar" on Truecaller 26.48.7, applied alone (with its Patch settings
 * host): one FloatingNavigationBar.install(bar) call right after TruecallerInit.onCreate stores the bottom
 * bar builder in the BottomBarView, and onCreate otherwise exactly as stock.
 */
class TruecallerFloatingNavigationBarSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    /** Branch and switch targets of each instruction, as instruction indices. */
    private fun branchTargets(insns: List<Instruction>): Map<Int, List<Int>> {
        val offsets = insns.runningFold(0) { acc, insn -> acc + insn.codeUnits }
        val indexAt = offsets.dropLast(1).withIndex().associate { (index, offset) -> offset to index }
        val switchAt = mutableMapOf<Int, Int>() // payload offset -> switch instruction offset
        val targets = mutableMapOf<Int, List<Int>>()
        insns.forEachIndexed { index, insn ->
            if (insn is OffsetInstruction) {
                val target = offsets[index] + insn.codeOffset
                if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) switchAt[target] = offsets[index]
                targets[index] = listOf(indexAt.getValue(target))
            }
        }
        insns.forEachIndexed { index, insn ->
            if (insn is SwitchPayload) {
                val base = switchAt.getValue(offsets[index])
                targets[index] = insn.switchElements.map { indexAt.getValue(base + it.offset) }
            }
        }
        return targets
    }

    /**
     * Opcode, every register operand, literal, reference and branch target of each instruction; equal lists
     * mean identical code. [mapTarget] translates a target index (patched to stock numbering).
     */
    private fun signature(insns: List<Instruction>, mapTarget: (Int) -> Int = { it }): List<String> {
        val targets = branchTargets(insns)
        return insns.mapIndexed { index, insn ->
            buildString {
                append(insn.opcode)
                if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
                if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
                if (insn is ThreeRegisterInstruction) append(" c=").append(insn.registerC)
                if (insn is FiveRegisterInstruction) {
                    append(" regs=").append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                        .take(insn.registerCount))
                }
                if (insn is RegisterRangeInstruction) append(" range=").append(insn.startRegister).append('+').append(insn.registerCount)
                if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
                if (insn is WideLiteralInstruction) append(" w=").append(insn.wideLiteral)
                if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
                targets[index]?.let { append(" t=").append(it.map(mapTarget)) }
            }
        }
    }

    private fun assertExtension(byType: Map<String, ClassDef>) {
        for (name in FNB_GLASS_CLASSES) {
            assertTrue("$FNB_GLASS_PACKAGE$name;" in byType, "$FNB_GLASS_PACKAGE$name; is not in the patched dex")
        }
        assertEquals("${FNB_GLASS_PACKAGE}FloatingNavigationBar;", FLOATING_NAVIGATION_BAR_CLASS)
        val install = byType.getValue(FLOATING_NAVIGATION_BAR_CLASS).method("install", listOf("Landroid/view/View;"))
        assertEquals("V", install.returnType, "install returns void")
        assertTrue(AccessFlags.STATIC.isSet(install.accessFlags) && AccessFlags.PUBLIC.isSet(install.accessFlags), "install is public static")
        // FloatingNavigationBar.FEATURE (a compile-time constant, inlined into install) is the registered id.
        assertTrue(FLOATING_NAVIGATION_BAR.id in install.strings(), "install does not read the ${FLOATING_NAVIGATION_BAR.id} switch")
    }

    private fun assertRegistered(byType: Map<String, ClassDef>, patchDefault: Boolean?, patchDescription: String?) {
        assertEquals("truecaller.floating_navigation_bar", FLOATING_NAVIGATION_BAR.id)
        assertEquals("Floating navigation bar", FLOATING_NAVIGATION_BAR.name)
        assertEquals("Turns the bottom bar into a floating glass bar.", FLOATING_NAVIGATION_BAR.description)
        assertEquals(FLOATING_NAVIGATION_BAR.description, patchDescription, "patch description")
        assertEquals(false, patchDefault, "the patch is opt-in")
        assertTrue(FLOATING_NAVIGATION_BAR.default, "the feature is on once the patch is applied")
        assertTrue(FLOATING_NAVIGATION_BAR.restartRequired, "the bar is wrapped at launch, so a restart is needed")

        // Only this feature patch is applied, so the registry holds exactly its record.
        val registry = byType.getValue(HEVAL_REGISTRY_CLASS).methods.single { it.name == "encoded" }.instructions()
        assertTrue(
            registry.getOrNull(0)?.opcode == Opcode.CONST_STRING_JUMBO && registry.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "Registry.encoded() was not rewritten",
        )
        val encoded = ((registry[0] as ReferenceInstruction).reference as StringReference).string
        assertEquals(HevalRegistryCodec.encode(listOf(FLOATING_NAVIGATION_BAR)), encoded, "Registry.encoded()")
    }

    @Test
    fun `Floating navigation bar wraps the bottom bar right after TruecallerInit stores its builder`() {
        val root = repoRoot()
        val apk = File(root, "apks/truecaller/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val allPatches = loadAllPatches(newestPatchBundle(root))
        val patch = allPatches.single { p ->
            p.name == "Floating navigation bar" && p.compatibility.orEmpty().any { it.packageName == FNB_PKG }
        }
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = FNB_PKG,
            version = "26.48.7",
            patchNames = setOf("Floating navigation bar", "Patch settings"),
            allPatches = allPatches,
        )
        val byType = classes.associateBy { it.type }

        assertExtension(byType)
        assertRegistered(byType, patch.default, patch.description)

        // 1. Exactly one install call in app code, and it is in TruecallerInit.onCreate.
        val callers = classes.filter { !it.type.startsWith(FNB_GLASS_PACKAGE) }.flatMap { cls ->
            cls.methods.filter { m -> m.instructions().any { it.methodRef()?.definingClass == FLOATING_NAVIGATION_BAR_CLASS } }
        }
        assertEquals(listOf("$FNB_TRUECALLER_INIT->onCreate"), callers.map { "${it.definingClass}->${it.name}" }, "install call sites")

        val onCreate = byType.getValue(FNB_TRUECALLER_INIT).method("onCreate", listOf("Landroid/os/Bundle;"))
        val stock = StockMethods.find(onCreate) ?: error("stock TruecallerInit.onCreate not found")
        val insns = onCreate.instructions()
        val stockInsns = stock.instructions()

        // 2. The hook: invoke-static {vBar} FloatingNavigationBar.install(View) directly after the only
        // iput-object into a BottomBarView field, with that iput's object register (registerB), and it comes
        // after setContentView(View).
        val installs = insns.indices.filter { insns[it].methodRef()?.definingClass == FLOATING_NAVIGATION_BAR_CLASS }
        assertEquals(1, installs.size, "install calls in onCreate")
        val hook = installs.single()
        val call = insns[hook]
        assertEquals(Opcode.INVOKE_STATIC, call.opcode, "install opcode")
        assertEquals("install", call.methodRef()!!.name)
        assertEquals(listOf("Landroid/view/View;"), call.methodRef()!!.parameterTypes.map(CharSequence::toString))
        assertEquals("V", call.methodRef()!!.returnType)
        assertEquals(1, (call as FiveRegisterInstruction).registerCount, "install takes one register")

        val stores = stockInsns.indices.filter {
            stockInsns[it].opcode == Opcode.IPUT_OBJECT && stockInsns[it].fieldRef()?.definingClass == FNB_BOTTOM_BAR_VIEW
        }
        assertEquals(1, stores.size, "stock onCreate stores into BottomBarView once")
        val store = stores.single()
        assertEquals(store + 1, hook, "install sits directly after the BottomBarView store")
        val storeInsn = insns[store] as TwoRegisterInstruction
        assertEquals(Opcode.IPUT_OBJECT, insns[store].opcode)
        assertEquals(FNB_BOTTOM_BAR_VIEW, insns[store].fieldRef()!!.definingClass)
        assertEquals(storeInsn.registerB, call.registerC, "install gets the BottomBarView register (the iput's object register)")
        assertTrue(storeInsn.registerB != storeInsn.registerA, "the bar register is not the stored builder register")
        val contentView = stockInsns.indexOfFirst {
            it.methodRef()?.let { m -> m.name == "setContentView" && m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;") } == true
        }
        assertTrue(contentView in 0 until store, "setContentView(View) at $contentView comes before the store at $store")

        // The hook is reached on every path through the store: no branch lands on it (a label left on the
        // next stock instruction would skip it), and the instruction after it is the stock one.
        val landing = branchTargets(insns).filterValues { hook in it }.keys
        assertTrue(landing.isEmpty(), "branches land on the install call: $landing")

        // 3. Everything else is stock, instruction for instruction (registers, literals, references and branch
        // targets), with the stock register count, parameter registers and try blocks.
        assertEquals(stock.implementation!!.registerCount, onCreate.implementation!!.registerCount, "onCreate register count")
        assertEquals(stock.implementation!!.tryBlocks.size, onCreate.implementation!!.tryBlocks.size, "onCreate try blocks")
        assertEquals(stockInsns.size + 1, insns.size, "onCreate gains exactly one instruction")
        val patchedWithoutHook = signature(insns) { if (it > hook) it - 1 else it }.filterIndexed { index, _ -> index != hook }
        val stockSignature = signature(stockInsns)
        val firstDiff = stockSignature.indices.firstOrNull { stockSignature[it] != patchedWithoutHook[it] }
        assertEquals(null, firstDiff, "onCreate differs from stock at stock index $firstDiff: " +
            "${firstDiff?.let { stockSignature[it] }} vs ${firstDiff?.let { patchedWithoutHook[it] }}")
    }
}
