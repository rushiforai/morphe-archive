import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "dk.tv2.tv2play"
private const val VERSION = "2026.12-1"
private const val ANALYTICS_DEACTIVATED_KEY = "firebase_analytics_collection_deactivated"

private val TELEMETRY_META = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
)

class Tv2PlaySmokeTest {

    private fun Method.strings(): List<String> =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun Method.calls(owner: String, name: String) =
        instructions().any { it.methodRef()?.let { ref -> ref.definingClass == owner && ref.name == name } == true }

    /** Returns at once, with the stock body (still calling [owner].[name]) kept behind the return. */
    private fun assertReturnsEarlyKeepingBody(method: Method, owner: String, name: String) {
        val label = "${method.definingClass}->${method.name}"
        assertReturnsEarlyVoid(method, label)
        assertTrue(method.calls(owner, name), "$label lost its stock $owner->$name call behind the early return")
    }

    @Test
    fun `Disable ads skips client-side ad breaks, Disable telemetry stops every reporter, Disable rating prompts stops the review flow`() {
        val root = repoRoot()
        val apk = File(root, "apks/tv2play/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable ads", "Disable telemetry", "Disable rating prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun cls(type: String): ClassDef = byType[type] ?: error("$type not found in the patched classes")

        // Ads: every ad URL isBlank result in ImaAdStreamController.verify is forced true right
        // before the stock branch that reads it; the "Dai" (server-side) checks stay as they were.
        val verify = cls("Ldk/tv2/player/core/stream/ad/ImaAdStreamController;")
            .method("verify", listOf("Ldk/tv2/player/core/stream/Stream;", "Lkotlin/jvm/functions/Function1;"))
        assertChangedFromStock(verify, "ImaAdStreamController.verify")
        val verifyInsns = verify.instructions()
        val blankChecks = verifyInsns.indices.filter { verifyInsns[it].methodRef()?.name == "isBlank" }
        assertTrue(blankChecks.size == 2, "expected the Ad and MediaAdStream URL checks in verify, found ${blankChecks.size}")
        for (call in blankChecks) {
            val move = verifyInsns[call + 1] as? OneRegisterInstruction
            val forced = verifyInsns.getOrNull(call + 2)
            val branch = verifyInsns.getOrNull(call + 3)
            assertTrue(
                verifyInsns[call + 1].opcode == Opcode.MOVE_RESULT && move != null &&
                    forced?.opcode == Opcode.CONST_4 && (forced as NarrowLiteralInstruction).narrowLiteral == 1 &&
                    (forced as OneRegisterInstruction).registerA == move.registerA &&
                    branch?.opcode == Opcode.IF_EQZ && (branch as OneRegisterInstruction).registerA == move.registerA,
                "isBlank at $call is not forced true into the register its stock if-eqz reads",
            )
        }
        val daiChecks = verifyInsns.count {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "Dai"
        }
        assertTrue(daiChecks == 2, "the Dai vendor checks in verify changed (found $daiChecks)")
        assertTrue(
            verify.calls("Ldk/tv2/player/core/stream/StreamListenersHolder;", "onAdBreakFinished"),
            "verify no longer ends a blank ad break through onAdBreakFinished",
        )

        // Telemetry, Adobe: page views, actions and lifecycle hits return early; push setup stays stock.
        val adobe = cls("Ldk/tv2/play/adobe/AdobeWrapper;")
        assertReturnsEarlyKeepingBody(adobe.method("trackState"), "Lcom/adobe/marketing/mobile/MobileCore;", "trackState")
        assertReturnsEarlyKeepingBody(adobe.method("trackAction"), "Lcom/adobe/marketing/mobile/MobileCore;", "trackAction")
        assertReturnsEarlyKeepingBody(adobe.method("lifecycleStart"), "Lcom/adobe/marketing/mobile/MobileCore;", "lifecycleStart")
        for (kept in listOf("registerExtensions", "configureWithAppID", "setPushIdentifier")) {
            assertTrue(
                adobe.method(kept).instructions().firstOrNull()?.opcode != Opcode.RETURN_VOID,
                "AdobeWrapper.$kept must stay stock (push campaigns)",
            )
        }

        // Telemetry, Adobe Media: every tracker call returns early, the constructor is stock.
        val mediaTracker = cls("Ldk/tv2/play/adobe/AdobeMediaTrackerWrapper;")
        val trackerCalls = mediaTracker.methods.filter { it.name != "<init>" && it.returnType == "V" && it.implementation != null }
        assertTrue(trackerCalls.size >= 9, "expected the Adobe media tracker calls, found ${trackerCalls.map { it.name }}")
        for (call in trackerCalls) {
            assertReturnsEarlyVoid(call, "AdobeMediaTrackerWrapper.${call.name}")
            assertTrue(
                call.instructions().any { it.methodRef()?.definingClass == "Lcom/adobe/marketing/mobile/MediaTracker;" },
                "AdobeMediaTrackerWrapper.${call.name} lost its stock MediaTracker call behind the early return",
            )
        }
        assertTrue(
            mediaTracker.method("<init>").instructions().firstOrNull()?.opcode != Opcode.RETURN_VOID,
            "AdobeMediaTrackerWrapper.<init> must stay stock",
        )

        // Telemetry, Nielsen: the AppSdk is never built and nothing is forwarded.
        val nielsen = cls("Ldk/tv2/player/nielsen/NielsenSDKWrapper;")
        assertReturnsEarlyKeepingBody(nielsen.method("onSessionStarted"), "Lkotlin/jvm/functions/Function1;", "invoke")
        assertReturnsEarlyKeepingBody(nielsen.method("play"), "Lcom/nielsen/app/sdk/AppSdk;", "play")
        assertReturnsEarlyKeepingBody(nielsen.method("loadMetadata"), "Lcom/nielsen/app/sdk/AppSdk;", "loadMetadata")
        assertReturnsEarlyKeepingBody(nielsen.method("setPlayheadPosition"), "Lcom/nielsen/app/sdk/AppSdk;", "setPlayheadPosition")
        assertReturnsEarlyKeepingBody(nielsen.method("stop"), "Lcom/nielsen/app/sdk/AppSdk;", "stop")
        assertReturnsEarlyKeepingBody(nielsen.method("end"), "Lcom/nielsen/app/sdk/AppSdk;", "end")

        // Telemetry, NPAW: no plugin initialisation, and the feature-flag plugin returns an empty list.
        assertReturnsEarlyKeepingBody(
            cls("Ldk/tv2/player/core/analytics/npaw/NpawManager;").method("initNpaw"),
            "Lcom/npaw/NpawPluginProvider;", "initialize\$default",
        )
        val components = cls("Ldk/tv2/featureflag/plugin_npaw/NpawPlugin;").method("createComponents")
        assertChangedFromStock(components, "NpawPlugin.createComponents")
        val componentInsns = components.instructions()
        val emptyList = componentInsns.getOrNull(0)?.methodRef()
        val listMove = componentInsns.getOrNull(1) as? OneRegisterInstruction
        val listReturn = componentInsns.getOrNull(2) as? OneRegisterInstruction
        assertTrue(
            componentInsns[0].opcode == Opcode.INVOKE_STATIC &&
                emptyList?.definingClass == "Ljava/util/Collections;" && emptyList.name == "emptyList" &&
                componentInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && listMove != null &&
                componentInsns[2].opcode == Opcode.RETURN_OBJECT && listReturn?.registerA == listMove.registerA,
            "NpawPlugin.createComponents does not return Collections.emptyList() first",
        )
        assertTrue(
            components.calls("Ldk/tv2/featureflag/plugin_npaw/YouboraInitializer;", "getYouboraPlugin"),
            "NpawPlugin.createComponents lost its stock body",
        )

        // Rating: the Play review flow is never requested.
        assertReturnsEarlyKeepingBody(
            cls("Ldk/tv2/tv2play/utils/review/InAppReviewHelper;").method("requestReview"),
            "Lcom/google/android/play/core/review/ReviewManager;", "requestReviewFlow",
        )

        // 1. The "firebase_analytics_collection_deactivated" read answers Boolean.TRUE.
        val readers = classes.flatMap { cls -> cls.methods }
            .filter { method -> ANALYTICS_DEACTIVATED_KEY in method.strings() }
        assertTrue(
            readers.size == 1,
            "expected one $ANALYTICS_DEACTIVATED_KEY reader, found " +
                readers.map { "${it.definingClass}.${it.name}" },
        )
        val insns = readers.single().instructions().toList()
        val keyIndex = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ANALYTICS_DEACTIVATED_KEY }
        assertTrue(keyIndex >= 0, "the $ANALYTICS_DEACTIVATED_KEY string vanished")
        val keyRegister = (insns[keyIndex] as OneRegisterInstruction).registerA
        val invoke = insns.getOrNull(keyIndex + 1)
        val call = (invoke as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            invoke is FiveRegisterInstruction && invoke.registerCount == 2 &&
                call?.returnType == "Ljava/lang/Boolean;" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                invoke.registerD == keyRegister,
            "the $ANALYTICS_DEACTIVATED_KEY string is not read through a Boolean get(String)",
        )
        val move = insns.getOrNull(keyIndex + 2) as? OneRegisterInstruction
        val forced = insns.getOrNull(keyIndex + 3) as? ReferenceInstruction
        val forcedField = forced?.reference as? FieldReference
        assertTrue(
            insns.getOrNull(keyIndex + 2)?.opcode == Opcode.MOVE_RESULT_OBJECT && move != null &&
                forced?.opcode == Opcode.SGET_OBJECT &&
                forcedField?.definingClass == "Ljava/lang/Boolean;" && forcedField.name == "TRUE" &&
                (forced as OneRegisterInstruction).registerA == move.registerA,
            "the $ANALYTICS_DEACTIVATED_KEY read is not overwritten with Boolean.TRUE",
        )

        // 2. The Firebase switches are set exactly once on <application>.
        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("firebase_crashlytics_collection_enabled") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml with the telemetry meta-data under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        fun Element.children(tag: String) =
            getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
        val application = manifest.children("application").single()
        val metaData = application.children("meta-data")
            .filter { it.parentNode == application }
            .groupBy({ it.getAttribute("android:name") }, { it.getAttribute("android:value") })
        for ((name, value) in TELEMETRY_META) {
            check(metaData[name] == listOf(value)) { "meta-data $name is ${metaData[name]}, expected [$value]" }
        }
    }
}
