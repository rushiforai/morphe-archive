import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile

private const val PKG = "com.jazibkhan.equalizer"
private const val SINGULAR = "Lcom/singular/sdk/Singular;"

class FlatEqualizerSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings() =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    @Test
    fun `Enable Premium, Disable ads and Disable telemetry change the real code`() {
        val root = repoRoot()
        val apk = File(root, "apks/flatequalizer/base.apk")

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

        val (flagClass, flag) = find("active purchase flag") { _, m ->
            m.returnType == "Z" && m.params().isEmpty() && "has_active_purchase" in m.strings()
        }
        val (adTypeClass, adType) = find("allowed ad type check") { _, m ->
            m.returnType == "Z" && m.params().size == 1 && "PH_ALLOWED_AD_TYPES" in m.strings()
        }
        val (bannerClass, bannerHeight) = find("banner reserved height") { _, m ->
            m.returnType == "I" && m.params().isEmpty() && AccessFlags.PRIVATE.isSet(m.accessFlags) && m.instructions().any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass?.startsWith("Lcom/zipoapps/premiumhelper/") == true &&
                    call.returnType == "Z" && call.parameterTypes.isEmpty()
            }
        }
        val (collectorClass, collector) = find("banner visibility collector") { _, m ->
            m.name == "emit" && m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 2 && m.instructions().any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Ljava/lang/Boolean;" && call.name == "booleanValue"
            } && m.instructions().any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.name == "setVisibility" && call.parameterTypes.map(CharSequence::toString) == listOf("I")
            }
        }
        val (splashClass, splash) = find("splash interstitial wait caller") { _, m ->
            m.returnType == "Ljava/lang/Object;" && "Ad-fraud: Waiting for Interstitial Ad" in m.strings()
        }
        val splashInsns = splash.instructions()
        val logAt = splashInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Ad-fraud: Waiting for Interstitial Ad"
        }
        val waitCall = splashInsns.drop(logAt + 1).mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.first {
            it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 2 && it.parameterTypes[0] == "J"
        }
        val (waitClass, wait) = find("first interstitial wait") { c, m ->
            c.type == waitCall.definingClass && m.name == waitCall.name && m.params() == waitCall.parameterTypes.map(CharSequence::toString)
        }
        val (idClass, _) = find("app instance id coroutine") { _, m ->
            m.name == "invokeSuspend" && m.returnType == "Ljava/lang/Object;" && "app_instance_id" in m.strings()
        }
        val (entryClass, entry) = find("app instance id entry") { _, m ->
            m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 1 && m.instructions().any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as? TypeReference)?.type == idClass.type
            }
        }
        val deactivatedReaders = findAll { _, m -> "firebase_analytics_collection_deactivated" in m.strings() }
        check(deactivatedReaders.isNotEmpty()) { "no firebase_analytics_collection_deactivated reader" }
        val crashlyticsClasses = findAll { _, m ->
            m.strings().any { it == "firebase_crashlytics_collection_enabled" || it.startsWith("Crashlytics automatic data collection ") }
        }.map { it.first.type }.toSet()
        check(crashlyticsClasses.isNotEmpty()) { "no Crashlytics data collection arbiter class found" }
        val crashGetters = findAll { cls, m ->
            cls.type in crashlyticsClasses && AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                m.implementation != null
        }
        check(crashGetters.size == 1) { "expected one Crashlytics collection getter, found ${crashGetters.map { it.second.name }}" }
        val (sessionClass, sessionOverride) = find("sessions override") { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.params().isEmpty() && "firebase_sessions_enabled" in m.strings()
        }
        val singular = originalClasses.single { it.type == SINGULAR }

        val patched = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "6.3.5.8",
            patchNames = setOf("Enable Premium", "Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = patched.associateBy { it.type }
        fun patchedMethod(owner: ClassDef, method: Method) =
            (byType[owner.type] ?: error("${owner.type} not found")).method(method.name, method.params())

        // Enable Premium: the entitlement flag answers true.
        assertForcedBoolean(patchedMethod(flagClass, flag), expected = true, label = "${flagClass.type}.${flag.name}() (premium flag)")

        // Disable ads: no ad type is allowed (banner, interstitial and rewarded end through the
        // app's "forbidden" result) and the banner slot has no reserved height.
        assertForcedBoolean(patchedMethod(adTypeClass, adType), expected = false, label = "${adTypeClass.type}.${adType.name} (allowed ad type)")
        assertReturnsInt(patchedMethod(bannerClass, bannerHeight), expected = 0, label = "${bannerClass.type}.${bannerHeight.name}() (banner height)")

        // Disable ads 3: the banner collector forces the received Boolean true right after reading it.
        val collectorInsns = patchedMethod(collectorClass, collector).instructions()
        val readAt = collectorInsns.indexOfFirst {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Ljava/lang/Boolean;" && call.name == "booleanValue"
        }
        check(readAt >= 0 && collectorInsns[readAt + 1].opcode == Opcode.MOVE_RESULT && collectorInsns[readAt + 2].opcode == Opcode.CONST_16 &&
            (collectorInsns[readAt + 2] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA ==
            (collectorInsns[readAt + 1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA &&
            (collectorInsns[readAt + 2] as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 1) {
            "banner collector does not force the premium branch right after Boolean.booleanValue()"
        }

        // Disable ads 4: the splash's first-interstitial wait returns null at once.
        val waitInsns = patchedMethod(waitClass, wait).instructions()
        check(waitInsns.getOrNull(0)?.opcode == Opcode.CONST_4 && waitInsns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
            (waitInsns[0] as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 0) {
            "${waitClass.type}.${wait.name} (splash interstitial wait) does not return null first"
        }
        check(splashClass.type != waitClass.type) { "the wait helper should not be in the splash class itself" }

        // Disable telemetry 1: deactivated flag reads TRUE, Crashlytics getter false, sessions FALSE.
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

        // Disable telemetry 2: the analytics user id entry returns the saved (or newly saved) UUID
        // before it builds the Firebase coroutine. Its two leading field reads are the same chain
        // stock reads before "app_instance_id" in the coroutine.
        val stockInsns = idClass.methods.single { it.name == "invokeSuspend" && "app_instance_id" in it.strings() }.instructions()
        val keyAt = stockInsns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "app_instance_id" }
        fun fieldKey(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
            ((insn as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.FieldReference)
                .let { "${it.definingClass}->${it.name}:${it.type}" }
        val entryInsns = patchedMethod(entryClass, entry).instructions()
        fun calls(name: String) = entryInsns.take(40).any { (((it as? ReferenceInstruction)?.reference) as? MethodReference)?.name == name }
        val returnAt = entryInsns.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        check(entryInsns[0].opcode == Opcode.IGET_OBJECT && entryInsns[1].opcode == Opcode.IGET_OBJECT &&
            fieldKey(entryInsns[0]) == fieldKey(stockInsns[keyAt - 2]) && fieldKey(entryInsns[1]) == fieldKey(stockInsns[keyAt - 1]) &&
            (entryInsns[2] as? ReferenceInstruction)?.reference.let { (it as? StringReference)?.string == "app_instance_id" } &&
            returnAt in 10..30 && calls("getString") && calls("randomUUID") && calls("putString") && calls("apply")) {
            "analytics user id entry does not read, create and save the app_instance_id first: ${entryInsns.take(30).map { it.opcode }}"
        }

        // Disable telemetry 3: every concrete Singular init/event/revenue answers false, the rest return at once.
        val booleans = setOf("init", "event", "eventJSON", "revenue", "customRevenue")
        val voids = setOf(
            "adRevenue", "setFCMDeviceToken", "setGCMDeviceToken", "setCustomUserId", "setDeviceCustomUserId",
            "onActivityResumed", "onActivityPaused",
        )
        var checkedInit = 0
        for (m in singular.methods.filter { it.implementation != null }) {
            val label = "$SINGULAR.${m.name}${m.params()}"
            if (m.name in booleans && m.returnType == "Z") {
                assertForcedBoolean(patchedMethod(singular, m), expected = false, label = label)
                if (m.name == "init") checkedInit++
            } else if (m.name in voids && m.returnType == "V") {
                assertReturnsEarlyVoid(patchedMethod(singular, m), label)
            }
        }
        check(checkedInit >= 2) { "expected both Singular.init overloads patched, found $checkedInit" }
    }
}

