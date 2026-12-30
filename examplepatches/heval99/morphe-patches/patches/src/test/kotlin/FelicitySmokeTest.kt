import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PREFS = "Ldev/spght/encryptedprefs/EncryptedSharedPreferences;"

/**
 * "Enable Premium" on Felicity 0.0.37_alpha-play: EncryptedSharedPreferences.getDecryptedObject(key) returns Boolean.TRUE
 * when key equals "is_full_version_" (so getBoolean answers true) and otherwise runs its unchanged stock body. The scratch
 * register must be a local, not p0/p1 (getBoolean, with no locals, failed verification on the emulator).
 */
class FelicitySmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.shape(): String = buildString {
        append(opcode.name)
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
    }

    @Test
    fun `Enable Premium answers TRUE for the full-version key only`() {
        val root = repoRoot()
        val apk = File(root, "apks/felicity/base.apk")
        assumeTrue(apk.exists(), "skipping: ${apk.path} not present")
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "app.simple.felicity",
            version = "0.0.38_alpha-play",
            patchNames = setOf("Enable Premium"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val stock = patchedApkClasses(apk)
        fun read(from: List<com.android.tools.smali.dexlib2.iface.ClassDef>) =
            from.single { it.type == PREFS }.methods.single {
                it.name == "getDecryptedObject" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
        val method = read(classes)
        val insns = method.implementation!!.instructions.toList()
        val registers = method.implementation!!.registerCount
        val p0 = registers - 2 // p0 this, p1 key
        val p1 = registers - 1

        // const-string v0, "is_full_version_"
        assertEquals(Opcode.CONST_STRING, insns[0].opcode)
        assertEquals("is_full_version_", ((insns[0] as ReferenceInstruction).reference as StringReference).string)
        val tmp = (insns[0] as OneRegisterInstruction).registerA
        assertTrue(tmp < p0, "scratch v$tmp must be a local, not a parameter register (p0 = v$p0)")
        // invoke-virtual {v0, p1} String.equals
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[1].opcode)
        assertEquals("Ljava/lang/String;->equals(Ljava/lang/Object;)Z", (insns[1] as ReferenceInstruction).reference.toString())
        val call = insns[1] as FiveRegisterInstruction
        assertEquals(listOf(tmp, p1), listOf(call.registerC, call.registerD), "equals(key) compares the constant with p1")
        // move-result v0; if-eqz v0 -> stock; sget-object v0, Boolean.TRUE; return-object v0
        assertEquals(Opcode.MOVE_RESULT, insns[2].opcode)
        assertEquals(tmp, (insns[2] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, insns[3].opcode)
        assertEquals(tmp, (insns[3] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.SGET_OBJECT, insns[4].opcode)
        assertEquals("Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;", (insns[4] as ReferenceInstruction).reference.toString())
        assertEquals(tmp, (insns[4] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN_OBJECT, insns[5].opcode)
        assertEquals(tmp, (insns[5] as OneRegisterInstruction).registerA)

        // The branch lands on the first stock instruction, and the stock body follows unchanged.
        val stockInsns = read(stock).implementation!!.instructions.toList()
        val offsets = insns.runningFold(0) { at, insn -> at + insn.codeUnits }
        val branchTarget = offsets[3] + (insns[3] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction).codeOffset
        assertEquals(offsets[6], branchTarget, "if-eqz jumps to the stock body")
        // A nop may be added before the switch payload to keep it 4-byte aligned after the inserted code.
        fun body(list: List<Instruction>) = list.filter { it.opcode != Opcode.NOP }.map { it.shape() }
        assertEquals(body(stockInsns), body(insns.drop(6)), "getDecryptedObject stock body")
    }
}
