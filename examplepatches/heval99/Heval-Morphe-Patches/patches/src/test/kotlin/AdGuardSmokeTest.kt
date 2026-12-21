import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
internal const val ADGUARD_VERSION = "4.16.3"

/** AdGuard for phones and tablets (issue #221's "mobile app"; official CDN APK). */
private const val ADGUARD_PHONE_VERSION_CODE = 42423001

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

    @Test
    fun `AdGuard filter update errors are logged`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardFilterUpdateLogging(root, File(workDir, "flm"), apk, ADGUARD_PHONE_VERSION_CODE)
    }
}

private const val FLM_LOG_EXTENSION = "Lapp/template/extension/adguard/FilterUpdateLog;"

/**
 * "Log filter update errors" for one AdGuard fixture (shared with AdGuardTvSmokeTest; the filter
 * library is not obfuscated, so its names are used directly, as the patch does).
 *  1. FlmLogger.error$flm_release starts with one invoke-static/range of the extension's error
 *     method over exactly its message and throwable parameters (p1, p2); the stock body follows
 *     unchanged, same register count.
 *  2. Each of the three FlmAdapterImpl update methods is its stock body with one
 *     invoke-static/range of updateResult(Object) right before every return-object, over exactly
 *     the returned register; nothing else changes and the register count stays stock.
 *  3. The extension class with both methods is in the patched APK.
 */
