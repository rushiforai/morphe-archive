import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "app.prolauncher"
private const val SUBSCRIBER_INFO = "Lapp/prolauncher/data/SubscriberInfo;"

class ProLauncherSmokeTest {

    @TempDir
    lateinit var workDir: File

    // Mirrors the patch: a no-arg Z method of the kept SubscriberInfo that loads isPro:Z.
    // After patching the iget-boolean stays behind the forced return, so the shape still holds.
    private fun Method.readsIsPro(): Boolean =
        returnType == "Z" && parameterTypes.isEmpty() &&
            instructions().any { instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IGET_BOOLEAN && field != null &&
                    field.definingClass == SUBSCRIBER_INFO && field.name == "isPro" && field.type == "Z"
            }

    // Mirrors the patch: the obfuscated prefs getter is the no-arg Z method that loads the
    // "IS_PRO" key, reads it with SharedPreferences.getBoolean and then calls the no-arg Z trial
    // check (found by shape, R8-proof). The v2.4.3 "trial just ended" reader of "IS_PRO" has no Z
    // call after the pref read, so it does not count.
    private fun Method.readsIsProPref(): Boolean {
        if (returnType != "Z" || parameterTypes.isNotEmpty()) return false
        val refs = instructions().mapNotNull { (it as? ReferenceInstruction)?.reference }
        if (refs.none { it is StringReference && it.string == "IS_PRO" }) return false
        val getBoolean = refs.indexOfFirst {
            it is MethodReference && it.definingClass == "Landroid/content/SharedPreferences;" &&
                it.name == "getBoolean"
        }
        return getBoolean >= 0 && refs.drop(getBoolean + 1).any {
            it is MethodReference && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
    }

    // Mirrors the Disable telemetry fingerprint: Crashlytics' arbiter getter, the synchronized instance
    // ()Z with the "FirebaseCrashlytics" tag and a Log.isLoggable call (the log line is stripped).
    private fun Method.isCrashlyticsArbiterGetter(): Boolean =
        returnType == "Z" && parameterTypes.isEmpty() && implementation != null &&
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags) &&
            instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "FirebaseCrashlytics" } &&
            instructions().any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/util/Log;" && call.name == "isLoggable"
            }

    // Opcode and reference of every instruction: equal lists mean the stock code.
    private fun Method.code(): List<String> = instructions().map { insn ->
        "${insn.opcode} ${(insn as? ReferenceInstruction)?.reference}"
    }

    // The forced return is prepended; everything behind it is the stock body.
    private fun assertStockBehind(method: Method, prepended: Int, label: String) {
        val stock = StockMethods.find(method) ?: error("stock $label not found")
        assertEquals(stock.code(), method.code().drop(prepended), "$label: the stock body behind the forced return changed")
    }

    @Test
    fun `Enable Premium forces the IS_PRO pref getter and SubscriberInfo isPro, Disable telemetry turns off Crashlytics and Sessions`() {
        val root = repoRoot()
        val apk = File(root, "apks/prolauncher/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "v2.4.5",
            patchNames = setOf("Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // The prefs getter (IS_PRO || trial) that the Interrupt switch, the Pro menu items and
        // most feature gates read. Exactly one method has that shape.
        val prefGetters = classes.flatMap { cls -> cls.methods.filter { it.readsIsProPref() } }
        assertEquals(1, prefGetters.size, "IS_PRO pref getters: ${prefGetters.map { "${it.definingClass}->${it.name}" }}")
        prefGetters.forEach {
            assertForcedBoolean(it, expected = true, label = "${it.definingClass}->${it.name}() (IS_PRO pref)")
        }

        val subscriberInfo = classes.firstOrNull { it.type == SUBSCRIBER_INFO }
            ?: error("$SUBSCRIBER_INFO not found in emitted dexes")

        // Both readers of the field: the getter the Compose screens call, and component1().
        val readers = subscriberInfo.methods.filter { it.readsIsPro() }
        assertEquals(setOf("isPro", "component1"), readers.map { it.name }.toSet(), "isPro readers")
        readers.forEach { assertForcedBoolean(it, expected = true, label = "$SUBSCRIBER_INFO.${it.name}()") }

        // Disable telemetry: the Crashlytics arbiter getter answers false and the Sessions local
        // override Boolean.FALSE; Analytics and Performance have no key in the dex.
        val arbiters = classes.flatMap { cls -> cls.methods.filter { it.isCrashlyticsArbiterGetter() } }
        assertEquals(1, arbiters.size, "Crashlytics arbiter getters: ${arbiters.map { "${it.definingClass}->${it.name}" }}")
        val arbiter = arbiters.single()
        assertFirebaseSwitchesForced(
            classes, analytics = false, crashlytics = true, sessions = true, performance = false, crashlyticsGetter = arbiter,
        )
        assertStockBehind(arbiter, prepended = 2, label = "${arbiter.definingClass}->${arbiter.name}() (Crashlytics arbiter)")
        val sessionsOverride = classes.flatMap { it.methods }.single { method ->
            method.returnType == "Ljava/lang/Boolean;" && method.parameterTypes.isEmpty() &&
                method.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "firebase_sessions_enabled" }
        }
        assertStockBehind(sessionsOverride, prepended = 2, label = "${sessionsOverride.definingClass}->${sessionsOverride.name}() (Sessions override)")
    }
}
