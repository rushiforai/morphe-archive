import app.template.patches.hevy.pro.HEVY_BUNDLE
import app.template.patches.hevy.pro.HermesBytecode
import app.template.patches.hevy.pro.RETURN_TRUE
import app.template.patches.hevy.pro.findIsProGetter
import com.android.tools.smali.dexlib2.Opcode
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
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

private const val PKG = "com.hevy"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"

private val HEVY_PATCHES = setOf(
    "Unlock Pro",
    "Block telemetry & trackers",
    "Start on the Workout tab",
)

class HevySmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `all Hevy patches apply and mutate the expected bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/hevy/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Locate the isPro getter in the stock bundle the same way the patch does.
        val stock = ZipFile(apk).use { zip ->
            val entry = zip.getEntry(HEVY_BUNDLE) ?: error("$HEVY_BUNDLE missing from ${apk.path}")
            zip.getInputStream(entry).use { it.readBytes() }
        }
        val stockHbc = HermesBytecode(stock)
        check(stockHbc.version == 99) { "Hermes bytecode version is ${stockHbc.version}, expected 99" }
        val getter = stockHbc.findIsProGetter()
        check(stockHbc.string(getter.nameId) == "get isPro") {
            "isPro getter #${getter.id} is named '${stockHbc.string(getter.nameId)}', expected 'get isPro'"
        }
        // The stock getter ends in its boolean returns (LoadConstFalse/LoadConstTrue r0; Ret r0 in v99),
        // so r0 already holds booleans there and the rewrite only moves one of those returns to the top.
        val stockTail = stock.copyOfRange(getter.offset + getter.bytecodeSize - 4, getter.offset + getter.bytecodeSize)
        check(stockTail.contentEquals(byteArrayOf(0x95.toByte(), 0x00, 0x76, 0x00))) {
            "isPro getter #${getter.id} does not end in LoadConstTrue r0; Ret r0: " + stockTail.joinToString(" ") { "%02x".format(it) }
        }
        // Hard-coded independently of RETURN_TRUE: v99 LoadConstTrue = 0x95, Ret = 0x76 (BytecodeList.def).
        val returnTrue = byteArrayOf(0x95.toByte(), 0x00, 0x76, 0x00)

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "3.6.2",
            patchNames = HEVY_PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        val diagnostics = "emitted classes=${classes.size}"

        fun klass(type: String) = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
        fun method(type: String, name: String, params: List<String>? = null) =
            klass(type).methods.single { it.name == name && (params == null || it.params() == params) }
        // Unlock Pro: the patched bundle has the same length and differs from the stock one only
        // in the getter's first 4 bytes, which are now LoadConstTrue r0; Ret r0.
        val patchedFile = workDir.walkTopDown()
            .filter { it.isFile && it.invariantSeparatorsPath.endsWith(HEVY_BUNDLE) }
            .singleOrNull() ?: error("no single patched $HEVY_BUNDLE under $workDir")
        val patched = patchedFile.readBytes()
        check(patched.size == stock.size) { "bundle length changed: ${stock.size} -> ${patched.size}" }
        check(RETURN_TRUE[99].contentEquals(returnTrue)) { "RETURN_TRUE[99] is not 95 00 76 00" }
        val head = patched.copyOfRange(getter.offset, getter.offset + returnTrue.size)
        check(head.contentEquals(returnTrue)) {
            "isPro getter #${getter.id} at 0x${getter.offset.toString(16)} starts with " +
                head.joinToString(" ") { "%02x".format(it) } + ", expected 95 00 76 00"
        }
        // The rewrite is not a no-op: the stock getter started with something else.
        check(!stock.copyOfRange(getter.offset, getter.offset + returnTrue.size).contentEquals(returnTrue)) {
            "stock isPro getter already starts with LoadConstTrue r0; Ret r0"
        }
        // Outside the getter only the 20-byte SHA-1 footer may differ, and it must be the SHA-1 of
        // the patched body.
        val footer = patched.size - 20
        val changed = patched.indices.filter { patched[it] != stock[it] && it < footer }
        check(changed.isNotEmpty() && changed.all { it in getter.offset until getter.offset + returnTrue.size }) {
            "bundle changed outside the isPro getter: ${changed.take(10).map { "0x" + it.toString(16) }}"
        }
        val expectedFooter = java.security.MessageDigest.getInstance("SHA-1").digest(patched.copyOfRange(0, footer))
        check(patched.copyOfRange(footer, patched.size).contentEquals(expectedFooter)) { "bundle footer SHA-1 not recomputed" }
        check(HermesBytecode(patched).functions.size == stockHbc.functions.size) { "patched bundle no longer parses" }

        // 1. Sentry: the initNativeSdk bridge method resolves Boolean.TRUE and returns.
        val sentryInit = method(
            "Lio/sentry/react/RNSentryModule;", "initNativeSdk",
            listOf("Lcom/facebook/react/bridge/ReadableMap;", PROMISE),
        ).instructions()
        val trueField = (sentryInit.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            sentryInit.getOrNull(0)?.opcode == Opcode.SGET_OBJECT &&
                trueField?.definingClass == "Ljava/lang/Boolean;" && trueField.name == "TRUE",
            "RNSentryModule.initNativeSdk does not load Boolean.TRUE first; got ${sentryInit.getOrNull(0)?.opcode}\n$diagnostics"
        )
        assertResolvesThenReturns(sentryInit, 1, "RNSentryModule.initNativeSdk", diagnostics)

        // 2. Adjust queueing/sending returns at once (the Facebook SDK is gone since 3.3.0).
        assertReturnsEarlyVoid(method("Lcom/adjust/sdk/PackageHandler;", "addPackage"), "PackageHandler.addPackage", diagnostics)
        assertReturnsEarlyVoid(method("Lcom/adjust/sdk/PackageHandler;", "sendFirstPackage"), "PackageHandler.sendFirstPackage", diagnostics)

        // 4. Amplitude: the CachedInfo constructor (both ad-ID readers inlined) has its "advertising ID
        // enabled" flag (a Z field of the outer provider class, tested by the next conditional
        // branch) forced to false right after the iget-boolean, no legacy events.
        run {
            val ctor = classes.flatMap { it.methods }.filter { m ->
                m.name == "<init>" && m.returnType == "V" &&
                    m.instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                        .toSet().containsAll(listOf("getAdvertisingIdInfo", "isLimitAdTrackingEnabled", "limit_ad_tracking", "advertising_id"))
            }.singleOrNull() ?: error("expected one Amplitude CachedInfo constructor\n$diagnostics")
            val outer = ctor.params().first()
            val insns = ctor.instructions()
            val flagIndex = insns.indices.first { i ->
                val field = (insns[i] as? ReferenceInstruction)?.reference as? FieldReference
                insns[i].opcode == Opcode.IGET_BOOLEAN && field?.type == "Z" && field.definingClass == outer &&
                    // the stock branch tests the read register: in the patched code the const/4 follows
                    // the read and the first IF_* after it tests the same register
                    insns.drop(i + 1).first { it.opcode.name.lowercase().replace('_', '-').startsWith("if-") }.let {
                        (it as OneRegisterInstruction).registerA == (insns[i] as TwoRegisterInstruction).registerA
                    }
            }
            assertTrue(
                insns.getOrNull(flagIndex + 1)?.opcode == Opcode.CONST_4 &&
                    (insns[flagIndex + 1] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                    (insns[flagIndex + 1] as OneRegisterInstruction).registerA == (insns[flagIndex] as OneRegisterInstruction).registerA,
                "CachedInfo.<init> does not zero the advertising-ID flag after its iget-boolean\n$diagnostics"
            )
        }
        val legacy = method(
            "Lcom/amplitude/reactnative/AmplitudeReactNativeModule;", "getLegacyEvents",
            listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE),
        ).instructions()
        val arrayType = (legacy.getOrNull(0) as? ReferenceInstruction)?.reference as? TypeReference
        assertTrue(
            legacy.getOrNull(0)?.opcode == Opcode.NEW_INSTANCE &&
                arrayType?.type == "Lcom/facebook/react/bridge/WritableNativeArray;" &&
                legacy.getOrNull(1)?.opcode == Opcode.INVOKE_DIRECT,
            "AmplitudeReactNativeModule.getLegacyEvents does not build an empty WritableNativeArray first\n$diagnostics"
        )
        assertResolvesThenReturns(legacy, 2, "AmplitudeReactNativeModule.getLegacyEvents", diagnostics)

        // 5. Branch: the SDK is gone from the app since 3.6.0 (the patch no longer touches it). Fail if
        // it comes back, so the tracking-state step is restored instead of silently missing.
        val branchLeft = classes.filter { c -> c.type.startsWith("Lio/branch/") || c.methods.any { m ->
            m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "bnc_tracking_state" }
        } }.map { it.type }
        assertTrue(branchLeft.isEmpty(), "the Branch SDK is back in Hevy ($branchLeft): restore the tracking-state step\n$diagnostics")

        // Sentry's content providers: onCreate returns true at once, the stock body follows untouched,
        // and the manifest is no longer edited (no resource patch, so the resource table is not re-encoded).
        val stockClasses = patchedApkClasses(apk).associateBy { it.type }
        for (type in listOf("Lio/sentry/android/core/SentryInitProvider;", "Lio/sentry/android/core/SentryPerformanceProvider;")) {
            val patchedOnCreate = method(type, "onCreate", emptyList())
            val insns = patchedOnCreate.instructions()
            val load = insns.getOrNull(0)
            val ret = insns.getOrNull(1)
            check(
                load != null && load.opcode == Opcode.CONST_4 && (load as NarrowLiteralInstruction).narrowLiteral == 1 &&
                    ret?.opcode == Opcode.RETURN && (ret as OneRegisterInstruction).registerA == (load as OneRegisterInstruction).registerA,
            ) { "$type.onCreate does not start with const/4 vX, 1; return vX: ${load?.opcode} ${ret?.opcode}\n$diagnostics" }
            val stockInsns = stockClasses[type]?.methods?.singleOrNull { it.name == "onCreate" && it.params().isEmpty() }
                ?.instructions() ?: error("stock $type.onCreate not found")
            check(insns.drop(2).map { it.opcode } == stockInsns.map { it.opcode }) { "$type.onCreate stock body changed after the early return" }
        }

        // 6. Start on the Workout tab (issue #303): the launch intent goes through the helper right
        // after getIntent() and comes back in the same register; the rest of getInitialURL is stock.
        val intentModule = "Lcom/facebook/react/modules/intent/IntentModule;"
        val initialUrl = method(intentModule, "getInitialURL", listOf(PROMISE)).instructions()
        val getIntent = initialUrl.indexOfFirst { it.methodRef()?.name == "getIntent" }
        val intentRegister = (initialUrl[getIntent + 1] as OneRegisterInstruction).registerA
        val hook = initialUrl[getIntent + 2]
        assertTrue(
            hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.name == "hevalStartIntent" &&
                (hook as RegisterRangeInstruction).startRegister == intentRegister && hook.registerCount == 1,
            "getInitialURL does not pass the launch intent to the helper\n$diagnostics",
        )
        assertTrue(
            initialUrl[getIntent + 3].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (initialUrl[getIntent + 3] as OneRegisterInstruction).registerA == intentRegister,
            "the helper's intent does not replace the launch intent\n$diagnostics",
        )
        val stockUrl = stockClasses.getValue(intentModule).methods.single { it.name == "getInitialURL" }.instructions()
        check(initialUrl.filterIndexed { i, _ -> i != getIntent + 2 && i != getIntent + 3 }.map { it.opcode } == stockUrl.map { it.opcode }) {
            "getInitialURL changed beyond the hook"
        }
        // The helper: every guard jumps to `return-object p0` (stock intent); only a launcher start
        // without a link and without an FCM message reaches the Workout link.
        val helper = method(intentModule, "hevalStartIntent").instructions()
        val strings = helper.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertTrue(
            strings == listOf(
                "android.intent.action.MAIN", "android.intent.category.LAUNCHER", "google.message_id",
                "hevy://tab/workout", "android.intent.action.VIEW",
            ),
            "unexpected helper strings: $strings",
        )
        val guards = helper.mapIndexedNotNull { i, insn ->
            (insn as? OffsetInstruction)?.let { insn.opcode to helper.targetOf(i) }
        }
        assertTrue(
            guards.map { it.first } == listOf(Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_EQZ, Opcode.IF_EQZ, Opcode.IF_NEZ) &&
                guards.all { it.second == helper.lastIndex } && helper.last().opcode == Opcode.RETURN_OBJECT &&
                (helper.last() as OneRegisterInstruction).registerA == 3,
            "the helper's guards do not all return the stock intent: $guards",
        )
        // Hevy itself must still route this link (its script has no other sign that the tab exists).
        val linkIds = stockHbc.stringIds("hevy://tab/workout")
        check(linkIds.size == 1) { "the stock script no longer knows hevy://tab/workout" }
    }

    /** Index of the instruction the branch at [index] jumps to. */
    private fun List<Instruction>.targetOf(index: Int): Int {
        val target = take(index).sumOf { it.codeUnits } + (this[index] as OffsetInstruction).codeOffset
        var at = 0
        return indices.first { i -> (at == target).also { at += this[i].codeUnits } }
    }

    /** Asserts insns[[at]] is Promise.resolve(Object) and insns[[at] + 1] is return-void. */
    private fun assertResolvesThenReturns(
        insns: List<Instruction>,
        at: Int,
        label: String,
        diagnostics: String,
    ) {
        val resolve = (insns.getOrNull(at) as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            insns.getOrNull(at)?.opcode == Opcode.INVOKE_INTERFACE &&
                resolve?.definingClass == PROMISE && resolve.name == "resolve",
            "$label does not call Promise.resolve at instruction $at; got ${insns.getOrNull(at)?.opcode} $resolve\n$diagnostics"
        )
        assertTrue(
            insns.getOrNull(at + 1)?.opcode == Opcode.RETURN_VOID,
            "$label does not return after resolving; got ${insns.getOrNull(at + 1)?.opcode}\n$diagnostics"
        )
    }
}
