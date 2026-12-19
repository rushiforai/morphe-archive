import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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

private const val PKG = "com.qqlabs.minimalistlauncher"
private const val FULL_VERSION = "full version"
private const val SETTER_LOG = "setting full version to "
private const val BRANCH_KEY = "bnc_tracking_state"

class MinimalistSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    private fun Method.strings() = implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }.orEmpty()

    private fun isGetter(method: Method) = method.returnType == "Z" &&
        method.parameterTypes.isEmpty() && FULL_VERSION in method.strings()

    private fun isSetter(method: Method) = method.returnType == "V" &&
        SETTER_LOG in method.strings() &&
        method.parameterTypes.map(CharSequence::toString).let { it.size == 2 && it[0] == "Z" }

    /** The Mixpanel opt-out flag reader, found like the patch: (String)V with both library strings. */
    private fun isOptOutReader(method: Method) = method.returnType == "V" &&
        method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
        method.strings().containsAll(listOf("Cannot read opt out flag from sharedPreferences.", "opt_out_"))

    /** The Branch tracking-state field, resolved like the patch from the constructor's preference load. */
    private fun branchTrackingField(classes: List<ClassDef>): FieldReference {
        val ctors = classes.flatMap { it.methods }.filter {
            it.name == "<init>" && it.parameterTypes.size == 1 && it.returnType == "V" && BRANCH_KEY in it.strings()
        }
        assertEquals(1, ctors.size, "Branch constructors: ${ctors.map { it.label() }}")
        val insns = ctors.single().instructions()
        val key = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == BRANCH_KEY }
        val result = (key + 1 until insns.size).first { insns[it].opcode == Opcode.MOVE_RESULT }
        val register = (insns[result] as OneRegisterInstruction).registerA
        val put = insns.drop(result + 1).first {
            it.opcode == Opcode.IPUT_BOOLEAN && (it as TwoRegisterInstruction).registerA == register
        }
        return (put as ReferenceInstruction).reference as FieldReference
    }

    private fun Instruction.reads(field: FieldReference) = opcode == Opcode.IGET_BOOLEAN &&
        ((this as ReferenceInstruction).reference as FieldReference).let {
            it.definingClass == field.definingClass && it.name == field.name && it.type == field.type
        }

    @Test
    fun `Enable Premium forces the full version flag and Disable telemetry turns tracking off`() {
        val root = repoRoot()
        val apk = File(root, "apks/minimalist/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Stock Branch reads (method, index, register), to check each one is replaced in place.
        val stock = patchedApkClasses(apk)
        val stockField = branchTrackingField(stock)
        val stockReads = stock.flatMap { it.methods }.flatMap { method ->
            method.instructions().withIndex().filter { (_, insn) -> insn.reads(stockField) }
                .map { (index, insn) -> Triple(method.label(), index, (insn as TwoRegisterInstruction).registerA) }
        }
        assertTrue(stockReads.size >= 5, "stock Branch tracking-state reads: $stockReads")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "2.0.1v242",
            patchNames = setOf("Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"

        val getters = classes.flatMap { it.methods }.filter { isGetter(it) }
        assertEquals(1, getters.size, "full version getters: ${getters.map { it.label() }}")
        assertForcedBoolean(getters.single(), expected = true, label = "full version getter", diagnostics = diagnostics)

        val setters = classes.flatMap { it.methods }.filter { isSetter(it) }
        assertEquals(1, setters.size, "full version setters: ${setters.map { it.label() }}")
        val setter = setters.single()
        val insns = setter.implementation!!.instructions.toList()
        val valueRegister = setter.implementation!!.registerCount - 2
        val first = insns.first()
        assertTrue(
            first is NarrowLiteralInstruction && first.opcode == Opcode.CONST_4 &&
                first.narrowLiteral.toInt() == 1 &&
                (first as OneRegisterInstruction).registerA == valueRegister,
            "${setter.label()} does not force the boolean parameter; got ${first.opcode}\n$diagnostics",
        )

        // Disable telemetry 1: Firebase Analytics, Crashlytics and Sessions; no Performance.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // Disable telemetry 2: Mixpanel hasOptedOutTracking, the only ()Z caller of the opt-out reader,
        // answers true.
        val methods = classes.flatMap { it.methods }
        val reader = methods.single { isOptOutReader(it) }
        val optOutChecks = methods.filter { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.instructions().any { insn ->
                    val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    call != null && call.definingClass == reader.definingClass && call.name == reader.name &&
                        call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                }
        }
        assertEquals(1, optOutChecks.size, "Mixpanel opt-out checks: ${optOutChecks.map { it.label() }}")
        assertForcedBoolean(optOutChecks.single(), expected = true, label = "Mixpanel hasOptedOutTracking", diagnostics = diagnostics)

        // Disable telemetry 3: Branch. No read of the tracking-state field is left, and every stock
        // read became const/4 <its own destination register>, 1 at the same index.
        val field = branchTrackingField(classes)
        assertTrue(methods.none { method -> method.instructions().any { it.reads(field) } }, "a Branch tracking-state read is left")
        val byLabel = methods.associateBy { it.label() }
        for ((label, index, register) in stockReads) {
            val insn = byLabel[label]?.instructions()?.getOrNull(index)
            assertTrue(
                insn is NarrowLiteralInstruction && insn.opcode == Opcode.CONST_4 && insn.narrowLiteral == 1 &&
                    (insn as OneRegisterInstruction).registerA == register,
                "$label@$index: Branch tracking read not replaced by const/4 v$register, 1; got ${insn?.opcode}",
            )
        }
    }
}
