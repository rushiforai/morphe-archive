import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.adguard.android"
private const val VERSION = "4.16.1"
private const val VERSION_CODE = 42421001

class AdGuardSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `AdGuard premium state is forced to a lifetime license`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Enable Premium"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = VERSION_CODE,
        )
        val methods = classes.flatMap { it.methods }
        val diagnostics = "emitted classes=${classes.size}, methods=${methods.size}"

        val helper = methods.firstOrNull { it.name == "getPaidLicense" }
        assertTrue(helper != null, "the injected getPaidLicense helper was not found ($diagnostics)")
        helper!!

        val helperInstructions = helper.instructions()
        assertTrue(
            helperInstructions.firstOrNull()?.opcode == Opcode.NEW_INSTANCE,
            "getPaidLicense does not construct the PaidLicense first ($diagnostics)",
        )
        assertTrue(
            helperInstructions.lastOrNull()?.opcode == Opcode.RETURN_OBJECT,
            "getPaidLicense does not return the PaidLicense ($diagnostics)",
        )

        val helperClass = helper.definingClass
        val callers = methods.filter { method ->
            method.instructions().any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == helperClass && reference.name == "getPaidLicense"
            }
        }
        assertTrue(
            callers.size >= 3,
            "expected getCachedPlusState, fetchAndUpdatePlusState and fetchPlusStateForPromo to call " +
                "the helper; found ${callers.size} caller(s) ($diagnostics)",
        )

        val returningCallers = callers.filter { method ->
            val instructions = method.instructions()
            instructions.getOrNull(0)?.opcode == Opcode.INVOKE_STATIC &&
                instructions.getOrNull(1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                instructions.getOrNull(2)?.opcode == Opcode.RETURN_OBJECT
        }
        assertTrue(
            returningCallers.size >= 3,
            "expected at least three methods to return the helper immediately; found " +
                "${returningCallers.size} ($diagnostics)",
        )

        val setter = methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.instructions().getOrNull(0)?.opcode == Opcode.INVOKE_STATIC &&
                method.instructions().getOrNull(1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
        assertTrue(
            setter != null,
            "the one-argument setPlusState overload does not overwrite its state with the helper " +
                "($diagnostics)",
        )
    }
}
