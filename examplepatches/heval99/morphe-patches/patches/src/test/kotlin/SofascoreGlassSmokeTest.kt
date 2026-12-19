import app.template.patches.sofascore.layout.glass.FROSTED_GLASS
import app.template.patches.sofascore.layout.glass.GLASS_NAVIGATION_BAR
import app.template.patches.sofascore.layout.glass.SOFASCORE_FROSTED_GLASS
import app.template.patches.sofascore.layout.glass.SOFASCORE_GLASS_NAVIGATION_BAR
import app.template.patches.sofascore.layout.glass.frostedGlassOrNull
import app.template.patches.sofascore.layout.glass.isDrawBehindElementCreate
import app.template.patches.sofascore.layout.glass.isDrawBehindFactory
import app.template.patches.sofascore.layout.glass.isDrawBehindNodeDraw
import app.morphe.patcher.patch.PatchException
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * Focused test of "Glass navigation bar" and its "Frosted glass" option on Sofascore 26.12.07 (applied
 * together with AMOLED black, the theme whose surface_P colour the pill paints). The composables are found
 * by their string literals and the Compose anchors by the patch's own predicates, not by R8 names.
 */
class SofascoreGlassSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    private fun Instruction.ref(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun MethodReference.params() = parameterTypes.map { it.toString() }

    private fun Instruction.isTint() = opcode == Opcode.INVOKE_STATIC_RANGE && ref()?.let {
        it.definingClass == SOFASCORE_GLASS_NAVIGATION_BAR && it.name == "tint"
    } == true

    private fun Instruction.isBackground() = opcode == Opcode.INVOKE_STATIC && ref()?.let {
        it.params().let { p -> p.size == 3 && p[1] == "J" && p[0].startsWith("L") && p[2].startsWith("L") } &&
            it.returnType.startsWith("L") && it.definingClass != SOFASCORE_GLASS_NAVIGATION_BAR
    } == true

    private fun methodByString(classes: List<ClassDef>, literal: String): Method {
        val found = classes.flatMap { it.methods }.filter { literal in it.strings() && it.returnType == "V" }
        assertEquals(1, found.size, "methods with \"$literal\": ${found.map { it.name }}")
        return found.single()
    }

    /** The tint call at [index] hooks a wide register pair, and the move-result-wide stores back to it. */
    private fun assertTintAt(insns: List<Instruction>, index: Int, label: String): Int {
        val tint = insns[index]
        assertTrue(tint.isTint(), "$label: tint call at $index, found ${insns[index].opcode}")
        val args = tint as RegisterRangeInstruction
        assertEquals(2, args.registerCount, "$label: tint takes a long pair")
        val result = insns[index + 1]
        assertEquals(Opcode.MOVE_RESULT_WIDE, result.opcode, "$label: tint result")
        assertEquals(args.startRegister, (result as OneRegisterInstruction).registerA, "$label: tint result goes back to its input")
        return args.startRegister
    }

    /**
     * Every branch target (goto/if and switch cases) in [insns], as instruction indices. A target equal to
     * the tint call is fine (the label moved onto it); one between the tint and its background call would let
     * a colour path skip the tint.
     */
    private fun branchTargets(insns: List<Instruction>): Set<Int> {
        val offsets = insns.runningFold(0) { acc, insn -> acc + insn.codeUnits }
        val indexAt = offsets.dropLast(1).withIndex().associate { (index, offset) -> offset to index }
        val switchAt = mutableMapOf<Int, Int>() // payload offset -> switch instruction offset
        val targets = mutableSetOf<Int>()
        insns.forEachIndexed { index, insn ->
            if (insn is OffsetInstruction) {
                val target = offsets[index] + insn.codeOffset
                if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                    switchAt[target] = offsets[index]
                } else {
                    targets += indexAt.getValue(target)
                }
            }
        }
        insns.forEachIndexed { index, insn ->
            if (insn is SwitchPayload) {
                val base = switchAt.getValue(offsets[index])
                insn.switchElements.forEach { targets += indexAt.getValue(base + it.offset) }
            }
        }
        return targets
    }

    /** Opcode, every register, literal and reference: equal lists mean identical code. */
    private fun Instruction.describe(): String = buildString {
        append(opcode)
        when (val insn = this@describe) {
            is FiveRegisterInstruction -> append(" {").append(
                listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount),
            ).append("}")
            is RegisterRangeInstruction -> append(" {").append(insn.startRegister).append("+").append(insn.registerCount).append("}")
            else -> {}
        }
        if (this@describe is OneRegisterInstruction) append(" a=").append(registerA)
        if (this@describe is TwoRegisterInstruction) append(" b=").append(registerB)
        if (this@describe is ThreeRegisterInstruction) append(" c=").append(registerC)
        if (this@describe is NarrowLiteralInstruction) append(" n=").append(narrowLiteral)
        if (this@describe is OffsetInstruction) append(" o=").append(codeOffset)
        if (this@describe is ReferenceInstruction) append(" r=").append(reference)
    }

    @Test
    fun `Glass navigation bar tints the pill and the first tab button and routes their shadow through Frosted glass`() {
        // The Frosted glass guard: a missing or ambiguous anchor (any exception) leaves the option out
        // instead of failing the whole patch, and a resolved step passes its value through.
        assertNull(frostedGlassOrNull<Any> { throw PatchException("anchor missing") }, "guard: PatchException")
        assertNull(frostedGlassOrNull<Any> { error("ambiguous") }, "guard: any exception")
        assertEquals("anchors", frostedGlassOrNull { "anchors" }, "guard: value passes through")

        val root = repoRoot()
        val apk = File(root, "apks/sofascore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.sofascore.results",
            version = "26.12.07",
            patchNames = setOf("Glass navigation bar", "AMOLED black"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertTrue(classes.any { it.type == SOFASCORE_GLASS_NAVIGATION_BAR }, "extension class merged")
        assertEquals("sofascore.glass_navigation_bar", GLASS_NAVIGATION_BAR.id)
        val hooks = classes.filter { !it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }
            .flatMap { m -> m.instructions().mapNotNull { it.ref() } }
            .filter { it.definingClass == SOFASCORE_GLASS_NAVIGATION_BAR }
        assertEquals(listOf("tint", "tint"), hooks.map { it.name }, "exactly two tint call sites in app code")

        // Pill: tint directly after the colorResource move-result-wide, and that long feeds the background.
        val pill = methodByString(classes, "tab_bar_favorites")
        val pillInsns = pill.instructions()
        val pillTint = pillInsns.indexOfFirst { it.isTint() }
        assertEquals(1, pillInsns.count { it.isTint() }, "pill: exactly one tint")
        val colorCall = pillInsns[pillTint - 2]
        assertTrue(
            (colorCall.opcode == Opcode.INVOKE_STATIC || colorCall.opcode == Opcode.INVOKE_STATIC_RANGE) && colorCall.ref()!!.let {
                it.returnType == "J" && it.params().let { p -> p.size == 2 && p[0] == "I" }
            },
            "pill: tint follows the colorResource call",
        )
        assertEquals(Opcode.MOVE_RESULT_WIDE, pillInsns[pillTint - 1].opcode, "pill: tint follows move-result-wide")
        val pillRegister = assertTintAt(pillInsns, pillTint, "pill")
        assertEquals((pillInsns[pillTint - 1] as OneRegisterInstruction).registerA, pillRegister, "pill: tinted register")
        val pillBackground = pillInsns[pillTint + 2]
        assertTrue(pillBackground.isBackground(), "pill: the tinted long feeds the background call")
        assertEquals(pillRegister, (pillBackground as FiveRegisterInstruction).registerD, "pill: background colour register")

        // Button: tint before the first background call only; the indicator's call stays stock.
        val button = methodByString(classes, "specialHighlight")
        val buttonInsns = button.instructions()
        val backgrounds = buttonInsns.indices.filter { buttonInsns[it].isBackground() }
        assertTrue(backgrounds.size >= 2, "button: background calls ${backgrounds.size}")
        assertEquals(1, buttonInsns.count { it.isTint() }, "button: exactly one tint")
        val first = backgrounds.first()
        val buttonRegister = assertTintAt(buttonInsns, first - 2, "button")
        val skipping = branchTargets(buttonInsns).filter { it in (first - 1)..first }
        assertTrue(skipping.isEmpty(), "button: branches land between the tint and the background call: $skipping")
        assertEquals(
            buttonRegister,
            (buttonInsns[first] as FiveRegisterInstruction).registerD,
            "button: first background reads the tinted long",
        )
        for (later in backgrounds.drop(1)) {
            assertTrue(!buttonInsns[later - 2].isTint(), "button: background call $later is not tinted")
        }

        // Frosted glass: each stock shadow call is routed through FrostedGlass with the stock registers,
        // its result keeps the stock register and is cast back to the shadow's Modifier type.
        val stock = patchedApkClasses(apk)
        val stockPill = methodByString(stock, "tab_bar_favorites").instructions()
        val stockButton = methodByString(stock, "specialHighlight").instructions()
        assertTrue(classes.any { it.type == SOFASCORE_FROSTED_GLASS }, "FrostedGlass merged")
        assertEquals("sofascore.glass_navigation_bar_blur", FROSTED_GLASS.id)
        val (stockShadow, _) = assertFrostedShadow(stockPill, pillInsns, "pillShadow", "pill")
        val (buttonShadow, castRegister) = assertFrostedShadow(stockButton, buttonInsns, "buttonShadow", "button")
        assertEquals(stockShadow.toString(), buttonShadow.toString(), "same shadow method")
        // Button: the colour long the background reads is still the stock pair (the check-cast does not touch it).
        val stockFirst = stockButton.indices.first { stockButton[it].isBackground() }
        val stockColour = (stockButton[stockFirst] as FiveRegisterInstruction).registerD
        assertTrue(castRegister != stockColour && castRegister != stockColour + 1, "button: the cast leaves the colour long alone")

        // The extension's app-method stubs call Sofascore's Compose code.
        val frosted = classes.single { it.type == SOFASCORE_FROSTED_GLASS }
        val shadowStub = frosted.method("shadow").instructions()
        val shadowCall = shadowStub.first { it.opcode == Opcode.INVOKE_STATIC }.ref()!!
        assertEquals(stockShadow.toString(), shadowCall.toString(), "shadow stub calls the stock shadow")
        assertEquals(stockShadow.returnType, shadowStub.first().let { (it as ReferenceInstruction).reference.toString() }, "shadow stub casts the Modifier")

        val drawBehindCall = frosted.method("drawBehind").instructions().first { it.opcode == Opcode.INVOKE_STATIC }.ref()!!
        assertEquals(listOf(stockShadow.returnType, "Lkotlin/jvm/functions/Function1;"), drawBehindCall.params(), "drawBehind shape")
        // The patch-time drawBehind anchors (same predicates as the patch) each match exactly once on the
        // stock 26.12.07 dex, and the factory they lead to is the one the stub calls.
        fun stockMatches(predicate: (Method, String) -> Boolean) =
            stock.flatMap { classDef -> classDef.methods.filter { predicate(it, classDef.type) } }
        val draws = stockMatches { method, owner -> method.parameterTypes.size == 1 && method.isDrawBehindNodeDraw(owner) }
        assertEquals(1, draws.size, "drawBehind node draw(): ${draws.map { it.definingClass }}")
        val draw = draws.single()
        assertEquals(draw.parameterTypes.single().toString(), draw.instructions()[2].ref()!!.definingClass, "drawContent of the scope")
        val creates = stockMatches { method, owner -> method.isDrawBehindElementCreate(draw.definingClass, owner) }
        assertEquals(1, creates.size, "drawBehind element create(): ${creates.map { it.definingClass }}")
        val factories = stockMatches { method, owner -> method.isDrawBehindFactory(creates.single().definingClass, owner) }
        assertEquals(1, factories.size, "drawBehind factory: ${factories.map { "${it.definingClass}->${it.name}" }}")
        val factory = factories.single()
        assertEquals(
            "${factory.definingClass}->${factory.name}${factory.parameterTypes.joinToString("", "(", ")")}${factory.returnType}",
            "${drawBehindCall.definingClass}->${drawBehindCall.name}${drawBehindCall.params().joinToString("", "(", ")")}${drawBehindCall.returnType}",
            "drawBehind stub calls the unique factory",
        )

        val canvasStub = frosted.method("nativeCanvas").instructions()
        assertEquals(draw.parameterTypes.single().toString(), (canvasStub[0] as ReferenceInstruction).reference.toString(), "nativeCanvas casts the DrawScope")
        val nativeCall = canvasStub.first { it.opcode == Opcode.INVOKE_STATIC }.ref()!!
        assertEquals("Landroid/graphics/Canvas;", nativeCall.returnType, "nativeCanvas ends in the Android canvas")
        val getter = canvasStub.first { it.opcode == Opcode.INVOKE_VIRTUAL }.ref()!!
        assertEquals(nativeCall.params().single(), getter.returnType, "the canvas getter returns what nativeCanvas takes")

        // The bar hands over itself (p0) and its ViewPager2 (p1); the rest of setupWithViewPager is stock.
        val navigation = "Lcom/sofascore/results/main/navigation/DynamicBottomNavigation;"
        val setupMethod = classes.single { it.type == navigation }.method("setupWithViewPager")
        val setupInsns = setupMethod.instructions()
        val setup = setupInsns.first()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, setup.opcode, "setup: attach first")
        assertEquals("attach", setup.ref()!!.name, "setup: attach")
        assertEquals(SOFASCORE_FROSTED_GLASS, setup.ref()!!.definingClass, "setup: FrostedGlass.attach")
        assertEquals(2, (setup as RegisterRangeInstruction).registerCount, "setup: this and the pager")
        assertEquals(setupMethod.implementation!!.registerCount - 2, setup.startRegister, "setup: attach reads p0 .. p1")
        val stockSetup = stock.single { it.type == navigation }.method("setupWithViewPager")
        assertEquals(stockSetup.implementation!!.registerCount, setupMethod.implementation!!.registerCount, "setup: register count")
        assertEquals(stockSetup.instructions().map { it.describe() }, setupInsns.drop(1).map { it.describe() }, "setup: stock after attach")

        // Both switches are in the Patch settings registry.
        val registry = classes.single { it.type == "Lapp/template/extension/hevalcontrols/Registry;" }
            .methods.single { it.name == "encoded" }.instructions()
        val encoded = registry.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.joinToString("\n")
        for (id in listOf(GLASS_NAVIGATION_BAR.id, FROSTED_GLASS.id)) {
            // Whole id only: the glass id is a prefix of the frosted one.
            assertTrue(Regex("""(^|\W)${Regex.escape(id)}(\W|$)""").containsMatchIn(encoded), "registry has $id")
        }
    }

    /**
     * The stock shadow call of [stock] became FrostedGlass.[hook] in [patched] at the same place with
     * the same registers, followed by the stock move-result-object and a check-cast to the Modifier type.
     * Returns the stock shadow method and its result register.
     */
    private fun assertFrostedShadow(stock: List<Instruction>, patched: List<Instruction>, hook: String, label: String): Pair<MethodReference, Int> {
        val stockIndex = stock.indices.single { index ->
            stock[index].opcode == Opcode.INVOKE_STATIC && stock[index].ref()!!.let {
                it.params().let { p -> p.size == 5 && p[1] == "F" && p[3] == "Z" && p[4] == "I" }
            } && stock.indices.first { stock[it].isBackground() } > index
        }
        val stockCall = stock[stockIndex] as FiveRegisterInstruction
        val hooks = patched.indices.filter { patched[it].ref()?.let { r -> r.definingClass == SOFASCORE_FROSTED_GLASS && r.name == hook } == true }
        assertEquals(listOf(stockIndex), hooks, "$label: one $hook call where the stock shadow was")
        val call = patched[stockIndex] as FiveRegisterInstruction
        assertEquals(
            listOf(stockCall.registerC, stockCall.registerD, stockCall.registerE, stockCall.registerF, stockCall.registerG),
            listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG),
            "$label: $hook gets the stock shadow registers",
        )
        val stockResult = (stock[stockIndex + 1] as OneRegisterInstruction).registerA
        assertEquals(Opcode.MOVE_RESULT_OBJECT, patched[stockIndex + 1].opcode, "$label: result")
        assertEquals(stockResult, (patched[stockIndex + 1] as OneRegisterInstruction).registerA, "$label: stock result register")
        val cast = patched[stockIndex + 2]
        assertEquals(Opcode.CHECK_CAST, cast.opcode, "$label: result cast back")
        assertEquals(stockResult, (cast as OneRegisterInstruction).registerA, "$label: cast register")
        val shadow = (stock[stockIndex] as ReferenceInstruction).reference as MethodReference
        assertEquals(shadow.returnType, (cast as ReferenceInstruction).reference.toString(), "$label: cast to Modifier")
        val next = patched[stockIndex + 3]
        assertTrue(next.opcode == stock[stockIndex + 2].opcode || next.isTint(), "$label: stock code (or the tint) continues after the cast")
        return shadow to stockResult
    }
}
