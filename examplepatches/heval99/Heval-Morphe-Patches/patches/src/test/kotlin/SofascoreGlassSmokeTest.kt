import app.template.patches.sofascore.layout.glass.GLASS_NAVIGATION_BAR
import app.template.patches.sofascore.layout.glass.SOFASCORE_GLASS_NAVIGATION_BAR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * Focused test of "Glass navigation bar" on Sofascore 26.11.23 (applied together with AMOLED black, the
 * theme whose surface_P colour the pill paints). The composables are found by their string literals, not
 * by R8 names.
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

    @Test
    fun `Glass navigation bar tints the pill and the first tab button and leaves their shadow stock`() {
        val root = repoRoot()
        val apk = File(root, "apks/sofascore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.sofascore.results",
            version = "26.11.23",
            patchNames = setOf("Glass navigation bar", "AMOLED black"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertTrue(classes.any { it.type == SOFASCORE_GLASS_NAVIGATION_BAR }, "extension class merged")
        assertEquals("sofascore.glass_navigation_bar", GLASS_NAVIGATION_BAR.id)
        val hooks = classes.filter { it.type != SOFASCORE_GLASS_NAVIGATION_BAR }.flatMap { it.methods }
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
    }
}
