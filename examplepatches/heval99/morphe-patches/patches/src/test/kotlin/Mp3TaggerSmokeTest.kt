import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile

private const val PKG = "com.fillobotto.mp3tagger"
private const val BANNER_UNIT = "ca-app-pub-8785732201600906/4728926010"
private const val REWARDED_UNIT = "ca-app-pub-8785732201600906/9060528872"
private const val LIB_ARM64 = "lib/arm64-v8a/libtaglib.so"
private const val LIB_ARM64_LENGTH = 1_259_320
private const val WRITE_GATE_OFFSET = 0x0F37E4

private fun hexBytes(hex: String): ByteArray {
    require(hex.length % 2 == 0) { "odd hex length" }
    return ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}

private val WRITE_GATE_PROLOGUE = hexBytes("fd7bbca9f85f01a9f65702a9f44f03a9fd030091e10400b4")
private val WRITE_GATE_ALWAYS_ALLOW = hexBytes("20008052c0035fd6")

class Mp3TaggerSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings() =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

    private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    private fun Method.calls(owner: String, name: String) = instructions().any {
        val call = (it as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == owner && call.name == name
    }

    @Test
    fun `Enable Premium, Disable ads, telemetry and nags change the real code`() {
        val root = repoRoot()
        val apk = File(root, "apks/mp3tagger/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is absent.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Locate the targets in the unpatched dex the same way the patches do (strings and shapes).
        val originalClasses: List<ClassDef> = ZipFile(apk).use { zip ->
            zip.entries().asSequence()
                .filter { Regex("classes\\d*\\.dex").matches(it.name) }
                .flatMap { entry ->
                    val bytes = zip.getInputStream(entry).use { it.readBytes() }
                    DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.asSequence()
                }
                .toList()
        }
        fun findAll(predicate: (ClassDef, Method) -> Boolean) =
            originalClasses.flatMap { cls -> cls.methods.filter { predicate(cls, it) }.map { cls to it } }
        fun find(label: String, predicate: (ClassDef, Method) -> Boolean): Pair<ClassDef, Method> {
            val hits = findAll(predicate)
            check(hits.size == 1) { "expected one $label, found ${hits.map { (c, m) -> "${c.type}.${m.name}" }}" }
            return hits.single()
        }
        val ctxString = listOf("Landroid/content/Context;", "Ljava/lang/String;")

        val (rowClass, row) = find("purchase row lookup") { _, m ->
            !m.isStatic() && m.returnType == "Z" && m.params() == ctxString && "getSpecialSetting:" in m.strings()
        }
        val (gateClass, gate) = find("sku gate") { _, m ->
            !m.isStatic() && m.returnType == "Z" && m.params() == ctxString &&
                m.strings().toSet().containsAll(listOf("premium", "fingerprint", "adsfree", "pro"))
        }
        val (adsFreeClass, adsFree) = find("ads-free check") { _, m ->
            !m.isStatic() && m.returnType == "Z" && m.params() == listOf("Landroid/content/Context;") &&
                m.strings().toSet().containsAll(listOf("adsfree", "premium", "fingerprint"))
        }
        val (startClass, start) = find("ads start") { _, m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf("Landroid/content/Context;") &&
                m.calls("Ljava/util/concurrent/atomic/AtomicBoolean;", "getAndSet") && m.calls("Ljava/lang/Thread;", "start")
        }
        val (tokenClass, token) = find("purchase token reader") { _, m ->
            m.isStatic() && m.params() == listOf("Landroid/content/Context;") && !m.returnType.startsWith("Ljava/lang/") &&
                m.strings().toSet().containsAll(listOf("AutomaTag.db", "map_api_key_", "purchaseToken"))
        }
        val (consentClass, consent) = find("ads consent step") { cls, m ->
            m.isStatic() && m.returnType == "V" && m.parameterTypes.size == 2 && m.params()[0] == "Landroid/app/Activity;" &&
                cls.type == startClass.type && m.instructions().any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == cls.type && call.name == start.name
                }
        }
        val (bannerClass, bannerLoad) = find("banner load") { _, m -> m.returnType == "V" && m.params().isEmpty() && BANNER_UNIT in m.strings() }
        val (rewardedClass, rewardedLoad) = find("rewarded load") { _, m -> m.returnType == "V" && m.params().isEmpty() && REWARDED_UNIT in m.strings() }
        val (eventClass, event) = find("event sender") { _, m ->
            m.isStatic() && m.returnType == "V" &&
                m.params() == listOf("Landroid/content/Context;", "Ljava/lang/String;", "Landroid/os/Bundle;") &&
                m.calls("Lcom/google/firebase/analytics/FirebaseAnalytics;", "getInstance")
        }
        val (propClass, property) = find("user property sender") { _, m ->
            m.isStatic() && m.returnType == "V" && m.params() == ctxString + "Ljava/lang/String;" &&
                m.calls("Lcom/google/firebase/analytics/FirebaseAnalytics;", "getInstance")
        }
        val deactivatedReaders = findAll { _, m -> "firebase_analytics_collection_deactivated" in m.strings() }
        check(deactivatedReaders.isNotEmpty()) { "no firebase_analytics_collection_deactivated reader" }
        // The arbiter's class: the one reading the manifest key or holding the log line (as the shared helper finds it).
        val crashlyticsClasses = findAll { _, m ->
            m.strings().any { it == "firebase_crashlytics_collection_enabled" || it.startsWith("Crashlytics automatic data collection ") }
        }.map { it.first.type }.toSet()
        check(crashlyticsClasses.isNotEmpty()) { "no Crashlytics data collection arbiter class found" }
        val crashGetters = findAll { cls, m ->
            cls.type in crashlyticsClasses && AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) && !m.isStatic() &&
                m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null
        }
        check(crashGetters.size == 1) { "expected one Crashlytics collection getter, found ${crashGetters.map { it.second.name }}" }
        val (sessionClass, sessionOverride) = find("sessions override") { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.params().isEmpty() && "firebase_sessions_enabled" in m.strings()
        }
        val (reviewClass, review) = find("review request") { _, m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf("Landroid/app/Activity;", "Ljava/lang/String;") &&
                m.strings().toSet().containsAll(listOf("review_last_request", "review_request"))
        }
        val (originalityClass, originality) = find("originality check") { _, m ->
            m.calls("Lhelpers/Auth;", "isOriginal")
        }
        val authClass = originalClasses.single { it.type == "Lhelpers/Auth;" }
        val nativeCheck = authClass.methods.single { it.name == "isOriginal" && it.returnType == "Z" }
        check(AccessFlags.NATIVE.isSet(nativeCheck.accessFlags)) { "helpers.Auth.isOriginal is no longer native" }
        val originalityCall = originality.instructions().indexOfFirst {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Lhelpers/Auth;" && call.name == "isOriginal"
        }
        check(originalityCall >= 0) { "originality check has no isOriginal call" }

        val stockLib = ZipFile(apk).use { zip ->
            val entry = zip.getEntry(LIB_ARM64) ?: error("$LIB_ARM64 missing from ${apk.path}")
            zip.getInputStream(entry).use { it.readBytes() }
        }
        check(stockLib.size == LIB_ARM64_LENGTH) { "unexpected stock $LIB_ARM64 size ${stockLib.size}" }
        check(stockLib.copyOfRange(WRITE_GATE_OFFSET, WRITE_GATE_OFFSET + WRITE_GATE_PROLOGUE.size)
            .contentEquals(WRITE_GATE_PROLOGUE)) { "stock write gate is not at 0x${WRITE_GATE_OFFSET.toString(16)}" }

        val patched = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "2.4.8",
            patchNames = setOf(
                "Enable Premium", "Disable ads", "Disable telemetry", "Disable nags", "Disable signature check",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = patched.associateBy { it.type }
        fun patchedMethod(owner: ClassDef, method: Method) =
            (byType[owner.type] ?: error("${owner.type} not found")).method(method.name, method.params())
        fun Method.stringAt(index: Int) = ((instructions().getOrNull(index) as? ReferenceInstruction)?.reference as? StringReference)?.string
        fun Method.callAt(index: Int) = (instructions().getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference

        // Enable Premium 1: the root lookup answers true for every sku except "fingerprint", whose
        // check falls through to the stock first instruction.
        val rowPatched = patchedMethod(rowClass, row)
        assertChangedFromStock(rowPatched, "${rowClass.type}.${row.name} (purchase row)")
        check(rowPatched.stringAt(0) == "fingerprint" && rowPatched.callAt(1)?.name == "equals") {
            "purchase row lookup does not compare the sku with \"fingerprint\" first"
        }
        check(rowPatched.opcodes().take(6) == listOf(
            Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.RETURN,
        ) && (rowPatched.instructions()[4] as NarrowLiteralInstruction).narrowLiteral == 1) {
            "purchase row lookup does not return true for other skus: ${rowPatched.opcodes().take(6)}"
        }
        check(rowPatched.opcodes().drop(6) == row.opcodes()) { "purchase row lookup lost its stock body for \"fingerprint\"" }

        // Enable Premium 2: "fingerprint" no longer inherits from ads-free or pro; it reads as bought only when the stored purchase token reader finds a token.
        val gatePatched = patchedMethod(gateClass, gate)
        assertChangedFromStock(gatePatched, "${gateClass.type}.${gate.name} (sku gate)")
        check(gatePatched.stringAt(0) == "fingerprint" && gatePatched.callAt(1)?.name == "equals" &&
            gatePatched.opcodes().subList(2, 4) == listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ)) {
            "sku gate does not compare the sku with \"fingerprint\" first"
        }
        // Then: invoke-static token reader; move-result-object; if-eqz; const/4 1; return; const/4 0; return.
        val reader = gatePatched.callAt(4)
        check(gatePatched.instructions()[4].opcode == Opcode.INVOKE_STATIC && reader?.definingClass == tokenClass.type &&
            reader.name == token.name && gatePatched.opcodes().subList(5, 11) == listOf(
            Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN,
        ) && (gatePatched.instructions()[7] as NarrowLiteralInstruction).narrowLiteral == 1 &&
            (gatePatched.instructions()[9] as NarrowLiteralInstruction).narrowLiteral == 0) {
            "sku gate does not return \"stored purchase token present\" for \"fingerprint\""
        }
        check(gatePatched.opcodes().drop(11) == gate.opcodes()) { "sku gate lost its stock body for the other skus" }
        // Both if-eqz branches land where the prefix says: the first on the original first instruction
        // (:stock, index 11), the second on the const/4 0 + return pair (:none, index 9).
        val gateInsns = gatePatched.instructions()
        val addresses = gateInsns.runningFold(0) { at, insn -> at + insn.codeUnits }
        fun branchTarget(index: Int) =
            addresses.indexOf(addresses[index] + (gateInsns[index] as OffsetInstruction).codeOffset)
        check(branchTarget(3) == 11) { "sku gate: the \"fingerprint\" check does not branch to the stock body (lands on ${branchTarget(3)})" }
        check(branchTarget(6) == 9) { "sku gate: a missing token does not branch to const/4 0 + return (lands on ${branchTarget(6)})" }

        // Performance reader, found as the helper does: the Boolean no-arg method referencing both flag classes.
        fun flagClass(key: String) = find("performance flag $key") { _, m ->
            m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty() && m.instructions().size == 2 &&
                m.strings() == listOf(key)
        }.first.type
        val perfDeactivated = flagClass("firebase_performance_collection_deactivated")
        val perfEnabled = flagClass("firebase_performance_collection_enabled")
        fun Method.references(type: String) = instructions().any {
            when (val ref = (it as? ReferenceInstruction)?.reference) {
                is TypeReference -> ref.type == type
                is FieldReference -> ref.definingClass == type
                is MethodReference -> ref.definingClass == type
                else -> false
            }
        }
        val perfReaders = findAll { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() && m.references(perfDeactivated) && m.references(perfEnabled)
        }.ifEmpty {
            findAll { cls, m ->
                cls.type == "Lcom/google/firebase/perf/config/ConfigResolver;" && m.name == "getIsPerformanceCollectionEnabled" &&
                    m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() && m.implementation != null
            }
        }
        check(perfReaders.size == 1) { "expected one Performance collection reader, found ${perfReaders.map { it.second.name }}" }
        val perf = patchedMethod(perfReaders.single().first, perfReaders.single().second).instructions()
        check(perf.getOrNull(0)?.opcode == Opcode.SGET_OBJECT &&
            (perf[0] as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->FALSE") &&
            perf.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) { "Performance collection reader does not return Boolean.FALSE first" }

        // Disable ads: ads-free reads true, the SDK start returns, both loads end before their request.
        assertForcedBoolean(patchedMethod(adsFreeClass, adsFree), expected = true, label = "${adsFreeClass.type}.${adsFree.name}(Context) (ads-free)")
        assertReturnsEarlyVoid(patchedMethod(startClass, start), "${startClass.type}.${start.name}(Context) (ads start)")
        assertReturnsEarlyVoid(patchedMethod(consentClass, consent), "${consentClass.type}.${consent.name}(Activity,Runnable) (ads consent)")
        for ((cls, load, unit) in listOf(
            Triple(bannerClass, bannerLoad, BANNER_UNIT), Triple(rewardedClass, rewardedLoad, REWARDED_UNIT),
        )) {
            val insns = patchedMethod(cls, load).instructions()
            val at = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == unit }
            check(at > 0 && insns[at - 1].opcode == Opcode.RETURN_VOID) { "${cls.type}.${load.name} does not end before \"$unit\"" }
        }

        // Disable telemetry: deactivated flag reads TRUE, Crashlytics getter false, sessions FALSE, senders return.
        for ((cls, m) in deactivatedReaders) {
            check(patchedMethod(cls, m).instructions().any {
                it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->TRUE")
            }) { "${cls.type}.${m.name} does not force Boolean.TRUE for the analytics deactivated flag" }
        }
        val (crashClass, crashGetter) = crashGetters.single()
        assertForcedBoolean(patchedMethod(crashClass, crashGetter), expected = false, label = "${crashClass.type}.${crashGetter.name}() (Crashlytics collection)")
        val sessions = patchedMethod(sessionClass, sessionOverride).instructions()
        check(sessions.getOrNull(0)?.opcode == Opcode.SGET_OBJECT &&
            (sessions[0] as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->FALSE") &&
            sessions.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) { "sessions override does not return Boolean.FALSE first" }
        assertReturnsEarlyVoid(patchedMethod(eventClass, event), "${eventClass.type}.${event.name}(Context,String,Bundle) (event sender)")
        assertReturnsEarlyVoid(patchedMethod(propClass, property), "${propClass.type}.${property.name}(Context,String,String) (user property)")

        // Disable nags.
        assertReturnsEarlyVoid(patchedMethod(reviewClass, review), "${reviewClass.type}.${review.name}(Activity,String) (review request)")

        // Disable signature check: the single native helpers.Auth.isOriginal call now answers true.
        val patchedOriginality = patchedMethod(originalityClass, originality).instructions()
        val forced = patchedOriginality[originalityCall]
        check((forced.opcode == Opcode.CONST_4 || forced.opcode == Opcode.CONST_16) &&
            (forced as NarrowLiteralInstruction).narrowLiteral == 1) {
            "the isOriginal call does not answer true: ${forced.opcode}"
        }
        check(patchedOriginality.getOrNull(originalityCall + 1)?.opcode == Opcode.NOP) {
            "the isOriginal move-result is not consumed"
        }
        check(patchedOriginality.none {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Lhelpers/Auth;" && call.name == "isOriginal"
        }) { "the native isOriginal call is still present" }
        check(patchedOriginality.drop(originalityCall + 2).map { it.opcode } ==
            originality.instructions().drop(originalityCall + 2).map { it.opcode }) {
            "the originality check method changed outside the isOriginal call"
        }

        // Disable signature check (native): the dependent rawResourcePatch rewrites only the write
        // gate entry in libtaglib.so, leaving every other byte of the arm64 library identical.
        val patchedApks = workDir.walkTopDown()
            .filter { it.isFile && it.extension == "apk" }
            .filter { candidate -> ZipFile(candidate).use { zip -> zip.getEntry(LIB_ARM64) != null } }
            .toList()
        check(patchedApks.size == 1) {
            "expected one patched APK with $LIB_ARM64, found ${patchedApks.map { it.path }}"
        }
        val patchedLib = ZipFile(patchedApks.single()).use { zip ->
            zip.getInputStream(zip.getEntry(LIB_ARM64)).use { it.readBytes() }
        }
        check(patchedLib.size == stockLib.size) { "the patched $LIB_ARM64 changed size" }
        val expectedLib = stockLib.copyOf().also { WRITE_GATE_ALWAYS_ALLOW.copyInto(it, WRITE_GATE_OFFSET) }
        check(patchedLib.contentEquals(expectedLib)) {
            "patched $LIB_ARM64 differs from stock outside the write gate entry at 0x${WRITE_GATE_OFFSET.toString(16)}"
        }
    }

    private fun Method.opcodes() = instructions().map { it.opcode }
}
