import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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

private const val EXT = "Lapp/template/extension/brave/BrowserControls;"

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
    fun `constraints getter goes through the shared mapping before every return and the switch is set at app start`() {
        val root = repoRoot()
        // MORPHE_BRAVE_APK: run against another 1.101.66 build too (the Play/Mono build is a separate R8 run).
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.66",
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

        // 3. Before each stock return: invoke-static/range {vR .. vR} BrowserControls.mapConstraints(I)I and
        //    move-result vR, vR being the stock return register, so no other register is touched. Everything else
        //    is the stock code in the stock order.
        val stockInsns = stock.instructions()
        val insns = getter.instructions()
        val stockReturns = stockInsns.indices.filter { stockInsns[it].opcode == Opcode.RETURN }
        assertTrue(stockReturns.isNotEmpty(), "stock getter has a return")
        assertEquals(stockInsns.size + 2 * stockReturns.size, insns.size, "two instructions per return")

        // stock index -> patched index
        val map = IntArray(stockInsns.size)
        var p = 0
        stockInsns.forEachIndexed { s, stockInsn ->
            if (stockInsn.opcode == Opcode.RETURN) {
                val value = (stockInsn as OneRegisterInstruction).registerA
                val call = insns[p]
                assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode, "return $s: invoke-static/range")
                call as RegisterRangeInstruction
                assertEquals(value, call.startRegister, "return $s: maps the returned register")
                assertEquals(1, call.registerCount, "return $s: one argument")
                assertEquals("$EXT->mapConstraints(I)I", ReferenceUtil.getReferenceString(insns[p].methodRef()!!), "return $s: target")
                assertEquals(Opcode.MOVE_RESULT, insns[p + 1].opcode, "return $s: move-result")
                assertEquals(value, (insns[p + 1] as OneRegisterInstruction).registerA, "return $s: result back into v$value")
                p += 2
            }
            map[s] = p
            assertEquals(stockInsn.sig(), insns[p].sig(), "stock instruction $s unchanged")
            p++
        }

        // 4. Branches keep their stock meaning, except that a branch to a return now lands on the mapping.
        stockInsns.indices.filter { stockInsns[it] is OffsetInstruction }.forEach { s ->
            val stockTarget = target(stockInsns, s)
            val expected = if (stockInsns[stockTarget].opcode == Opcode.RETURN) map[stockTarget] - 2 else map[stockTarget]
            assertEquals(expected, target(insns, map[s]), "branch $s target")
        }

        // 5. App start switches the mapping on: the first instruction of SplitChromeApplication.onCreate, which
        //    writes no register.
        val onCreate = classes.single { it.type == "Lorg/chromium/chrome/browser/base/SplitChromeApplication;" }
            .method("onCreate", emptyList())
        val first = onCreate.instructions().first()
        assertEquals(Opcode.INVOKE_STATIC, first.opcode, "onCreate starts with the switch")
        assertEquals("$EXT->enableKeepToolbarVisible()V", ReferenceUtil.getReferenceString(first.methodRef()!!))
        val stockOnCreate = StockMethods.find(onCreate)!!.instructions().map { it.sig() }
        assertEquals(stockOnCreate, onCreate.instructions().drop(1).map { it.sig() }, "the rest of onCreate is stock")

        // 6. The extension's mapping is there, and nothing else in the app changed: every other method (the
        //    ComposedBrowserControlsVisibilityDelegate chain and the other constraint readers included) has its
        //    stock code and frame.
        val ext = classes.single { it.type == EXT }
        assertTrue(ext.methods.any { it.name == "mapConstraints" && it.implementation != null }, "mapConstraints present")
        assertTrue(ext.methods.any { it.name == "enableKeepToolbarVisible" && it.implementation != null })
        val changed = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { c ->
            c.methods.filter { m ->
                val s = StockMethods.find(m)
                s == null || s.implementation?.registerCount != m.implementation?.registerCount ||
                    s.instructions().map { it.sig() } != m.instructions().map { it.sig() }
            }.map { it.key() }
        }
        assertEquals(listOf(getter.key(), onCreate.key()).sorted(), changed.sorted(), "only the getter and onCreate changed")
    }
}
