import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * "External download manager" on Firefox Focus 162.0.2: in DownloadsFeature.processDownload the
 * shouldForwardToThirdParties() result is overwritten with true right after it is unboxed, and nothing else
 * in the method changes.
 */
class FirefoxFocusDownloadsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.shape(): String = buildString {
        append(opcode.name)
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
        if (this@shape is OneRegisterInstruction) append(" v").append(registerA)
    }

    private fun processDownload(classes: List<ClassDef>): Method = classes.flatMap { it.methods }.single { m ->
        val strings = m.implementation?.instructions
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }?.toSet().orEmpty()
        "SHOULD_APP_DOWNLOAD_PROMPT_DIALOG" in strings && "KEY_APP_LIST" in strings && m.returnType == "V"
    }

    @Test
    fun `Focus downloads offer the app chooser`() {
        val root = repoRoot()
        val apk = File(root, "apks/firefox-focus/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "org.mozilla.focus",
            version = "162.0.2",
            patchNames = setOf("External download manager"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val patched = processDownload(classes).implementation!!.instructions.toList()
        val stock = processDownload(patchedApkClasses(apk)).implementation!!.instructions.toList()

        assertEquals(stock.size + 1, patched.size, "exactly one instruction is added")
        val unbox = stock.indices.single {
            val ref = (stock[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/lang/Boolean;" && ref.name == "booleanValue" &&
                ((stock[it - 3] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "invoke"
        }
        val gateRegister = (stock[unbox + 1] as OneRegisterInstruction).registerA
        assertEquals(Opcode.MOVE_RESULT, stock[unbox + 1].opcode)

        val forced = patched[unbox + 2]
        assertEquals(Opcode.CONST_4, forced.opcode, "the gate is not forced")
        assertEquals(gateRegister, (forced as OneRegisterInstruction).registerA, "forced register is not the gate's")
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral, "the gate is not forced true")

        // The next instructions still test the same register for the chooser.
        assertTrue(
            patched.drop(unbox + 3).take(12).any { it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA == gateRegister },
            "the forced register is not the one the chooser branch tests",
        )
        assertEquals(stock.take(unbox + 2).map { it.shape() }, patched.take(unbox + 2).map { it.shape() }, "stock head changed")
        assertEquals(stock.drop(unbox + 2).map { it.shape() }, patched.drop(unbox + 3).map { it.shape() }, "stock tail changed")
    }
}
