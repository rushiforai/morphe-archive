import app.template.patches.shared.hevalcontrols.HEVAL_REGISTRY_CLASS
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.truecaller.layout.navigation.FLOATING_NAVIGATION_BAR
import app.template.patches.truecaller.layout.navigation.FLOATING_NAVIGATION_BAR_CLASS
import app.template.patches.truecaller.layout.navigation.FLOATING_NAVIGATION_BAR_PAGE
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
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
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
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
    "TabBadges", "TabIndicator", "TabLens", "GlassChoice", "GlassPreset", "GlassSheen",
    // #279 Hide on scroll (2026-12-18).
    "BehaviourSetting", "HideOnScroll", "ScrollHiding",
    // #260 Hide on scroll on Compose pages: the window's touches (2026-12-24).
    "FingerScroll", "TouchWatch",
    // Readable tab colours on Light/Dark glass; the search button class (unused on Truecaller) (2026-12-18).
    "GlassInk", "GlassSearchButton",
    // The view under the stock bar's id that must not take its saved state (#304).
    "FloatingNavigationBar\$PlaceholderView",
)

/**
 * Focused test of "Floating navigation bar" on Truecaller 26.48.7, applied alone (with its Patch settings
 * host): one FloatingNavigationBar.install(bar) call right after TruecallerInit.onCreate stores the bottom
 * bar builder in the BottomBarView, and onCreate otherwise exactly as stock.
 */
class TruecallerFloatingNavigationBarSmokeTest {

