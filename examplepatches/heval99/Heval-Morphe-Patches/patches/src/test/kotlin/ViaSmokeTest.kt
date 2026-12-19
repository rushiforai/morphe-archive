import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.ResourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

private const val PKG = "mark.via.gp"
private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

class ViaSmokeTest {

    @TempDir
    lateinit var workDir: File

    // Mirrors the patch: the (String, Map)V method that calls FirebaseAnalytics' only
    // (String, Bundle)V method (logEvent, R8-renamed). The call stays behind the early return.
    private fun Method.isFirebaseLogEventSink(): Boolean =
        returnType == "V" &&
            parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/util/Map;") &&
            instructions().any { instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_VIRTUAL && call != null &&
                    call.definingClass == FIREBASE_ANALYTICS && call.returnType == "V" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
            }

    private fun Patch.withDependencies(): Set<Patch> =
        setOf(this) + dependencies.flatMap { it.withDependencies() }

    private fun File.entry(name: String): ByteArray =
        ZipFile(this).use { zip -> zip.getInputStream(zip.getEntry(name) ?: error("$name not in $this")).readBytes() }

    @Test
    fun `Disable telemetry stops the Firebase event sink and turns off Analytics and Crashlytics in the bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/via/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val allPatches = loadAllPatches(newestPatchBundle(root))
        var patchedApk: File? = null
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "7.6.1",
            patchNames = setOf("Disable telemetry"),
            allPatches = allPatches,
            onPatchedApk = { patchedApk = it },
        )
        val diagnostics = "emitted classes=${classes.size}"

        // 1. Firebase Analytics (deactivated TRUE, ad ID FALSE) and the Crashlytics arbiter getter
        // (false) are forced where the SDKs read them; Sessions and Performance are not in the dex.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = false, performance = false)

        // 2. The tracker's event sink: exactly one, and it returns at once.
        val sinks = classes.flatMap { cls -> cls.methods.filter { it.isFirebaseLogEventSink() } }
        assertEquals(1, sinks.size, "Firebase event sinks: ${sinks.map { "${it.definingClass}->${it.name}" }}")
        sinks.forEach { assertReturnsEarlyVoid(it, "${it.definingClass}->${it.name}(String, Map)", diagnostics) }

        // 3. No resource patch any more: Disable telemetry has no resource patch in its dependency
        // tree, and the patched APK keeps the stock AndroidManifest.xml and resources.arsc bytes.
        val patch = allPatches.single { it.name == "Disable telemetry" && it.compatibility.orEmpty().any { c -> c.packageName == PKG } }
        val resourcePatches = patch.withDependencies().filterIsInstance<ResourcePatch>()
        assertTrue(resourcePatches.isEmpty(), "Disable telemetry still pulls in resource patches: $resourcePatches")
        val output = patchedApk ?: error("no patched APK")
        for (name in listOf("AndroidManifest.xml", "resources.arsc")) {
            assertArrayEquals(apk.entry(name), output.entry(name), "$name differs from stock")
        }
    }
}
