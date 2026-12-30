import app.template.patches.shared.hevalcontrols.HEVAL_REGISTRY_CLASS
import app.template.patches.fotmob.navigation.FLOATING_NAVIGATION_BAR
import app.template.patches.fotmob.navigation.FLOATING_NAVIGATION_BAR_CLASS
import app.template.patches.fotmob.navigation.FLOATING_NAVIGATION_BAR_PAGE
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val FMB_PKG = "com.mobilefootie.wc2010"
private const val FMB_MAIN_ACTIVITY = "Lcom/fotmob/android/ui/MainActivity;"
private const val FMB_BOTTOM_NAVIGATION_VIEW = "Lcom/google/android/material/bottomnavigation/BottomNavigationView;"
private const val FMB_GLASS_PACKAGE = "Lapp/template/extension/fotmob/glass/"

// id/bottomNavigationView in FotMob 245 (resources.arsc); the stock onCreate loads it right before the store.
private const val FMB_BAR_ID = 0x7f0a00a1

// Every class of the ported glass bar (extensions/fotmob, glass/).
private val FMB_GLASS_CLASSES = listOf(
    "BottomSpace", "FloatingNavigationBar", "GlassFailure", "FloatingNavigationView", "GlassBackdrop", "GlassConfig", "GlassLens",
    "GlassRim", "GlassShaders", "GlassSurface", "GlassUnits", "LabelsMode", "LensLayer", "NavigationTabs", "Spring",
    "TabBadges", "TabIndicator", "TabLens",
    // #260 Navigation bar page (2026-12-17).
    "NavigationBarPage", "GlassPreview", "FloatingBarSetting", "GlassSetting", "LabelsSetting", "SelectionSetting",
    "SliderSetting",
    // Presets and look choices of the page (2026-12-18).
    "GlassChoice", "GlassPreset", "GlassSheen",
    // #279 Hide on scroll (2026-12-18).
    "BehaviourSetting", "HideOnScroll", "ScrollHiding",
    // #260 Hide on scroll on Compose pages: the window's touches (2026-12-24).
    "FingerScroll", "TouchWatch",
    // Readable tab colours on Light/Dark glass and the #279 search button (2026-12-18).
    "GlassInk", "GlassSearchButton",
)

/**
 * Focused test of "Floating navigation bar" on FotMob 246.18986.20261214, applied alone (with its Patch
 * settings host): one FloatingNavigationBar.install(bar) call right after MainActivity.onCreate stores the
 * BottomNavigationView it found by id, with the stored register, and onCreate otherwise exactly as stock.
 */
class FotMobFloatingNavigationBarSmokeTest {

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
        for (name in FMB_GLASS_CLASSES) {
            assertTrue("$FMB_GLASS_PACKAGE$name;" in byType, "$FMB_GLASS_PACKAGE$name; is not in the patched dex")
        }
        assertEquals("${FMB_GLASS_PACKAGE}FloatingNavigationBar;", FLOATING_NAVIGATION_BAR_CLASS)
        val install = byType.getValue(FLOATING_NAVIGATION_BAR_CLASS).method("install", listOf("Landroid/view/View;"))
        assertEquals("V", install.returnType, "install returns void")
        // The bar starts on Android 12L: install compares SDK_INT with 32 before anything else (minSdk stays low, #278).
        val sdkRead = install.instructions().indexOfFirst { it.fieldRef()?.name == "SDK_INT" }
        val minSdk = install.instructions().drop(sdkRead).firstNotNullOfOrNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
        assertTrue(sdkRead >= 0 && minSdk == 32, "install does not stop below API 32 (reads $minSdk)")
        assertTrue(AccessFlags.STATIC.isSet(install.accessFlags) && AccessFlags.PUBLIC.isSet(install.accessFlags), "install is public static")
        // FloatingNavigationBar.FEATURE (a compile-time constant, inlined into install) is the registered id.
        assertTrue(FLOATING_NAVIGATION_BAR.id in install.strings(), "install does not read the ${FLOATING_NAVIGATION_BAR.id} switch")

