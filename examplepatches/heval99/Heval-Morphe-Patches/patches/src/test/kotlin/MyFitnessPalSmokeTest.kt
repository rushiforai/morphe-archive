import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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

private const val PKG = "com.myfitnesspal.android"
private const val ENTITLEMENTS = "Lcom/myfitnesspal/queryenvoy/domain/model/subscriptions/entitlements/"

private val MFP_PATCHES = setOf(
    "Enable Premium+",
    "Disable telemetry",
    "Disable ads",
)

private fun Instruction.stringValue(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun List<ClassDef>.methodsWithString(matches: (String) -> Boolean): List<Method> =
    flatMap { it.methods }.filter { method -> method.instructions().any { it.stringValue()?.let(matches) == true } }

class MyFitnessPalSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)

    private fun ReferenceInstruction?.field(): FieldReference? = this?.reference as? FieldReference

    private fun assertReturnsEnumConstant(
        method: Method,
        enumType: String,
        field: String,
        label: String,
    ) {
        val insns = method.instructions()
        val first = insns.getOrNull(0) as? ReferenceInstruction
        val ref = first.field()
        assertTrue(
            first != null && first.opcode == Opcode.SGET_OBJECT &&
                ref != null && ref.definingClass == enumType && ref.name == field,
            "$label does not return $enumType.$field; first instruction is ${first?.opcode} $ref",
        )
        assertTrue(
            insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "$label does not return immediately; second instruction is ${insns.getOrNull(1)?.opcode}",
        )
    }

    /** The companion's static (String) -> enum parser, found by shape like the patch does. */
    private fun List<ClassDef>.companionParser(enumType: String): Method =
        filter { it.type.startsWith(enumType.removeSuffix(";") + "\$") }
            .flatMap { it.methods }
            .filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == enumType &&
                    it.params() == listOf("Ljava/lang/String;")
            }
            .singleOrNull() ?: error("no single (String) -> $enumType companion parser")

    private fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

    private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

    /** Index of the instruction a branch at [index] jumps to (offsets are in code units). */
    private fun List<Instruction>.branchTarget(index: Int): Int {
        val starts = runningFold(0) { acc, insn -> acc + insn.codeUnits }
        val target = starts[index] + (this[index] as OffsetInstruction).codeOffset
        return starts.indexOf(target)
    }

    private fun assertDisableAds(classes: List<ClassDef>) {
        // Ads 1: Feature.AdFree answers true in the entitlement check, everything else runs the stock lookup.
        val feature = "${ENTITLEMENTS}Feature;"
        val entitlement = "${ENTITLEMENTS}Entitlement;"
        val checks = classes.flatMap { cls -> cls.methods.map { cls to it } }.filter { (_, m) ->
            m.returnType == "Z" && m.params() == listOf(feature) && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.instructions().any { it.methodRef()?.name == "morpheHasFeature" }
        }
        assertTrue(checks.size == 1, "expected one patched entitlement check, found ${checks.size}")
        val (checkClass, check) = checks.single()
        val body = check.instructions()
        assertTrue(
            body.size == 3 && body[0].opcode == Opcode.INVOKE_STATIC && body[1].opcode == Opcode.MOVE_RESULT &&
                body[2].opcode == Opcode.RETURN,
            "entitlement check is not a plain delegation to the helper: ${body.map { it.opcode }}",
        )
        val call = body[0] as FiveRegisterInstruction
        assertTrue(
            call.registerC == 0 && call.registerD == 1 && call.registerCount == 2 &&
                (body[0].methodRef()?.definingClass == checkClass.type) &&
                (body[1] as OneRegisterInstruction).registerA == 0 && (body[2] as OneRegisterInstruction).registerA == 0,
            "entitlement check does not pass (this, feature) in p0/p1 and return p0",
        )
        val helper = checkClass.methods.single { it.name == "morpheHasFeature" }
        assertTrue(AccessFlags.STATIC.isSet(helper.accessFlags) && helper.returnType == "Z", "helper is not a static boolean method")
        assertTrue(helper.implementation!!.registerCount == 4, "helper register count ${helper.implementation!!.registerCount}, expected 4 (v0,v1,p0,p1)")
        val h = helper.instructions()
        // registers: v0 = 0, v1 = 1, p0 (this) = 2, p1 (feature) = 3
        val adFreeRead = h[0]
        assertTrue(
            adFreeRead.opcode == Opcode.SGET_OBJECT && adFreeRead.fieldRef()?.definingClass == feature &&
                adFreeRead.fieldRef()?.name == "AdFree" && (adFreeRead as OneRegisterInstruction).registerA == 0,
            "helper does not start with sget-object v0, Feature.AdFree",
        )
        val guard = h[1] as TwoRegisterInstruction
        assertTrue(
            guard.opcode == Opcode.IF_NE && guard.registerA == 3 && guard.registerB == 0,
            "helper guard is not if-ne p1, v0",
        )
        assertTrue(
            h[2].opcode == Opcode.CONST_4 && (h[2] as OneRegisterInstruction).registerA == 0 &&
                (h[2] as NarrowLiteralInstruction).narrowLiteral == 1 &&
                h[3].opcode == Opcode.RETURN && (h[3] as OneRegisterInstruction).registerA == 0,
            "helper does not return true for AdFree",
        )
        // The guard jumps to the stock lookup: getClass(p1), j(p0, p1), move-result, Entitled compare.
        val stock = h.branchTarget(1)
        assertTrue(stock == 4, "helper guard jumps to $stock, expected the stock lookup at 4")
        assertTrue(
            h[4].opcode == Opcode.INVOKE_VIRTUAL && h[4].methodRef()?.name == "getClass" &&
                (h[4] as FiveRegisterInstruction).registerC == 3,
            "stock null check missing",
        )
        val lookup = h[5] as FiveRegisterInstruction
        assertTrue(
            lookup.opcode == Opcode.INVOKE_VIRTUAL && lookup.methodRef()?.returnType == entitlement &&
                lookup.methodRef()?.parameterTypes?.map { it.toString() } == listOf(feature) &&
                lookup.registerC == 2 && lookup.registerD == 3,
            "stock entitlement lookup not called with (p0, p1)",
        )
        assertTrue(
            h[6].opcode == Opcode.MOVE_RESULT_OBJECT && (h[6] as OneRegisterInstruction).registerA == 0 &&
                h[7].opcode == Opcode.SGET_OBJECT && h[7].fieldRef()?.name == "Entitled" &&
                (h[7] as OneRegisterInstruction).registerA == 1 &&
                h[8].opcode == Opcode.IF_NE && (h[8] as TwoRegisterInstruction).registerA == 0 &&
                (h[8] as TwoRegisterInstruction).registerB == 1,
            "stock Entitled comparison changed",
        )
        assertTrue(
            h[9].opcode == Opcode.CONST_4 && (h[9] as NarrowLiteralInstruction).narrowLiteral == 1 &&
                h[10].opcode == Opcode.RETURN && h[11].opcode == Opcode.CONST_4 &&
                (h[11] as NarrowLiteralInstruction).narrowLiteral == 0 && h[12].opcode == Opcode.RETURN &&
                h.size == 13 && h.branchTarget(8) == 11,
            "stock result tail changed",
        )

        // Ads 2: the ad-free Boolean flow emits true on both branches. Found like the patch does: the
        // one emit method that reads Feature.AdFree.
        val emits = classes.flatMap { it.methods }.filter { m ->
            m.name == "emit" && m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == "AdFree" }
        }
        assertTrue(emits.size == 1, "expected one ad-free flow emit, found ${emits.size}")
        val insns = emits.single().instructions()
        val adFree = insns.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == "AdFree" }
        val entitled = (adFree until insns.size).first { insns[it].fieldRef()?.name == "Entitled" }
        val valueOf = (entitled until insns.size).first {
            insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].methodRef()?.name == "valueOf" &&
                insns[it].methodRef()?.definingClass == "Ljava/lang/Boolean;"
        }
        val arg = (insns[valueOf] as FiveRegisterInstruction).registerC
        val compare = (entitled + 1 until valueOf).single { insns[it].opcode == Opcode.IF_NE }
        val notEntitled = insns[valueOf - 1]
        assertTrue(
            notEntitled.opcode == Opcode.CONST_4 && (notEntitled as OneRegisterInstruction).registerA == arg &&
                (notEntitled as NarrowLiteralInstruction).narrowLiteral == 1,
            "the not-entitled branch of the ad-free flow is not const/4 v$arg, 0x1: ${notEntitled.opcode}",
        )
        // The stock entitled branch (move vArg, v<true>) stays, and the compare still jumps to the patched const.
        assertTrue(
            insns[compare + 1].opcode == Opcode.MOVE && (insns[compare + 1] as TwoRegisterInstruction).registerA == arg &&
                insns.branchTarget(compare) == valueOf - 1,
            "ad-free flow branches changed shape",
        )
    }

    @Test
    fun `MyFitnessPal patches force the entitlement parsers`() {
        val root = repoRoot()
        val apk = File(root, "apks/myfitnesspal/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "26.47.0",
            patchNames = MFP_PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // Enable Premium+: both server-string parsers return the top constant at once.
        assertReturnsEnumConstant(
            classes.companionParser("${ENTITLEMENTS}Entitlement;"),
            enumType = "${ENTITLEMENTS}Entitlement;",
            field = "Entitled",
            label = "Entitlement parser",
        )
        assertReturnsEnumConstant(
            classes.companionParser("${ENTITLEMENTS}Tier;"),
            enumType = "${ENTITLEMENTS}Tier;",
            field = "PremiumPlus",
            label = "Tier parser",
        )

        // Disable ads (applied together with Enable Premium+ and Disable telemetry: they must coexist).
        assertDisableAds(classes)

        // Disable telemetry 1: Crashlytics arbiter getter = the ()Z call after monitor-enter in the
        // registrar lambda that reads the collection flag; plus the Firebase switches.
        val registrar = classes.methodsWithString { it == "firebase_crashlytics_collection_enabled" }.single()
        // Found independently of the patch's monitor-enter window: of every ()Z virtual call in the
        // lambda, exactly one targets a synchronized instance method of an emitted class.
        val getters = registrar.instructions().mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> it.opcode == Opcode.INVOKE_VIRTUAL && ref.returnType == "Z" && ref.parameterTypes.isEmpty() }
        }.distinct().flatMap { ref ->
            classes.filter { it.type == ref.definingClass }.flatMap { it.methods }.filter {
                it.name == ref.name && it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                    AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
        }
        assertTrue(getters.size == 1, "expected one synchronized Crashlytics getter called by the registrar lambda, found ${getters.map { it.name }}")
        val getter = getters.single()
        assertFirebaseSwitchesForced(
            classes,
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
            crashlyticsGetter = getter,
        )

        // 2: Amplitude.process(event) returns at once (every concrete match).
        val amplitude = classes.methodsWithString { it.startsWith("Logged event with type: ") }
            .filter { it.returnType == "V" && it.params().size == 1 }
        assertTrue(amplitude.isNotEmpty(), "no Amplitude.process found")
        amplitude.forEach { assertReturnsEarlyVoid(it, "Amplitude.process ${it.definingClass}->${it.name}") }

        // 3: the Facebook SDK app-event funnel returns at once.
        val facebook = classes.methodsWithString { it.startsWith("KillSwitch is enabled and fail to log app event") }
            .filter {
                it.returnType == "V" &&
                    it.params() == listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
            }
        assertTrue(facebook.size == 1, "expected one Facebook logEvent funnel, found ${facebook.size}")
        assertReturnsEarlyVoid(facebook.single(), "Facebook logEvent funnel")

        // 4: AppsFlyer reporting calls of the SDK's own AppsFlyerLib subclass return at once; the deep
        // link entry points stay untouched.
        val appsFlyer = classes.filter { it.superclass == "Lcom/appsflyer/AppsFlyerLib;" }.single().methods
            .filter { it.implementation != null }
        for (name in listOf("start", "logEvent", "setCustomerIdAndLogSession")) {
            val overloads = appsFlyer.filter { it.name == name && it.returnType == "V" }
            assertTrue(overloads.isNotEmpty(), "no concrete AppsFlyerLib.$name")
            overloads.forEach { assertReturnsEarlyVoid(it, "AppsFlyerLib.$name(${it.params()})") }
        }
        for (name in listOf("logSession", "logAdRevenue", "updateServerUninstallToken")) {
            appsFlyer.filter { it.name == name && it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) }
                .forEach { assertReturnsEarlyVoid(it, "AppsFlyerLib.$name(${it.params()})") }
        }
        for (name in listOf("performOnDeepLinking", "subscribeForDeepLink", "init")) {
            appsFlyer.filter { it.name == name }.forEach {
                assertTrue(
                    it.instructions().firstOrNull()?.opcode != Opcode.RETURN_VOID,
                    "AppsFlyerLib.$name must stay functional (deep links)",
                )
            }
        }
    }
}
