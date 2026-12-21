import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val EXTRAS_PKG = "com.samsung.android.honeyboard"
private const val EXTRAS_HEVAL_SETTINGS = "Lapp/template/extension/hevalcontrols/HevalSettings;"
private const val LAB_ID = "samsungkeyboard.keyboard_lab"
private const val LAB_HELPER = "morpheHevalKeyboardLab"
private const val LAB_PACKAGE = "Lcom/samsung/android/honeyboard/settings/developeroptions/"
private const val LAB_ACTIVITY = "${LAB_PACKAGE}KeyboardDeveloperOptions;"
private const val ABOUT_BASE = "Lcom/samsung/android/honeyboard/settings/aboutsamsungkeyboard/CommonAboutHoneyBoardFragment;"

class SamsungKeyboardExtrasSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.str() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.fieldKey() = ((this as? ReferenceInstruction)?.reference as? FieldReference)?.let { "${it.definingClass}->${it.name}:${it.type}" }
    private fun Instruction.reg() = (this as OneRegisterInstruction).registerA
    private fun Method.params() = parameterTypes.map(CharSequence::toString)
    private fun Method.key() = "$definingClass->$name(${params().joinToString("")})$returnType"

    /** Opcode, registers, reference and literal: equal for the same instruction in the stock and the patched method. */
    private fun Instruction.signature(): String {
        val regs = buildList {
            if (this@signature is OneRegisterInstruction) add(registerA)
            if (this@signature is TwoRegisterInstruction) add(registerB)
            if (this@signature is ThreeRegisterInstruction) add(registerC)
            if (this@signature is FiveRegisterInstruction) addAll(listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount))
            if (this@signature is RegisterRangeInstruction) addAll(startRegister until startRegister + registerCount)
        }
        val literal = (this as? NarrowLiteralInstruction)?.narrowLiteral
        return "${opcode.name} $regs ${(this as? ReferenceInstruction)?.reference} $literal"
    }

    /** The patched code without the inserted helper calls equals the stock code (so no stock register was clobbered). */
    private fun assertOnlyHelperInserted(patched: Method, stock: Method, owner: String, label: String): Int {
        val code = patched.instructions()
        val kept = mutableListOf<Instruction>()
        var calls = 0
        var i = 0
        while (i < code.size) {
            val ref = code[i].ref()
            if (ref != null && ref.definingClass == owner && ref.name == LAB_HELPER) {
                // The helper takes the flag the instruction before read, and hands the answer back in the same register.
                assertEquals(Opcode.INVOKE_STATIC_RANGE, code[i].opcode, "$label: helper call shape")
                assertEquals(Opcode.SGET_BOOLEAN, code[i - 1].opcode, "$label: the helper does not follow a flag read")
                val r = code[i - 1].reg()
                assertEquals(r, (code[i] as RegisterRangeInstruction).startRegister, "$label: the helper gets another register")
                assertEquals(1, (code[i] as RegisterRangeInstruction).registerCount, "$label: the helper gets more than the flag")
                assertEquals(Opcode.MOVE_RESULT, code[i + 1].opcode, "$label: the helper's answer is not kept")
                assertEquals(r, code[i + 1].reg(), "$label: the answer goes to another register")
                calls++
                i += 2
                continue
            }
            kept += code[i]
            i++
        }
        assertEquals(stock.instructions().map { it.signature() }, kept.map { it.signature() }, "$label: stock code changed besides the helper calls")
        return calls
    }

    /** A `(Z)Z` Patch settings helper: gate on the Lab id, `const/4 1`, return, then `return p0` as the stock path. */
    private fun assertTrueHelper(owner: ClassDef, label: String) {
        val helper = owner.methods.single { it.name == LAB_HELPER && it.returnType == "Z" && it.params() == listOf("Z") }
        val code = helper.instructions()
        assertEquals(LAB_ID, code[0].str(), "$label helper: wrong gate id")
        assertTrue(code[1].ref()?.let { it.definingClass == EXTRAS_HEVAL_SETTINGS && it.name == "isEnabled" } == true, "$label helper: no isEnabled call")
        assertEquals(Opcode.MOVE_RESULT, code[2].opcode)
        assertEquals(Opcode.IF_EQZ, code[3].opcode)
        assertEquals(1, (code[4] as NarrowLiteralInstruction).narrowLiteral, "$label helper does not answer true")
        assertEquals(Opcode.RETURN, code[5].opcode)
        assertEquals(Opcode.RETURN, code[6].opcode, "$label helper has no stock path")
        assertEquals(helper.implementation!!.registerCount - 1, code[6].reg(), "$label helper stock path is not p0")
    }

    @Test
    fun `Samsung Keyboard extras patches emit their hooks`() {
        val root = repoRoot()
        val apk = File(root, "apks/samsungkeyboard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = EXTRAS_PKG,
            version = "5.9.50.48",
            versionCode = 595048400,
            patchNames = setOf("Patch settings", "Keyboard Lab"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        val stockByType = patchedApkClasses(apk).associateBy { it.type }
        fun stockOf(m: Method) = stockByType.getValue(m.definingClass).methods.single { it.name == m.name && it.params() == m.params() && it.returnType == m.returnType }
        fun onCreate(c: ClassDef) = c.methods.singleOrNull { it.name == "onCreate" && it.params() == listOf("Landroid/os/Bundle;") && it.implementation != null }

        // --- 1. The Lab's onCreate: the build-type flag it finishes on reads true through the helper ---
        val lab = onCreate(byType.getValue(LAB_ACTIVITY))!!
        val stockLab = stockOf(lab).instructions()
        val gate = stockLab.indices.first { stockLab[it].opcode == Opcode.SGET_BOOLEAN && stockLab[it + 1].opcode == Opcode.IF_NEZ }
        assertEquals("finish", stockLab[gate + 2].ref()?.name, "stock Lab does not finish after its flag")
        val flag = stockLab[gate].fieldKey()!!
        assertEquals(1, assertOnlyHelperInserted(lab, stockOf(lab), LAB_ACTIVITY, "Lab onCreate"), "Lab onCreate: helper calls")
        lab.instructions().let { code ->
            assertEquals(flag, code[gate].fieldKey())
            assertEquals(LAB_HELPER, code[gate + 1].ref()?.name, "Lab onCreate: no helper right after the flag")
            assertEquals(Opcode.IF_NEZ, code[gate + 3].opcode, "Lab onCreate: the branch no longer follows the helper")
            assertEquals(code[gate].reg(), code[gate + 3].reg(), "Lab onCreate: the branch tests another register")
        }
        assertTrueHelper(byType.getValue(LAB_ACTIVITY), "Lab")

        // --- 2. The Lab's test pages: every read of the flag in onCreate goes through the helper ---
        val pages = classes.filter { it.type.startsWith(LAB_PACKAGE) && it.type != LAB_ACTIVITY && it.type in stockByType }
            .mapNotNull { c -> onCreate(c)?.takeIf { m -> stockOf(m).instructions().any { it.opcode == Opcode.SGET_BOOLEAN && it.fieldKey() == flag } } }
        assertEquals(7, pages.size, "Lab test pages: ${pages.map { it.definingClass }}")
        assertTrue(pages.any { it.definingClass == "${LAB_PACKAGE}SpaceCursorControlSpeedTuningTestActivity;" }, "the space cursor speed tuning page is not opened up")
        for (page in pages) {
            val stockReads = stockOf(page).instructions().count { it.opcode == Opcode.SGET_BOOLEAN && it.fieldKey() == flag }
            assertEquals(stockReads, assertOnlyHelperInserted(page, stockOf(page), page.definingClass, page.key()), "${page.key()}: not every flag read filtered")
            assertTrueHelper(byType.getValue(page.definingClass), page.definingClass)
        }

        // --- 3. About Samsung Keyboard (phone and split pages): the five-tap listener's flag reads true ---
        val about = classes.filter { it.superclass == ABOUT_BASE }.flatMap { c -> c.methods.filter { it.name == "onCreateView" && it.implementation != null } }
            .filter { m -> stockOf(m).instructions().any { it.opcode == Opcode.SGET_BOOLEAN && it.fieldKey() == flag } }
        assertEquals(2, about.size, "About pages: ${about.map { it.key() }}")
        for (view in about) {
            assertEquals(1, assertOnlyHelperInserted(view, stockOf(view), view.definingClass, view.key()), "${view.key()}: helper calls")
            val code = view.instructions()
            val read = code.indices.single { code[it].opcode == Opcode.SGET_BOOLEAN && code[it].fieldKey() == flag }
            assertEquals(Opcode.IF_EQZ, code[read + 3].opcode, "${view.key()}: the listener branch no longer follows the helper")
            assertEquals(code[read].reg(), code[read + 3].reg(), "${view.key()}: the branch tests another register")
            assertTrue(code.drop(read + 4).take(5).any { it.ref()?.name == "setOnClickListener" }, "${view.key()}: the guarded code is not the tap listener")
            assertTrueHelper(byType.getValue(view.definingClass), view.definingClass)
        }

        // --- 4. The Galaxy Store QA server item adds nothing while the Lab switch is on ---
        val qa = classes.filter { it.type.startsWith(LAB_PACKAGE) }.flatMap { it.methods }
            .filter { m -> m.returnType == "V" && m.parameterTypes.isEmpty() && m.instructions().any { it.str() == "galaxy_apps_qa_server_mode" } }
        assertEquals(1, qa.size, "QA server builders: ${qa.map { it.key() }}")
        qa.single().instructions().let { code ->
            assertEquals(LAB_ID, code[0].str(), "QA item: wrong gate id")
            assertTrue(code[1].ref()?.let { it.definingClass == EXTRAS_HEVAL_SETTINGS && it.name == "isEnabled" } == true, "QA item: no isEnabled call")
            assertEquals(Opcode.MOVE_RESULT, code[2].opcode)
            assertEquals(Opcode.IF_EQZ, code[3].opcode)
            assertEquals(Opcode.RETURN_VOID, code[4].opcode, "QA item: no early return")
            assertEquals(stockOf(qa.single()).instructions().map { it.signature() }, code.drop(5).map { it.signature() }, "QA item: stock code changed after the gate")
        }

        // --- 5. The About click listener's "already unlocked" read answers false, so the taps reopen the Lab ---
        val listeners = classes.filter { it.type.startsWith(ABOUT_BASE.removeSuffix(";") + "$") && "Landroid/view/View\$OnClickListener;" in it.interfaces }
            .flatMap { c -> c.methods.filter { it.name == "onClick" && it.implementation != null } }
            .filter { m -> m.instructions().any { it.ref()?.name == "morpheHevalKeyboardLabAgain" } }
        assertEquals(1, listeners.size, "About click listeners with the re-entry helper: ${listeners.map { it.key() }}")
        val click = listeners.single()
        val stockClick = stockOf(click).instructions()
        val code = click.instructions()
        val get = stockClick.indices.single { stockClick[it].ref()?.name == "getBoolean" }
        assertEquals("use_developer_options", stockClick.subList(0, get).last { it.str() != null }.str(), "stock listener reads another key")
        assertEquals(Opcode.IF_EQZ, stockClick[get + 2].opcode)
        assertEquals(Opcode.RETURN_VOID, stockClick[get + 3].opcode, "stock listener does not stop when unlocked")
        val r = stockClick[get + 1].reg()
        assertEquals("morpheHevalKeyboardLabAgain", code[get + 2].ref()?.name, "listener: helper not right after the read")
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[get + 2].opcode)
        assertEquals(r, (code[get + 2] as RegisterRangeInstruction).startRegister, "listener: helper gets another register")
        assertEquals(1, (code[get + 2] as RegisterRangeInstruction).registerCount)
        assertEquals(Opcode.MOVE_RESULT, code[get + 3].opcode)
        assertEquals(r, code[get + 3].reg(), "listener: answer goes to another register")
        assertEquals(stockClick.map { it.signature() }, (code.take(get + 2) + code.drop(get + 4)).map { it.signature() }, "listener: stock code changed")
        click.definingClass.let { owner ->
            val helper = byType.getValue(owner).methods.single { it.name == "morpheHevalKeyboardLabAgain" && it.returnType == "Z" && it.params() == listOf("Z") }
            val h = helper.instructions()
            assertEquals(LAB_ID, h[0].str(), "re-entry helper: wrong gate id")
            assertTrue(h[1].ref()?.let { it.definingClass == EXTRAS_HEVAL_SETTINGS && it.name == "isEnabled" } == true, "re-entry helper: no isEnabled call")
            assertEquals(Opcode.IF_EQZ, h[3].opcode)
            assertEquals(0, (h[4] as NarrowLiteralInstruction).narrowLiteral, "re-entry helper does not answer false")
            assertEquals(Opcode.RETURN, h[5].opcode)
            assertEquals(helper.implementation!!.registerCount - 1, h[6].reg(), "re-entry helper stock path is not p0")
        }

        // --- Patch settings lists the switch ---
        val registry = byType.getValue("Lapp/template/extension/hevalcontrols/Registry;").methods.single { it.name == "encoded" }.instructions()[0].str()!!
        assertTrue(LAB_ID in registry, "$LAB_ID is not registered in Patch settings")
    }
}
