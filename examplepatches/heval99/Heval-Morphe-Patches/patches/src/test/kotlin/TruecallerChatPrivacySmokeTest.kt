import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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

private const val CHAT_PKG = "com.truecaller"
private const val TYPING_FEATURE = "truecaller.hide_typing_status"
private const val READ_FEATURE = "truecaller.private_read_receipts"
private const val TYPING_KIND = "Lcom/truecaller/api/services/messenger/v1/models/input/InputUserTypingKind;"
private const val REPORT_TYPE = "Lcom/truecaller/api/services/messenger/v1/models/input/InputReportType;"
private const val SEND_RESULT_TYPE = "Lcom/truecaller/messaging/transport/im/SendResult;"

/**
 * Focused test of "Hide typing status" and "Private read receipts" on Truecaller 26.49.9: each sender
 * starts with a Heval gate whose off-branch lands on the untouched stock body; the typing sender answers
 * null while on, the report sender answers SUCCESS for every report type except RECEIVED.
 */
class TruecallerChatPrivacySmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)

    private fun Instruction.shape(): String = buildString {
        append(opcode.name)
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
    }

    /** Index of the instruction a branch at [from] jumps to, from code-unit offsets. */
    private fun branchTarget(insns: List<Instruction>, from: Int): Int {
        val starts = insns.runningFold(0) { acc, i -> acc + i.codeUnits }
        val target = starts[from] + (insns[from] as OffsetInstruction).codeOffset
        return starts.indexOf(target).also { assertTrue(it >= 0, "branch at $from lands mid-instruction") }
    }

    /** The gate prefix: const-string v0 id, isEnabled/range {v0}, move-result v0, if-eqz v0. Returns the if-eqz index. */
    private fun assertGate(insns: List<Instruction>, feature: String, label: String): Int {
        assertEquals(Opcode.CONST_STRING, insns[0].opcode, "$label: no gate")
        assertEquals(feature, ((insns[0] as ReferenceInstruction).reference as StringReference).string, "$label: gate id")
        assertEquals(0, (insns[0] as OneRegisterInstruction).registerA, "$label: gate scratch is not v0")
        val call = insns[1] as RegisterRangeInstruction
        val ref = (insns[1] as ReferenceInstruction).reference as MethodReference
        assertTrue(insns[1].opcode == Opcode.INVOKE_STATIC_RANGE && call.startRegister == 0 && call.registerCount == 1 &&
            ref.definingClass == HEVAL_SETTINGS_CLASS && ref.name == "isEnabled", "$label: gate does not ask HevalSettings.isEnabled")
        assertTrue(insns[2].opcode == Opcode.MOVE_RESULT && (insns[2] as OneRegisterInstruction).registerA == 0, "$label: gate result")
        assertTrue(insns[3].opcode == Opcode.IF_EQZ && (insns[3] as OneRegisterInstruction).registerA == 0, "$label: gate branch")
        return 3
    }

    @Test
    fun `Typing and read-report senders are gated by their Patch settings switches`() {
        val root = repoRoot()
        val apk = File(root, "apks/truecaller/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = CHAT_PKG,
            version = "26.49.9",
            patchNames = setOf("Hide typing status", "Private read receipts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val methods = classes.flatMap { it.methods }

        // --- Hide typing status ---
        val typing = methods.single { m ->
            m.returnType == "Ljava/lang/Object;" && m.params().size == 4 && m.params()[1] == "Z" && m.params()[2] == TYPING_KIND
        }
        val stockTyping = StockMethods.find(typing) ?: error("stock typing sender not found")
        val t = typing.instructions()
        val tBranch = assertGate(t, TYPING_FEATURE, "typing sender")
        assertTrue(t[4].opcode == Opcode.CONST_4 && (t[4] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            (t[4] as OneRegisterInstruction).registerA == 0, "typing sender: does not load null")
        assertTrue(t[5].opcode == Opcode.RETURN_OBJECT && (t[5] as OneRegisterInstruction).registerA == 0, "typing sender: does not return null")
        assertEquals(6, branchTarget(t, tBranch), "typing sender: off-branch does not reach the stock body")
        assertEquals(stockTyping.instructions().map { it.shape() }, t.drop(6).map { it.shape() }, "typing sender: stock body changed")

        // --- Private read receipts ---
        val report = methods.single { m ->
            m.returnType == SEND_RESULT_TYPE && (m.accessFlags and 0x8) == 0 && m.params().size == 4 && m.params()[0] == REPORT_TYPE &&
                m.params()[1] == "Ljava/lang/String;" && m.params()[2] == "Ljava/lang/Long;"
        }
        val stockReport = StockMethods.find(report) ?: error("stock report sender not found")
        val r = report.instructions()
        val rBranch = assertGate(r, READ_FEATURE, "report sender")
        val p1 = report.implementation!!.registerCount - 4 // this + 3 single-register parameters after p1
        assertTrue(r[4].opcode == Opcode.MOVE_OBJECT_FROM16 && (r[4] as TwoRegisterInstruction).registerA == 0 &&
            (r[4] as TwoRegisterInstruction).registerB == p1, "report sender: does not copy the report type (p1 = v$p1)")
        val received = (r[5] as ReferenceInstruction).reference as FieldReference
        assertTrue(r[5].opcode == Opcode.SGET_OBJECT && (r[5] as OneRegisterInstruction).registerA == 1 &&
            received.definingClass == REPORT_TYPE && received.name == "RECEIVED", "report sender: does not load RECEIVED into v1")
        assertTrue(r[6].opcode == Opcode.IF_EQ && (r[6] as TwoRegisterInstruction).registerA == 0 &&
            (r[6] as TwoRegisterInstruction).registerB == 1, "report sender: no if-eq type, RECEIVED")
        val success = (r[7] as ReferenceInstruction).reference as FieldReference
        assertTrue(r[7].opcode == Opcode.SGET_OBJECT && (r[7] as OneRegisterInstruction).registerA == 0 &&
            success.definingClass == SEND_RESULT_TYPE && success.name == "SUCCESS", "report sender: does not answer SUCCESS")
        assertTrue(r[8].opcode == Opcode.RETURN_OBJECT && (r[8] as OneRegisterInstruction).registerA == 0, "report sender: no return")
        assertEquals(9, branchTarget(r, rBranch), "report sender: off-branch does not reach the stock body")
        assertEquals(9, branchTarget(r, 6), "report sender: RECEIVED does not reach the stock body")
        assertEquals(stockReport.instructions().map { it.shape() }, r.drop(9).map { it.shape() }, "report sender: stock body changed")
    }
}
