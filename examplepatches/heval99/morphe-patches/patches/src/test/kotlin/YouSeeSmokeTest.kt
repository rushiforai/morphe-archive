import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "yiuo.mobile.tv"
private const val VERSION = "13.13.0 (build 22073)"
private const val ANALYTICS_REGISTRAR =
    "Lcom/google/firebase/analytics/connector/internal/AnalyticsConnectorRegistrar;"
private const val NIELSEN_APP_SDK = "Lcom/nielsen/app/sdk/AppSdk;"

class YouSeeSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable telemetry sets the Firebase switches, drops the analytics component and stops Mixpanel and Nielsen`() {
        val root = repoRoot()
        val apk = File(root, "apks/yousee/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // 1. The analytics component registers nothing.
        val registrar = classes.singleOrNull { it.type == ANALYTICS_REGISTRAR }
            ?: error("$ANALYTICS_REGISTRAR not found in emitted dexes")
        val getComponents = registrar.methods.single {
            it.name == "getComponents" && it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/util/List;"
        }
        val insns = getComponents.instructions().toList()
        val first = insns.getOrNull(0)
        val field = (first as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            first?.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/util/Collections;" &&
                field.name == "EMPTY_LIST" && insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "$ANALYTICS_REGISTRAR.getComponents() does not return an empty component list; got " +
                insns.take(3).map { it.opcode },
        )

        // 2. The Firebase switches (all four SDKs and the ad ID) are forced in the bytecode; the
        // manifest is no longer edited, so component discovery stays declared as in stock.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = true)

        // 3. Mixpanel hasOptedOutTracking(), found like the patch does (the only ()Z caller of the
        // opt-out flag reader), answers true.
        fun Method.strings() = instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        fun Method.calls(owner: String, name: String) = instructions().any {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == owner && call.name == name
        }
        val methods = classes.flatMap(ClassDef::getMethods)
        val optOutReader = methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                it.strings().containsAll(listOf("Cannot read opt out flag from sharedPreferences.", "opt_out_"))
        }
        val optOutCheck = methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.calls(optOutReader.definingClass, optOutReader.name)
        }
        assertForcedBoolean(optOutCheck, expected = true, label = "Mixpanel hasOptedOutTracking ${optOutCheck.definingClass}->${optOutCheck.name}")

        // 4. Nielsen: the wrapper (the class outside the SDK whose constructor builds an AppSdk) ...
        val stockCtor = { m: Method -> StockMethods.find(m) ?: error("${m.definingClass}.<init> not in the stock APK") }
        val wrapper = classes.single { classDef ->
            !classDef.type.startsWith("Lcom/nielsen/") &&
                classDef.methods.any { it.name == "<init>" && StockMethods.find(it)?.calls(NIELSEN_APP_SDK, "<init>") == true }
        }
        val ctor = wrapper.methods.single { it.name == "<init>" && stockCtor(it).calls(NIELSEN_APP_SDK, "<init>") }
        val ctorInsns = ctor.instructions()
        val stockInsns = stockCtor(ctor).instructions()
        val store = ctorInsns.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT }
        // ... returns right after its first field store, which is the stock store (same registers and field) ...
        assertTrue(store > 0 && ctorInsns.getOrNull(store + 1)?.opcode == Opcode.RETURN_VOID,
            "${wrapper.type}.<init> does not return after its first field store; got ${ctorInsns.take(store + 2).map { it.opcode }}")
        val stockStore = stockInsns[stockInsns.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT }] as TwoRegisterInstruction
        val patchedStore = ctorInsns[store] as TwoRegisterInstruction
        assertTrue(
            patchedStore.registerA == stockStore.registerA && patchedStore.registerB == stockStore.registerB &&
                (patchedStore as ReferenceInstruction).reference.toString() == (stockStore as ReferenceInstruction).reference.toString(),
            "${wrapper.type}.<init>: the first field store differs from stock",
        )
        assertTrue(ctorInsns.take(store + 2).none { (it as? ReferenceInstruction)?.reference.toString() == NIELSEN_APP_SDK },
            "${wrapper.type}.<init> still builds the AppSdk before returning")
        // ... and every wrapper method that used the AppSdk field returns at once.
        val readers = wrapper.methods.filter { method ->
            method.name != "<init>" && (StockMethods.find(method) ?: method).instructions().any {
                it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == NIELSEN_APP_SDK
            }
        }
        assertTrue(readers.size >= 5, "expected at least five AppSdk users in ${wrapper.type}, found ${readers.map { it.name }}")
        readers.forEach { assertReturnsEarlyVoid(it, label = "${wrapper.type}->${it.name}(${it.parameterTypes.joinToString()})") }
    }
}