        // #260: the glass view reads the Navigation bar page settings (GlassConfig holds their defaults),
        // the installed bar is handed to the page preview, and the page has its public factory.
        fun Method.calls() = instructions().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter { it.definingClass.startsWith(FMB_GLASS_PACKAGE) }
            .map { it.definingClass.removePrefix(FMB_GLASS_PACKAGE).removeSuffix(";") + "." + it.name }.toSet()
        val reads = byType.getValue("${FMB_GLASS_PACKAGE}FloatingNavigationView;").methods.single { it.name == "loadSettings" }.calls()
        for (read in listOf("LabelsSetting.mode", "SelectionSetting.isActive", "FloatingBarSetting.value",
            "GlassSetting.blurStrengthDp", "GlassSetting.tintAlpha", "GlassSetting.refraction", "GlassChoice.read",
            "GlassChoice.hasRoundEnds", "BehaviourSetting.isEnabled", "HideOnScroll.setEnabled")) {
            assertTrue(read in reads, "FloatingNavigationView.loadSettings does not read $read; reads $reads")
        }
        // #279 Hide on scroll: the window scroll listener drives it, and BottomSpace hands over the lists it pads.
        val view = byType.getValue("${FMB_GLASS_PACKAGE}FloatingNavigationView;")
        assertIgnoresSavedState(view)
        assertTrue("HideOnScroll.onScrolled" in view.methods.single { it.name == "onPageScrolled" }.calls(),
            "FloatingNavigationView.onPageScrolled does not call HideOnScroll.onScrolled")
        // #260 on Compose pages it follows the finger: install hands over the page, the watch goes in and out with
        // the bar, and the app's own callback gets every touch before the bar looks at it.
        val hide = byType.getValue("${FMB_GLASS_PACKAGE}HideOnScroll;")
        assertTrue("FloatingNavigationView.setPage" in byType.getValue(FLOATING_NAVIGATION_BAR_CLASS).methods.flatMap { it.calls() },
            "FloatingNavigationBar does not hand the page to the bar")
        assertTrue("HideOnScroll.onAttached" in view.methods.single { it.name == "attachGlass" }.calls() &&
            "HideOnScroll.onDetached" in view.methods.single { it.name == "onDetachedFromWindow" }.calls() &&
            "HideOnScroll.onTouch" in view.methods.single { it.name == "onPageTouched" }.calls(),
            "FloatingNavigationView does not drive the touch watch")
        assertTrue(hide.methods.single { it.name == "watchTouches" }.calls().containsAll(listOf("TouchWatch.start", "TouchWatch.stop")),
            "HideOnScroll does not start and stop the touch watch")
        val touches = byType.getValue("${FMB_GLASS_PACKAGE}TouchWatch;").methods.single { it.name == "dispatchTouchEvent" }
            .instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
            .map { it.definingClass + "->" + it.name }
        assertEquals(listOf("Landroid/view/Window\$Callback;->dispatchTouchEvent", "${FMB_GLASS_PACKAGE}FloatingNavigationView;->onPageTouched"),
            touches, "TouchWatch.dispatchTouchEvent does more than pass the touch on and show it to the bar")
        // #279 the search button stays while the bar is out: the glass is drawn lower by barSlide, and touches on
        // the empty place go to the page.
        assertTrue("FloatingNavigationView.setSlide" in byType.getValue("${FMB_GLASS_PACKAGE}HideOnScroll;").methods.single { it.name == "place" }.calls(),
            "HideOnScroll.place does not move the bar through setSlide")
        assertTrue("FloatingNavigationView.barSlide" in view.methods.single { it.name == "drawGlass" }.calls(),
            "FloatingNavigationView.drawGlass ignores barSlide")
        assertTrue(view.methods.single { it.name == "dispatchTouchEvent" }.calls()
            .containsAll(listOf("HideOnScroll.isOut", "FloatingNavigationView.insideSearchButton")),
            "FloatingNavigationView.dispatchTouchEvent keeps the touches of a hidden bar")
        // #279 search button: it opens FotMob's search screen by its manifest name, with a plain Intent.
        val openSearch = view.methods.single { it.name == "openSearch" }
        assertTrue("com.fotmob.android.feature.search.ui.FloatingSearchActivity" in openSearch.strings(),
            "FloatingNavigationView.openSearch does not name FotMob's search screen")
        assertTrue(openSearch.instructions().any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "startActivity"
        }, "FloatingNavigationView.openSearch does not start the search screen")
        assertTrue("GlassInk.tabInk" in view.methods.single { it.name == "readTabColors" }.calls(),
            "FloatingNavigationView.readTabColors does not pick readable tab colours")
        assertTrue("FloatingNavigationView.trackScroller" in byType.getValue("${FMB_GLASS_PACKAGE}BottomSpace;").methods
            .single { it.name == "reserve" }.calls(), "BottomSpace.reserve does not hand padded lists to the bar")
        assertTrue("GlassPreview.remember" in byType.getValue(FLOATING_NAVIGATION_BAR_CLASS).methods.flatMap { it.calls() },
            "FloatingNavigationBar does not hand the installed bar to the page preview")
        val pageClass = "L" + FLOATING_NAVIGATION_BAR_PAGE.page.replace('.', '/') + ";"
        val page = byType.getValue(pageClass)
        // The plain factory, and the one that takes the Patch settings screen's colours (2026-12-23).
        val factory = listOf("Landroid/app/Activity;", "Ljava/lang/Runnable;", "Ljava/lang/Runnable;")
        val factories = page.methods.filter {
            it.name == "create" && it.returnType == "Landroid/view/View;" &&
                AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }.map { it.parameterTypes.map(CharSequence::toString) }.toSet()
        assertTrue(factories == setOf(factory, factory + "[I") && AccessFlags.PUBLIC.isSet(page.accessFlags),
            "NavigationBarPage lacks a public static create(Activity, Runnable, Runnable[, int[]]) View factory: $factories")
    }

    private fun assertRegistered(byType: Map<String, ClassDef>, patchDefault: Boolean?, patchDescription: String?) {
        assertEquals("fotmob.floating_navigation_bar", FLOATING_NAVIGATION_BAR.id)
        assertEquals("Floating navigation bar", FLOATING_NAVIGATION_BAR.name)
        assertEquals("Turns the bottom bar into a floating glass bar.", FLOATING_NAVIGATION_BAR.description)
        assertEquals(FLOATING_NAVIGATION_BAR.description, patchDescription, "patch description")
        assertEquals(true, patchDefault, "the patch is selected in Manager, its switch starts off")
        assertEquals(false, FLOATING_NAVIGATION_BAR.default, "the switch is off by default (stock look)")
        assertTrue(FLOATING_NAVIGATION_BAR.restartRequired, "the bar is wrapped at launch, so a restart is needed")

        // #260: the Navigation bar page row, a page (never on) that needs the bar.
        assertEquals("fotmob.floating_navigation_bar_page", FLOATING_NAVIGATION_BAR_PAGE.id)
        assertEquals(HevalFeatureKind.PAGE, FLOATING_NAVIGATION_BAR_PAGE.kind)
        assertEquals("app.template.extension.fotmob.glass.NavigationBarPage", FLOATING_NAVIGATION_BAR_PAGE.page)
        assertEquals(listOf(FLOATING_NAVIGATION_BAR.id), FLOATING_NAVIGATION_BAR_PAGE.dependencies)
        assertEquals(false, FLOATING_NAVIGATION_BAR_PAGE.default, "a page row is never on")

        // Only this feature patch is applied, so the registry holds exactly its record and the page row
        // it registers, in registration order.
        val registry = byType.getValue(HEVAL_REGISTRY_CLASS).methods.single { it.name == "encoded" }.instructions()
        assertTrue(
            registry.getOrNull(0)?.opcode == Opcode.CONST_STRING_JUMBO && registry.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "Registry.encoded() was not rewritten",
        )
        val encoded = ((registry[0] as ReferenceInstruction).reference as StringReference).string
        assertEquals(encodeRegistry(listOf(FLOATING_NAVIGATION_BAR_PAGE, FLOATING_NAVIGATION_BAR)), encoded, "Registry.encoded()")
    }

    @Test
    fun `Floating navigation bar wraps the bottom bar right after MainActivity stores it`() {
        val root = repoRoot()
        val apk = File(root, "apks/fotmob/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val allPatches = loadAllPatches(newestPatchBundle(root))
        val patch = allPatches.single { p ->
            p.name == "Floating navigation bar" && p.compatibility.orEmpty().any { it.packageName == FMB_PKG }
        }
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = FMB_PKG,
            version = "246.18986.20261214",
            patchNames = setOf("Floating navigation bar", "Patch settings"),
            allPatches = allPatches,
        )
        val byType = classes.associateBy { it.type }

        assertExtension(byType)
        assertRegistered(byType, patch.default, patch.description)

        // 1. Exactly one install call in app code, and it is in MainActivity.onCreate.
        val callers = classes.filter { !it.type.startsWith(FMB_GLASS_PACKAGE) }.flatMap { cls ->
            cls.methods.filter { m -> m.instructions().any { it.methodRef()?.definingClass == FLOATING_NAVIGATION_BAR_CLASS } }
        }
        assertEquals(listOf("$FMB_MAIN_ACTIVITY->onCreate"), callers.map { "${it.definingClass}->${it.name}" }, "install call sites")

        val onCreate = byType.getValue(FMB_MAIN_ACTIVITY).method("onCreate", listOf("Landroid/os/Bundle;"))
        val stock = StockMethods.find(onCreate) ?: error("stock MainActivity.onCreate not found")
        val insns = onCreate.instructions()
        val stockInsns = stock.instructions()

        // 2. The hook: invoke-static {vBar} FloatingNavigationBar.install(View) directly after the only
        // iput-object of a cast BottomNavigationView into a MainActivity field, with that iput's value register
        // (registerA), and the stored view is the one findViewById(id/bottomNavigationView) returned after
        // setContentView(int).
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
            stockInsns[it].opcode == Opcode.IPUT_OBJECT && stockInsns[it].fieldRef()?.let { f ->
                f.definingClass == FMB_MAIN_ACTIVITY && f.type == FMB_BOTTOM_NAVIGATION_VIEW
            } == true
        }
        assertEquals(1, stores.size, "stock onCreate stores a BottomNavigationView into MainActivity once")
        val store = stores.single()
        assertEquals(store + 1, hook, "install sits directly after the BottomNavigationView store")
        val storeInsn = insns[store] as TwoRegisterInstruction
        assertEquals(Opcode.IPUT_OBJECT, insns[store].opcode)
        assertEquals(FMB_BOTTOM_NAVIGATION_VIEW, insns[store].fieldRef()!!.type)
        assertEquals(storeInsn.registerA, call.registerC, "install gets the stored bar register (the iput's value register)")
        assertTrue(storeInsn.registerB != storeInsn.registerA, "the bar register is not the activity register")

        // Stock register flow into the store: const vId, id/bottomNavigationView -> findViewById(I) ->
        // move-result-object vBar -> check-cast vBar, BottomNavigationView -> iput-object vBar.
        val cast = stockInsns[store - 1]
        assertEquals(Opcode.CHECK_CAST, cast.opcode, "check-cast before the store")
        assertEquals(storeInsn.registerA, (cast as OneRegisterInstruction).registerA, "the store writes the cast register")
        val result = stockInsns[store - 2]
        assertEquals(Opcode.MOVE_RESULT_OBJECT, result.opcode, "move-result-object before the check-cast")
        assertEquals(storeInsn.registerA, (result as OneRegisterInstruction).registerA, "findViewById's result is the stored bar")
        val find = stockInsns[store - 3]
        assertEquals("findViewById", find.methodRef()?.name, "findViewById before the move-result")
        val idRegister = (find as FiveRegisterInstruction).registerD
        val idConst = stockInsns.subList(0, store - 3).indexOfLast {
            it is OneRegisterInstruction && it.registerA == idRegister && it is NarrowLiteralInstruction
        }
        assertTrue(idConst >= 0, "the id register of findViewById is loaded by a literal")
        assertEquals(FMB_BAR_ID, (stockInsns[idConst] as NarrowLiteralInstruction).narrowLiteral, "findViewById(id/bottomNavigationView)")
        val contentView = stockInsns.indexOfFirst {
            it.methodRef()?.let { m -> m.name == "setContentView" && m.parameterTypes.map(CharSequence::toString) == listOf("I") } == true
        }
        assertTrue(contentView in 0 until idConst, "setContentView(int) at $contentView comes before the bar lookup at $idConst")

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