internal fun assertAdGuardFilterUpdateLogging(root: File, workDir: File, apk: File, versionCode: Int) {
    workDir.mkdirs()
    val classes = applyPatches(
        apk = apk,
        workDir = workDir,
        pkg = ADGUARD_PKG,
        version = ADGUARD_VERSION,
        patchNames = setOf("Log filter update errors"),
        allPatches = loadAllPatches(newestPatchBundle(root)),
        versionCode = versionCode,
    )
    val byType = classes.associateBy { it.type }
    fun MethodReference.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    // 1. FlmLogger.error.
    val logger = byType.getValue("Lcom/adguard/flm/logging/FlmLogger;")
    val logError = logger.method("error\$flm_release", listOf("Ljava/lang/String;", "Ljava/lang/Throwable;"))
    val stockError = StockMethods.find(logError) ?: error("stock FlmLogger.error not found")
    val errorRegisters = logError.implementation!!.registerCount
    assertEquals(stockError.implementation!!.registerCount, errorRegisters, "FlmLogger.error register count changed")
    val errorInsns = logError.instructions()
    val errorHook = errorInsns.first()
    assertEquals(Opcode.INVOKE_STATIC_RANGE, errorHook.opcode, "FlmLogger.error does not start with the logging call")
    assertEquals(
        "$FLM_LOG_EXTENSION->error(Ljava/lang/String;Ljava/lang/Throwable;)V",
        ((errorHook as ReferenceInstruction).reference as MethodReference).key(),
    )
    // Instance method (String, Throwable): p0 = this is v(n-3), the message p1 is v(n-2), the throwable p2 is v(n-1).
    assertTrue(!AccessFlags.STATIC.isSet(logError.accessFlags), "FlmLogger.error is static now; the p-register check below assumes p0 = this")
    errorHook as RegisterRangeInstruction
    assertEquals(listOf(errorRegisters - 2, 2), listOf(errorHook.startRegister, errorHook.registerCount), "the logging call does not pass exactly p1 (message) and p2 (throwable)")
    assertEquals(stockError.instructions().map(::adGuardSig), errorInsns.drop(1).map(::adGuardSig), "FlmLogger.error's stock body changed behind the hook")

    // 1b. FlmLogger.warn: one invoke-static/range of warn(String) over exactly p1, stock body behind it.
    val logWarn = logger.method("warn\$flm_release", listOf("Ljava/lang/String;"))
    val stockWarn = StockMethods.find(logWarn) ?: error("stock FlmLogger.warn not found")
    val warnRegisters = logWarn.implementation!!.registerCount
    assertEquals(stockWarn.implementation!!.registerCount, warnRegisters, "FlmLogger.warn register count changed")
    val warnInsns = logWarn.instructions()
    val warnHook = warnInsns.first()
    assertEquals(Opcode.INVOKE_STATIC_RANGE, warnHook.opcode, "FlmLogger.warn does not start with the logging call")
    assertEquals("$FLM_LOG_EXTENSION->warn(Ljava/lang/String;)V", ((warnHook as ReferenceInstruction).reference as MethodReference).key())
    assertTrue(!AccessFlags.STATIC.isSet(logWarn.accessFlags), "FlmLogger.warn is static now; the p-register check below assumes p0 = this")
    warnHook as RegisterRangeInstruction
    assertEquals(listOf(warnRegisters - 1, 1), listOf(warnHook.startRegister, warnHook.registerCount), "the warn logging call does not pass exactly p1 (message)")
    assertEquals(stockWarn.instructions().map(::adGuardSig), warnInsns.drop(1).map(::adGuardSig), "FlmLogger.warn's stock body changed behind the hook")

    // 2. The three update methods.
    val adapter = byType.getValue("Lcom/adguard/flm/FlmAdapterImpl;")
    val updates = adapter.methods.filter { it.returnType == "Lcom/adguard/flm/protobuf/UpdateResult;" && it.implementation != null }
    assertEquals(setOf("updateFilters", "updateFiltersByIds", "forceUpdateFiltersByIds"), updates.map { it.name }.toSet(), "unexpected FlmAdapterImpl update methods")
    assertEquals(3, updates.size, "an update method is overloaded now: ${updates.map { it.name }}")
    updates.forEach { method ->
        val label = "FlmAdapterImpl.${method.name}"
        val stock = StockMethods.find(method) ?: error("stock $label not found")
        assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount, "$label register count changed")
        val insns = method.instructions()
        // The start line comes first: updateStart(List) over exactly p1 (the id list; p0 = this) for
        // the by-ids calls, updateStart() for updateFilters.
        val start = insns.first()
        val startRef = (start as? ReferenceInstruction)?.reference as? MethodReference
        val byIds = method.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;"
        assertEquals(method.name != "updateFilters", byIds, "$label: unexpected first parameter ${method.parameterTypes}")
        if (byIds) {
            assertEquals(Opcode.INVOKE_STATIC_RANGE, start.opcode, "$label does not start with the start line")
            assertEquals("$FLM_LOG_EXTENSION->updateStart(Ljava/util/List;)V", startRef?.key())
            // No wide parameters (List, Z, I, Z / List, I): p1 = registerCount - parameter count.
            assertTrue(method.parameterTypes.none { p -> p.toString() == "J" || p.toString() == "D" }, "$label takes a wide parameter now")
            val firstParam = method.implementation!!.registerCount - method.parameterTypes.size
            start as RegisterRangeInstruction
            assertEquals(listOf(firstParam, 1), listOf(start.startRegister, start.registerCount), "$label: the start line does not pass exactly p1 (the id list)")
        } else {
            assertEquals(Opcode.INVOKE_STATIC, start.opcode, "$label does not start with the start line")
            assertEquals("$FLM_LOG_EXTENSION->updateStart()V", startRef?.key())
        }
        val hooks = insns.withIndex().drop(1).filter { (it.value as? ReferenceInstruction)?.reference.let { r -> r is MethodReference && r.definingClass == FLM_LOG_EXTENSION } }
        val stockReturns = stock.instructions().count { it.opcode == Opcode.RETURN_OBJECT }
        assertTrue(stockReturns > 0, "$label has no stock return-object")
        assertEquals(stockReturns, hooks.size, "$label: expected one logging call per return-object")
        hooks.forEach { (index, hook) ->
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode, "$label: the logging call is not invoke-static/range")
            assertEquals("$FLM_LOG_EXTENSION->updateResult(Ljava/lang/Object;)V", ((hook as ReferenceInstruction).reference as MethodReference).key())
            val returned = insns.getOrNull(index + 1)
            assertEquals(Opcode.RETURN_OBJECT, returned?.opcode, "$label: the logging call is not right before a return-object")
            hook as RegisterRangeInstruction
            assertEquals(
                listOf((returned as OneRegisterInstruction).registerA, 1),
                listOf(hook.startRegister, hook.registerCount),
                "$label: the logging call does not pass exactly the returned register",
            )
        }
        val hookIndexes = hooks.map { it.index }.toSet() + 0
        assertEquals(
            stock.instructions().map(::adGuardSig),
            insns.filterIndexed { i, _ -> i !in hookIndexes }.map(::adGuardSig),
            "$label: the stock body changed beyond the logging calls",
        )
    }

    // 3. The extension is merged.
    val extension = byType[FLM_LOG_EXTENSION]
    assertTrue(extension != null, "the FilterUpdateLog extension class is missing from the patched APK")
    val extensionMethods = extension!!.methods.map { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }.toSet()
    assertTrue(
        extensionMethods.containsAll(setOf(
            "error(Ljava/lang/String;Ljava/lang/Throwable;)V", "warn(Ljava/lang/String;)V", "updateResult(Ljava/lang/Object;)V",
            "updateStart()V", "updateStart(Ljava/util/List;)V",
        )),
        "FilterUpdateLog lacks the hooked methods: $extensionMethods",
    )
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