    @TempDir
    lateinit var workDir: File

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
        // The bar runs on every Android version, solid where there is no blur (#278): no version check in install.
        assertTrue(install.instructions().none { it.fieldRef()?.name == "SDK_INT" }, "install still checks the Android version")
        assertVersionChecks(byType)
        assertTrue(AccessFlags.STATIC.isSet(install.accessFlags) && AccessFlags.PUBLIC.isSet(install.accessFlags), "install is public static")
        // FloatingNavigationBar.FEATURE (a compile-time constant, inlined into install) is the registered id.
        assertTrue(FLOATING_NAVIGATION_BAR.id in install.strings(), "install does not read the ${FLOATING_NAVIGATION_BAR.id} switch")
        // The switch starts off (#254), so install must return before any other call while it is off:
        // the isEnabled read is install's first call, and a branch on its result leads to return-void.
        val installInsns = install.instructions()
        val firstCall = installInsns.indexOfFirst { it.methodRef() != null }
        val firstRef = installInsns.getOrNull(firstCall)?.methodRef()
        assertTrue(
            firstRef?.definingClass == HEVAL_SETTINGS_CLASS && firstRef.name == "isEnabled",
            "install's first call is $firstRef, not HevalSettings.isEnabled",
        )
        val gateResult = (installInsns.getOrNull(firstCall + 1) as? OneRegisterInstruction)?.registerA
        val gateBranch = installInsns.getOrNull(firstCall + 2)
        assertTrue(
            installInsns.getOrNull(firstCall + 1)?.opcode == Opcode.MOVE_RESULT &&
                (gateBranch?.opcode == Opcode.IF_EQZ || gateBranch?.opcode == Opcode.IF_NEZ) &&
                (gateBranch as OneRegisterInstruction).registerA == gateResult,
            "install does not branch on the isEnabled result right away",
        )
        val targets = branchTargets(installInsns)
        var offPath = if (gateBranch!!.opcode == Opcode.IF_EQZ) targets.getValue(firstCall + 2).single() else firstCall + 3
        // d8 may share one return-void behind a goto.
        while (installInsns[offPath].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) offPath = targets.getValue(offPath).single()
        assertEquals(Opcode.RETURN_VOID, installInsns[offPath].opcode, "install's switch-off path does not return at once")
    }

    /**
     * The newer calls stay behind their version checks in the built extension. With too high a minSdk D8 drops the
     * checks without a word, and the bar then failed on Android 11 (#278).
     */
    private fun assertVersionChecks(byType: Map<String, ClassDef>) {
        fun code(name: String, method: String) = byType.getValue("$FNB_GLASS_PACKAGE$name;").methods.single { it.name == method }.instructions()
        fun List<Instruction>.literals() = mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
        fun List<Instruction>.readsSdk() = any { it.fieldRef()?.name == "SDK_INT" }

        val canBlur = code("GlassBackdrop", "isSupported")
        assertTrue(canBlur.readsSdk() && 31 in canBlur.literals(), "GlassBackdrop.isSupported does not compare SDK_INT with 31")
        assertTrue(code("GlassUnits", "drawsSolid").readsSdk(), "GlassUnits.drawsSolid does not read SDK_INT")
        assertTrue(31 in code("GlassConfig", "drawsSolid").literals(), "the solid bar does not end at API 31")

        // The blur (GlassBackdrop, API 31) is created in one place, after asking for Android 12.
        val creators = byType.values.filter { it.type.startsWith(FNB_GLASS_PACKAGE) }.flatMap { cls ->
            cls.methods.filter { m -> m.instructions().any { it.isCreating("GlassBackdrop") } }.map { "${cls.type}->${it.name}" }
        }
        assertEquals(listOf("${FNB_GLASS_PACKAGE}GlassSurface;->setBlurStrengthDp"), creators, "who creates the blur")
        val blur = code("GlassSurface", "setBlurStrengthDp")
        val beforeBlur = blur.take(blur.indexOfFirst { it.isCreating("GlassBackdrop") })
        val sdk = beforeBlur.first { it.fieldRef()?.name == "SDK_INT" } as OneRegisterInstruction
        val twelve = beforeBlur.first { (it as? NarrowLiteralInstruction)?.narrowLiteral == 31 } as OneRegisterInstruction
        val compared = beforeBlur.indexOfFirst {
            it.opcode == Opcode.IF_LT && (it as TwoRegisterInstruction).registerA == sdk.registerA && it.registerB == twelve.registerA
        }
        assertTrue(compared >= 0, "the blur is created without asking for Android 12")
        assertTrue(branchTargets(blur).getValue(compared).single() > beforeBlur.size, "before Android 12 the blur is still created")

        // Insets by type (API 30) and WindowInsets.inset (29), with the older calls beside them.
        val insets = code("FloatingNavigationBar", "placeAboveSystemBars")
        assertTrue(insets.readsSdk() && insets.literals().containsAll(listOf(29, 30)), "placeAboveSystemBars does not check API 29 and 30")
        // D8 moves the newer calls into a class of its own ("...ApiModelOutline..."), so follow one step into it.
        val insetCalls = insets.mapNotNull { it.methodRef() }.flatMap { ref ->
            val outline = byType[ref.definingClass]?.takeIf { "ApiModelOutline" in it.type }
            outline?.methods?.single { m ->
                m.name == ref.name && m.returnType == ref.returnType && m.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
            }?.instructions()?.mapNotNull { it.methodRef()?.name } ?: listOf(ref.name)
        }
        assertTrue(
            insetCalls.containsAll(listOf("getInsets", "getStableInsetBottom", "inset", "replaceSystemWindowInsets")),
            "placeAboveSystemBars calls $insetCalls",
        )
    }

    private fun Instruction.isCreating(name: String) =
        opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.toString() == "$FNB_GLASS_PACKAGE$name;"

    private fun assertRegistered(byType: Map<String, ClassDef>, patchDefault: Boolean?, patchDescription: String?) {
        assertEquals("truecaller.floating_navigation_bar", FLOATING_NAVIGATION_BAR.id)
        assertEquals("Floating navigation bar", FLOATING_NAVIGATION_BAR.name)
        assertEquals("Turns the bottom bar into a floating glass bar.", FLOATING_NAVIGATION_BAR.description)
        assertEquals(FLOATING_NAVIGATION_BAR.description, patchDescription, "patch description")
        // #254: selected by default, with the switch off until the user turns it on.
        assertEquals(true, patchDefault, "the patch is selected by default")
        assertFalse(FLOATING_NAVIGATION_BAR.default, "the switch starts off")
        assertTrue(FLOATING_NAVIGATION_BAR.restartRequired, "the bar is wrapped at launch, so a restart is needed")

        // #260: the Navigation bar page row, a page (never on, no restart flag of its own) that needs the bar.
        assertEquals("truecaller.floating_navigation_bar_page", FLOATING_NAVIGATION_BAR_PAGE.id)
        assertEquals(HevalFeatureKind.PAGE, FLOATING_NAVIGATION_BAR_PAGE.kind)
        assertEquals("app.template.extension.truecaller.glass.NavigationBarPage", FLOATING_NAVIGATION_BAR_PAGE.page)
        assertEquals(listOf(FLOATING_NAVIGATION_BAR.id), FLOATING_NAVIGATION_BAR_PAGE.dependencies)
        assertFalse(FLOATING_NAVIGATION_BAR_PAGE.default, "a page row is never on")
        val pageClass = "L" + FLOATING_NAVIGATION_BAR_PAGE.page.replace('.', '/') + ";"
        // The plain factory, and the one that takes the Patch settings screen's colours (2026-12-23).
        val factory = listOf("Landroid/app/Activity;", "Ljava/lang/Runnable;", "Ljava/lang/Runnable;")
        assertEquals(
            setOf(factory, factory + "[I"),
            byType.getValue(pageClass).methods.filter {
                it.name == "create" && it.returnType == "Landroid/view/View;" &&
                    AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
            }.map { it.parameterTypes.map(CharSequence::toString) }.toSet(),
            "the page class is merged with both public static create(Activity, Runnable, Runnable[, int[]]): View",
        )

        // Only this feature patch is applied, so the registry holds exactly its record and that of the
        // Navigation bar page it registers (#260), in registration order.
        val registry = byType.getValue(HEVAL_REGISTRY_CLASS).methods.single { it.name == "encoded" }.instructions()
        assertTrue(
            registry.getOrNull(0)?.opcode == Opcode.CONST_STRING_JUMBO && registry.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "Registry.encoded() was not rewritten",
        )
        val encoded = ((registry[0] as ReferenceInstruction).reference as StringReference).string
        assertEquals(
            encodeRegistry(listOf(FLOATING_NAVIGATION_BAR_PAGE, FLOATING_NAVIGATION_BAR)),
            encoded,
            "Registry.encoded()",
        )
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
            version = "26.49.9",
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
