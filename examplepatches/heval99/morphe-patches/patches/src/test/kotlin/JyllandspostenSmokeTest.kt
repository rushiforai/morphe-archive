import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "dk.jyllandsposten.jp"
private const val VERSION = "2026.11.20"
private const val SNOWPLOW_ENDPOINT = "https://c.jyllands-posten.dk"
private const val WEBVIEW = "Landroid/webkit/WebView;"
private const val AD_BLOCK = "Lapp/template/extension/webviewads/AdBlock;"
private const val BLOCKING_CLIENT = "Lapp/template/extension/webviewads/AdBlock\$BlockingClient;"

private val GEMIUS_EVENTS = listOf(
    "Lcom/gemius/sdk/audience/BaseEvent;",
    "Lcom/gemius/sdk/audience/NetpanelEvent;",
    "Lcom/gemius/sdk/audience/AudienceEvent;",
)

class JyllandspostenSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.type(type: String): ClassDef =
        firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

    private fun List<ClassDef>.appWebViewWrapper(): ClassDef {
        // The WebView is the framework class or an app subclass of it (a subclass since 2026.10.15).
        val webViewTypes = mutableSetOf(WEBVIEW)
        forEach { if (it.superclass == WEBVIEW) webViewTypes += it.type }
        return singleOrNull { cls ->
            cls.type.startsWith("L") && !cls.type.startsWith("Lcom/") &&
                !cls.type.startsWith("Landroid") && !cls.type.startsWith("Lkotlin") &&
                !cls.type.startsWith("Lads_mobile_sdk/") &&
                cls.methods.any { method ->
                    val insns = method.implementation?.instructions?.toList().orEmpty()
                    insns.any { it.opcode == Opcode.NEW_INSTANCE && (it as? ReferenceInstruction)?.reference.let { ref -> (ref as? TypeReference)?.type in webViewTypes } } &&
                        insns.any { insn ->
                            val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                            call?.definingClass == WEBVIEW && call.name == "addJavascriptInterface"
                        }
                }
        } ?: error("expected one app WebView wrapper")
    }

    @Test
    fun `all patches of the app work together`() {
        val root = repoRoot()
        val apk = File(root, "apks/jyllandsposten/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf(
                "Disable telemetry",
                "Disable ads",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // One patch run for all of them; every failing check is reported.
        assertAll(
            { checkTelemetry(classes) },
            { checkAds(classes) },
        )
    }

    /** Disable telemetry stops Gemius, Snowplow and the Firebase switches. */
    private fun checkTelemetry(classes: List<ClassDef>) {
        // 1. Gemius audience: all three sendEvent overrides return at once.
        for (type in GEMIUS_EVENTS) {
            val send = classes.type(type).methods.single {
                it.name == "sendEvent" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            assertReturnsEarlyVoid(send, "$type.sendEvent")
        }

        // 2. Snowplow: the controller's track(event) is stock again, and the tracker's track(Event): UUID
        //    it forwards to (also called directly by the SDK's automatic-event observers) returns null at
        //    once, followed by the unchanged stock body in the stock frame.
        val wrapper = classes.singleOrNull { cls ->
            cls.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == SNOWPLOW_ENDPOINT
                } == true
            }
        } ?: error("Snowplow wrapper ($SNOWPLOW_ENDPOINT) not found")
        val instantiated = wrapper.methods.asSequence()
            .flatMap { method -> method.implementation?.instructions?.asSequence() ?: emptySequence() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
            .toSet()
        val trackerType = wrapper.fields.single { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && classes.any { it.type == field.type } &&
                field.type in instantiated
        }.type
        val trackCall = wrapper.methods.asSequence()
            .flatMap { method -> method.implementation?.instructions?.asSequence() ?: emptySequence() }
            .mapNotNull { insn -> (insn as? ReferenceInstruction)?.reference as? MethodReference }
            .first { call ->
                call.definingClass == trackerType && call.returnType == "V" && call.parameterTypes.size == 1
            }
        val controllerTrack = classes.type(trackerType).methods.single {
            it.name == trackCall.name && it.returnType == "V" && it.parameterTypes.size == 1
        }
        val stockController = StockMethods.find(controllerTrack) ?: error("stock controller track not found")
        check(controllerTrack.instructions().map { it.opcode } == stockController.instructions().map { it.opcode }) {
            "the controller's track method is no longer stock"
        }
        val trackerCalls = controllerTrack.instructions()
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter {
                it.returnType == "Ljava/util/UUID;" &&
                    it.parameterTypes.map(CharSequence::toString) == controllerTrack.parameterTypes.map(CharSequence::toString)
            }
        check(trackerCalls.size == 1) { "controller track calls ${trackerCalls.size} track(Event): UUID methods" }
        val trackerCall = trackerCalls.single()
        val track = classes.type(trackerCall.definingClass).methods.single {
            it.name == trackerCall.name && it.returnType == "Ljava/util/UUID;" &&
                it.parameterTypes.map(CharSequence::toString) == trackerCall.parameterTypes.map(CharSequence::toString)
        }
        val trackInsns = track.instructions()
        check(trackInsns[0].opcode == Opcode.CONST_4 && (trackInsns[0] as NarrowLiteralInstruction).narrowLiteral == 0) {
            "${track.definingClass}.${track.name} does not start with const/4 0"
        }
        check(trackInsns[1].opcode == Opcode.RETURN_OBJECT &&
            (trackInsns[1] as OneRegisterInstruction).registerA == (trackInsns[0] as OneRegisterInstruction).registerA) {
            "${track.definingClass}.${track.name} does not return null at once"
        }
        val stockTrack = StockMethods.find(track) ?: error("stock tracker track not found")
        check(track.implementation!!.registerCount == stockTrack.implementation!!.registerCount) { "tracker frame changed" }
        check(trackInsns.drop(2).map { it.opcode } == stockTrack.instructions().map { it.opcode }) {
            "the stock tracker body changed behind the early return"
        }
        // Stock: the tracker already answers null while paused, and every caller discards the result.
        check(stockTrack.instructions().take(6).map { it.opcode } == listOf(
            Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.RETURN_OBJECT,
        )) { "stock tracker no longer starts with the paused-returns-null branch" }
        val callers = classes.flatMap { c -> c.methods.toList() }.filter { m ->
            m.instructions().any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == track.definingClass && ref.name == track.name && ref.returnType == track.returnType
            }
        }
        check(callers.isNotEmpty()) { "no callers of the tracker track method" }
        callers.forEach { m ->
            val insns = m.instructions()
            insns.forEachIndexed { i, insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.definingClass == track.definingClass && ref.name == track.name && ref.returnType == track.returnType) {
                    check(insns.getOrNull(i + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                        "${m.definingClass}->${m.name} uses the tracker's event ID"
                    }
                }
            }
        }

        // 3. The Crashlytics and Sessions switches are forced in the bytecode (no Firebase
        // Analytics or Performance in this app).
        assertFirebaseSwitchesForced(classes, analytics = false, crashlytics = true, sessions = true, performance = false)
    }

    /** Disable ads installs the blocking client on the article WebView. */
    private fun checkAds(classes: List<ClassDef>) {
        // The extension is merged into the emitted dex, and install() keeps the app's own client: it
        // reads it back and wraps it in the delegating blocking client instead of replacing it.
        // D8 outlines the API 26 getWebViewClient call into a synthetic AdBlock$$ExternalSynthetic...
        // helper (minSdk 23), so follow one level of calls into the extension's own classes.
        fun MethodReference.callsIn(): List<MethodReference> =
            classes.firstOrNull { it.type == definingClass }?.methods
                ?.firstOrNull { m -> m.name == name && m.parameterTypes.map(CharSequence::toString) == parameterTypes.map(CharSequence::toString) }
                ?.implementation?.instructions
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                ?.toList().orEmpty()
        val installMethod = classes.type(AD_BLOCK).methods.single { it.name == "install" }
        val direct = installMethod.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .toList()
        val installCalls = (direct + direct.filter { it.definingClass.startsWith(AD_BLOCK.removeSuffix(";")) }.flatMap { it.callsIn() })
            .map { "${it.definingClass}->${it.name}" }
        check("$WEBVIEW->getWebViewClient" in installCalls) { "AdBlock.install does not read the existing client" }
        check("$BLOCKING_CLIENT-><init>" in installCalls) { "AdBlock.install does not build the blocking client" }
        val blockingClient = classes.type(BLOCKING_CLIENT)
        check(blockingClient.fields.any { it.type == "Landroid/webkit/WebViewClient;" }) {
            "$BLOCKING_CLIENT has no delegate field"
        }
        for (callback in listOf("shouldOverrideUrlLoading", "onPageStarted", "onPageFinished", "onRenderProcessGone", "onReceivedHttpError")) {
            check(blockingClient.methods.any { it.name == callback }) { "$BLOCKING_CLIENT does not forward $callback" }
        }

        // The app's WebView wrapper still creates the WebView and now installs the blocking client.
        val wrapper = classes.appWebViewWrapper()
        val install = wrapper.methods.asSequence()
            .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
            .mapNotNull { insn -> (insn as? ReferenceInstruction)?.reference as? MethodReference }
            .any { it.definingClass == AD_BLOCK && it.name == "install" }
        check(install) { "${wrapper.type} does not call ${AD_BLOCK}.install" }
    }
}
