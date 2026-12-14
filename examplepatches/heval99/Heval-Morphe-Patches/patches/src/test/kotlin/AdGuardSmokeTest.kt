import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

internal const val ADGUARD_PKG = "com.adguard.android"
internal const val ADGUARD_VERSION = "4.16.2"

/** AdGuard for phones and tablets (issue #221's "mobile app"; official CDN APK). */
private const val ADGUARD_PHONE_VERSION_CODE = 42422001

class AdGuardSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `AdGuard premium state is forced to a lifetime license`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardPremium(root, workDir, apk, ADGUARD_PHONE_VERSION_CODE, expectActivateLicenseKey = true)
    }

    @Test
    fun `AdGuard update check always reports up to date`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardUpdateCheckDisabled(root, File(workDir, "update"), apk, ADGUARD_PHONE_VERSION_CODE)
    }
}

/**
 * "Disable update check" for one AdGuard fixture (shared with AdGuardTvSmokeTest; names no
 * obfuscated class). Exactly one emitted method starts with the inserted goto; the goto lands on
 * the method's own UpToDate tail (sget of a singleton INSTANCE field, wrapped by a constructor
 * that takes that register, Boolean.TRUE, a static pair factory, return), which only reads
 * registers it writes itself; everything after the goto is the stock body, instruction for
 * instruction, with the stock register count.
 */
internal fun assertAdGuardUpdateCheckDisabled(root: File, workDir: File, apk: File, versionCode: Int) {
    workDir.mkdirs()
    val classes = applyPatches(
        apk = apk,
        workDir = workDir,
        pkg = ADGUARD_PKG,
        version = ADGUARD_VERSION,
        patchNames = setOf("Disable update check"),
        allPatches = loadAllPatches(newestPatchBundle(root)),
        versionCode = versionCode,
    )
    val diagnostics = "$apk: emitted classes=${classes.size}"
    val tasks = classes.flatMap { it.methods }.filter { it.instructions().firstOrNull()?.opcode == Opcode.GOTO }
    val stockOf = tasks.associateWith { StockMethods.find(it) }
    val changed = tasks.filter { method ->
        val stock = stockOf[method]
        stock == null || stock.instructions().firstOrNull()?.opcode != Opcode.GOTO
    }
    assertEquals(1, changed.size, "expected one update-check task starting with the inserted goto, found ${changed.map { "${it.definingClass}->${it.name}" }} ($diagnostics)")
    val task = changed.single()
    val stock = stockOf[task]
    assertTrue(stock != null, "the patched task has no stock counterpart ($diagnostics)")
    stock!!

    // Stock body after the goto, unchanged; same frame.
    val insns = task.instructions()
    assertEquals(stock.implementation!!.registerCount, task.implementation!!.registerCount, "the task's register count changed")
    assertEquals(stock.instructions().map(::adGuardSig), insns.drop(1).map(::adGuardSig), "the task's stock body changed behind the goto")

    // The goto target, by code-unit offset.
    val target = (insns[0] as OffsetInstruction).codeOffset + 0
    var offset = 0
    val targetIndex = insns.indexOfFirst { insn -> (offset == target).also { offset += insn.codeUnits } }
    assertTrue(targetIndex > 0, "the goto does not land inside the task")
    val tail = insns.drop(targetIndex)
    val opcodes = tail.take(7).map { it.opcode }
    assertEquals(
        listOf(Opcode.SGET_OBJECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.SGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
        opcodes,
        "the goto does not land on the UpToDate tail",
    )
    val upToDate = (tail[0] as ReferenceInstruction).reference as FieldReference
    assertEquals(upToDate.definingClass, upToDate.type, "the tail does not read a singleton INSTANCE field")
    val stockUpToDateReads = stock.instructions().count { (it as? ReferenceInstruction)?.reference == upToDate }
    assertEquals(1, stockUpToDateReads, "the UpToDate singleton is read more than once in the stock task")
    val upReg = (tail[0] as OneRegisterInstruction).registerA
    val wrapperReg = (tail[1] as OneRegisterInstruction).registerA
    val ctor = tail[2] as FiveRegisterInstruction
    assertEquals(listOf(wrapperReg, upReg), listOf(ctor.registerC, ctor.registerD), "the wrapper is not built from the UpToDate register")
    assertEquals(((tail[1] as ReferenceInstruction).reference as TypeReference).type, ((tail[2] as ReferenceInstruction).reference as MethodReference).definingClass)
    val trueField = (tail[3] as ReferenceInstruction).reference as FieldReference
    assertEquals("Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;", ReferenceUtil.getFieldDescriptor(trueField))
    val pair = tail[4] as FiveRegisterInstruction
    assertEquals(listOf(wrapperReg, (tail[3] as OneRegisterInstruction).registerA), listOf(pair.registerC, pair.registerD), "the pair is not built from the wrapper and TRUE")
    assertEquals((tail[5] as OneRegisterInstruction).registerA, (tail[6] as OneRegisterInstruction).registerA, "the task does not return the pair")
}

private fun adGuardSig(insn: Instruction): String = buildString {
    append(insn.opcode)
    if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
    if (insn is FiveRegisterInstruction) append(" regs=").append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount))
    if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
}

/**
 * The "Enable Premium" assertions for one AdGuard fixture. Shared with AdGuardTvSmokeTest: the two
 * builds are separate R8 runs (PlusManager LK0/b vs LE0/b), so nothing here may name an obfuscated
 * class, method or field - every check finds its target by the shape and strings the patch itself
 * relies on.
 */
internal fun assertAdGuardPremium(
    root: File,
    workDir: File,
    apk: File,
    versionCode: Int,
    expectActivateLicenseKey: Boolean,
) {
    val classes = applyPatches(
        apk = apk,
        workDir = workDir,
        pkg = ADGUARD_PKG,
        version = ADGUARD_VERSION,
        patchNames = setOf("Enable Premium"),
        allPatches = loadAllPatches(newestPatchBundle(root)),
        versionCode = versionCode,
    )
    val methods = classes.flatMap { it.methods }
    val diagnostics = "$apk: emitted classes=${classes.size}, methods=${methods.size}"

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

    // activateLicenseKey is resolved by shape, not by a fingerprint, and is absent from the TV
    // build: when it exists it must return straight away, and when it does not the patch must
    // still apply (the three returning callers above prove it did). Same shape as the patch:
    // one String parameter, void, and a backend call through INVOKE_INTERFACE.
    val activate = methods.filter { method ->
        method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
            method.definingClass == helperClass &&
            method.instructions().any { it.opcode == Opcode.INVOKE_INTERFACE }
    }
    // The phone build has exactly one and the TV build none, so a build that silently loses the
    // method (a rename of the shape) fails here instead of passing on an empty match.
    assertEquals(
        if (expectActivateLicenseKey) 1 else 0,
        activate.size,
        "unexpected number of activateLicenseKey-shaped methods in PlusManager ($diagnostics)",
    )
    activate.forEach { method ->
        assertTrue(
            method.instructions().firstOrNull()?.opcode == Opcode.RETURN_VOID,
            "activateLicenseKey was not made to return early ($diagnostics)",
        )
    }
}
