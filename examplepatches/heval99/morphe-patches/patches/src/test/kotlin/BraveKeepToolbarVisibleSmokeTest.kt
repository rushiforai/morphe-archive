import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class BraveKeepToolbarVisibleSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.newsType(type: String) =
        opcode == Opcode.NEW_INSTANCE && ((this as ReferenceInstruction).reference as TypeReference).type == type

    /** Opcode, registers, literal and reference (no branch offsets): equal lists mean the same code. */
    private fun Instruction.sig(): String {
        val insn = this
        return buildString {
            append(insn.opcode)
            if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
            if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
            if (insn is ThreeRegisterInstruction) append(" c=").append(insn.registerC)
            if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
            if (insn is WideLiteralInstruction) append(" w=").append(insn.wideLiteral)
            if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
        }
    }

    /** Code-unit address of every instruction, so branch targets can be resolved to instruction indexes. */
    private fun addresses(insns: List<Instruction>): List<Int> =
        insns.runningFold(0) { at, insn -> at + insn.codeUnits }.dropLast(1)

    private fun target(insns: List<Instruction>, index: Int): Int {
        val at = addresses(insns)
        return at.indexOf(at[index] + (insns[index] as OffsetInstruction).codeOffset)
    }

    private fun Method.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    @Test
    fun `constraints getter maps BOTH to SHOWN before every return and nothing else changes`() {
        val root = repoRoot()
        val apk = File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.63",
            patchNames = setOf("Keep toolbar visible"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // 1. The helper class, found the way the patch finds it: the (IZ)V that creates OffsetTag and
        //    BrowserControlsOffsetTagModifications and calls the JNI proxy J.N.VIIOOZ.
        val helper = classes.single { c ->
            c.methods.any { m ->
                val insns = m.instructions()
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("I", "Z") &&
                    insns.any { it.newsType("Lorg/chromium/cc/input/OffsetTag;") } &&
                    insns.any { it.newsType("Lorg/chromium/cc/input/BrowserControlsOffsetTagModifications;") } &&
                    insns.any { it.methodRef()?.let { r -> r.definingClass == "LJ/N;" && r.name == "VIIOOZ" } == true }
            }
        }
        val getter = helper.methods.single { it.returnType == "I" && it.parameterTypes.isEmpty() }
        val stock = StockMethods.find(getter)
        assertNotNull(stock, "stock ${getter.key()} not found")
        stock!!
        assertChangedFromStock(getter, getter.key())

        // 2. Same frame as stock: the mapping uses no extra register.
        val registers = stock.implementation!!.registerCount
        assertEquals(registers, getter.implementation!!.registerCount, "register count unchanged")

        // 3. Before each stock return: add-int/lit8 vR, vR, -3; if-nez vR, :keep; const/4 vR, 0x1; return vR;
        //    :keep add-int/lit8 vR, vR, 3; then the stock return vR. vR is the stock return register, so no other
        //    register is touched. Everything else is the stock code in the stock order.
        val stockInsns = stock.instructions()
        val insns = getter.instructions()
        val stockReturns = stockInsns.indices.filter { stockInsns[it].opcode == Opcode.RETURN }
        assertTrue(stockReturns.isNotEmpty(), "stock getter has a return")
        assertEquals(stockInsns.size + 5 * stockReturns.size, insns.size, "five instructions per return")

        fun assertLit8(insn: Instruction, value: Int, literal: Int, what: String) {
            assertEquals(Opcode.ADD_INT_LIT8, insn.opcode, what)
            assertEquals(value, (insn as TwoRegisterInstruction).registerA, "$what: destination")
            assertEquals(value, insn.registerB, "$what: source")
            assertEquals(literal, (insn as NarrowLiteralInstruction).narrowLiteral, "$what: literal")
        }

        // stock index -> patched index
        val map = IntArray(stockInsns.size)
        var p = 0
        stockInsns.forEachIndexed { s, stockInsn ->
            if (stockInsn.opcode == Opcode.RETURN) {
                val value = (stockInsn as OneRegisterInstruction).registerA
                assertLit8(insns[p], value, -3, "return $s: subtract BOTH")
                val branch = insns[p + 1]
                assertEquals(Opcode.IF_NEZ, branch.opcode, "return $s: if-nez")
                assertEquals(value, (branch as OneRegisterInstruction).registerA, "return $s: if-nez tests the returned register")
                assertEquals(p + 4, target(insns, p + 1), "return $s: if-nez skips the SHOWN return")
                val shown = insns[p + 2]
                assertEquals(Opcode.CONST_4, shown.opcode, "return $s: const/4 SHOWN")
                assertEquals(value, (shown as OneRegisterInstruction).registerA)
                assertEquals(1, (shown as NarrowLiteralInstruction).narrowLiteral)
                assertEquals(Opcode.RETURN, insns[p + 3].opcode, "return $s: return SHOWN")
                assertEquals(value, (insns[p + 3] as OneRegisterInstruction).registerA)
                assertLit8(insns[p + 4], value, 3, "return $s: add BOTH back")
                p += 5
            }
            map[s] = p
            assertEquals(stockInsn.sig(), insns[p].sig(), "stock instruction $s unchanged")
            p++
        }

        // 4. Branches keep their stock meaning, except that a branch to a return now lands on the mapping.
        stockInsns.indices.filter { stockInsns[it] is OffsetInstruction }.forEach { s ->
            val stockTarget = target(stockInsns, s)
            val expected = if (stockInsns[stockTarget].opcode == Opcode.RETURN) map[stockTarget] - 5 else map[stockTarget]
            assertEquals(expected, target(insns, map[s]), "branch $s target")
        }

        // 5. Nothing else in the app changed: every other method (the ComposedBrowserControlsVisibilityDelegate
        //    chain and the other constraint readers included) has its stock code and frame.
        val changed = classes.flatMap { c ->
            c.methods.filter { m ->
                val s = StockMethods.find(m)
                s == null || s.implementation?.registerCount != m.implementation?.registerCount ||
                    s.instructions().map { it.sig() } != m.instructions().map { it.sig() }
            }.map { it.key() }
        }
        assertEquals(listOf(getter.key()), changed, "only the constraints getter changed")
    }
}
