import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "app.pinya.mango"
private const val CACHED_PRO = "billing_cached_is_pro"

class MangoSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.billingClient(): ClassDef = single { cls ->
        cls.methods.any { method ->
            method.name == "<clinit>" && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == CACHED_PRO
            } == true
        }
    }

    @Test
    fun `Enable Premium forces the Pro seed and the license check is skipped`() {
        val root = repoRoot()
        val apk = File(root, "apks/mango/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "1.74",
            patchNames = setOf("Enable Premium", "Disable license check", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"

        // The Pro seed after the billing state Set.contains is forced true.
        val client = classes.billingClient()
        val ctor = client.methods.single { it.name == "<init>" && it.parameterTypes.size == 2 }
        val insns = ctor.implementation!!.instructions.toList()
        val at = insns.indexOfFirst {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_INTERFACE && call?.name == "contains" && call.returnType == "Z"
        }
        assertTrue(at > 0, "${client.type}.<init> has no Set.contains\n$diagnostics")
        val move = insns[at + 1]
        val forced = insns[at + 2]
        val register = (move as OneRegisterInstruction).registerA
        assertTrue(
            move.opcode == Opcode.MOVE_RESULT && forced is NarrowLiteralInstruction &&
                forced.opcode == Opcode.CONST_4 && forced.narrowLiteral.toInt() == 1 &&
                (forced as OneRegisterInstruction).registerA == register,
            "${client.type}.<init> does not force the Pro seed; got ${insns.drop(at).take(3).map { it.opcode }}\n$diagnostics",
        )

        // Issue #145: the purchase query writes Boolean.valueOf(hasPurchase) into the same Pro flow, which
        // undid the seed for a free user. Every such write now stores Boolean.TRUE.
        // 1.68 stores an unrelated boolean between the seed register and the flow, so look for the
        // Boolean.valueOf that consumes the seed register first, then the next iput-object.
        val seedAt = (at + 3..insns.lastIndex).first {
            val call = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
            insns[it].opcode == Opcode.INVOKE_STATIC && call?.definingClass == "Ljava/lang/Boolean;" && call.name == "valueOf"
        }
        val flowField = (insns.drop(seedAt + 1).take(6).first { it.opcode == Opcode.IPUT_OBJECT } as ReferenceInstruction).reference as FieldReference
        fun Instruction.isFlowRead() = opcode == Opcode.IGET_OBJECT && ((this as ReferenceInstruction).reference as? FieldReference) == flowField
        fun Instruction.isBooleanValueOf() = (this as? ReferenceInstruction)?.reference.let {
            opcode == Opcode.INVOKE_STATIC && it is MethodReference && it.definingClass == "Ljava/lang/Boolean;" && it.name == "valueOf"
        }
        var forcedWrites = 0
        for (cls in classes) for (method in cls.methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            for (i in code.indices.filter { code[it].isFlowRead() }) {
                // 1.70 computes the Boolean.valueOf before reading the flow field, so look on both sides.
                // Only count a valueOf whose result reaches the (Object, Object)Z setter of the very flow the
                // read loaded: the setter comes after the read, its receiver is the read's register, and
                // neither that register nor the value register is rewritten before it. The patch inserts one
                // sget-object at v + 2 (the forced TRUE), so the window is one wider than in the patch and
                // the value register is checked from v + 3.
                val flowReg = (code[i] as OneRegisterInstruction).registerA
                fun rewritten(reg: Int, from: Int, to: Int) = (from until to).any {
                    code[it].opcode.setsRegister() && code[it] is OneRegisterInstruction && (code[it] as OneRegisterInstruction).registerA == reg
                }
                val valueOf = (maxOf(0, i - 8)..minOf(code.lastIndex, i + 8)).firstOrNull { v ->
                    if (!code[v].isBooleanValueOf() || code.getOrNull(v + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) return@firstOrNull false
                    val reg = (code[v + 1] as OneRegisterInstruction).registerA
                    (maxOf(v + 3, i + 1)..minOf(code.lastIndex, maxOf(v, i) + 7)).any { s ->
                        val c = (code[s] as? ReferenceInstruction)?.reference as? MethodReference
                        val invoke = code[s] as? FiveRegisterInstruction
                        invoke != null && code[s].opcode == Opcode.INVOKE_VIRTUAL && c != null &&
                            c.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") &&
                            c.returnType == "Z" && invoke.registerC == flowReg && invoke.registerE == reg &&
                            !rewritten(flowReg, i + 1, s) && !rewritten(reg, v + 3, s)
                    }
                } ?: continue
                val move = code[valueOf + 1]
                val next = code[valueOf + 2]
                val field = ((next as? ReferenceInstruction)?.reference as? FieldReference)
                assertTrue(
                    next.opcode == Opcode.SGET_OBJECT && field?.name == "TRUE" && field.definingClass == "Ljava/lang/Boolean;" &&
                        (next as OneRegisterInstruction).registerA == (move as OneRegisterInstruction).registerA,
                    "${cls.type}->${method.name}: a write of Boolean.valueOf into the Pro flow is not forced to TRUE\n$diagnostics",
                )
                forcedWrites++
            }
        }
        assertTrue(forcedWrites >= 1, "no forced Pro flow write found\n$diagnostics")

        // Disable license check.
        val licenseClient = classes.single { it.type == "Lcom/pairip/licensecheck/LicenseClient;" }
        val checkLicense = licenseClient.methods.singleOrNull {
            it.name == "checkLicense" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                it.returnType == "V" && it.implementation != null
        } ?: error("LicenseClient.checkLicense(Context) not found")
        assertReturnsEarlyVoid(checkLicense, "LicenseClient.checkLicense(Context)", diagnostics)

        // Disable telemetry: Analytics (deactivated TRUE, ad id FALSE, register-matched), Crashlytics getter and
        // Sessions override are forced off; Performance is not bundled.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)
    }
}
