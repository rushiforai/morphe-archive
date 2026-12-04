import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile

private const val PKG = "no.fishbuddy_playground.app"
private const val LOGROCKET_CORE = "Lcom/logrocket/core/LogRocketCore;"
private const val MAPBOX_TELEMETRY = "Lcom/mapbox/maps/module/telemetry/MapTelemetryImpl;"

class FishBuddySmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings() =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    @Test
    fun `Enable Premium forces User hasPremium and Disable telemetry changes the real code`() {
        val root = repoRoot()
        val apk = File(root, "apks/fishbuddy/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Locate the targets in the unpatched dex the same way the patch does (strings, shapes).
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

        // The one LogRocket initialiser: the static void that constructs LogRocketCore.
        val logRocketInits = findAll { cls, m ->
            cls.type == LOGROCKET_CORE && m.returnType == "V" && m.instructions().any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == LOGROCKET_CORE && call.name == "<init>"
            }
        }
        check(logRocketInits.size == 1) { "expected one LogRocket initialiser, found ${logRocketInits.map { it.second.name }}" }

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
        val sessionOverrides = findAll { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.params().isEmpty() && "firebase_sessions_enabled" in m.strings()
        }
        check(sessionOverrides.size == 1) { "expected one sessions override, found ${sessionOverrides.map { it.second.name }}" }
        val mapbox = originalClasses.single { it.type == MAPBOX_TELEMETRY }

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "11.0.158",
            patchNames = setOf("Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun patchedMethod(owner: ClassDef, method: Method) =
            (byType[owner.type] ?: error("${owner.type} not found")).method(method.name, method.params())

        val user = classes.firstOrNull { it.type == "Lno/fishbuddy/app/data/models/User;" }
            ?: error("User model not found in emitted dexes")

        assertForcedBoolean(
            user.method("hasPremium"),
            expected = true,
            label = "User.hasPremium()",
        )

        // Disable telemetry 1: LogRocket is never constructed (the initialiser returns first).
        val (initClass, init) = logRocketInits.single()
        assertReturnsEarlyVoid(patchedMethod(initClass, init), "${initClass.type}.${init.name} (LogRocket init)")

        // Disable telemetry 1b: LogRocket's startup provider onCreate() returns true at once.
        val providerOriginal = originalClasses.single { it.type == "Lcom/logrocket/core/ApplicationInitProvider;" }
            .methods.single { it.name == "onCreate" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        check(providerOriginal.implementation != null) { "ApplicationInitProvider.onCreate has no implementation" }
        assertForcedBoolean(
            patchedMethod(
                originalClasses.single { it.type == "Lcom/logrocket/core/ApplicationInitProvider;" },
                providerOriginal,
            ),
            expected = true,
            label = "ApplicationInitProvider.onCreate() (LogRocket startup provider)",
        )

        // Disable telemetry 2: each analytics-deactivated read keeps its Boolean in the stock
        // register: the forced Boolean.TRUE is written to the register the get(String) result
        // landed in, right after the move-result-object.
        for ((cls, m) in deactivatedReaders) {
            val insns = patchedMethod(cls, m).instructions()
            val forced = insns.indices.filter { i ->
                insns[i].opcode == Opcode.SGET_OBJECT &&
                    (insns[i] as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->TRUE")
            }
            check(forced.isNotEmpty()) { "${cls.type}.${m.name} does not force Boolean.TRUE for the analytics deactivated flag" }
            for (i in forced) {
                check(i > 0 && insns[i - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (insns[i - 1] as OneRegisterInstruction).registerA == (insns[i] as OneRegisterInstruction).registerA) {
                    "${cls.type}.${m.name}: Boolean.TRUE is not written over the preceding move-result-object register"
                }
            }
        }
        val (crashClass, crashGetter) = crashGetters.single()
        assertForcedBoolean(patchedMethod(crashClass, crashGetter), expected = false, label = "${crashClass.type}.${crashGetter.name}() (Crashlytics collection)")
        // The shared check also covers the ad-id FALSE reads and the absence of Firebase Performance.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)
        val (sessionClass, sessionOverride) = sessionOverrides.single()
        val sessions = patchedMethod(sessionClass, sessionOverride).instructions()
        check(sessions.getOrNull(0)?.opcode == Opcode.SGET_OBJECT &&
            (sessions[0] as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->FALSE") &&
            sessions.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
            (sessions[1] as OneRegisterInstruction).registerA == (sessions[0] as OneRegisterInstruction).registerA) {
            "sessions override does not return Boolean.FALSE first"
        }

        // Disable telemetry 3: Mapbox's Java telemetry senders return at once, shouldSendEvents() is false.
        val senders = setOf("onAppUserTurnstileEvent", "onPerformanceEvent", "sendMapLoadEvent", "sendEvent")
        var patchedSenders = 0
        for (m in mapbox.methods.filter { it.implementation != null }) {
            val label = "$MAPBOX_TELEMETRY.${m.name}${m.params()}"
            if (m.name in senders && m.returnType == "V") {
                assertReturnsEarlyVoid(patchedMethod(mapbox, m), label)
                patchedSenders++
            } else if (m.name == "shouldSendEvents" && m.returnType == "Z" && m.params().isEmpty()) {
                assertForcedBoolean(patchedMethod(mapbox, m), expected = false, label = label)
                patchedSenders++
            }
        }
        check(patchedSenders == 6) { "expected both turnstile overloads, performance, map load, sendEvent and shouldSendEvents patched, found $patchedSenders" }
    }
}
