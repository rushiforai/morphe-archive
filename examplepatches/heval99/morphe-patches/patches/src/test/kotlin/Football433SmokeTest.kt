import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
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
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "com.football433"
private const val STRING = "Ljava/lang/String;"
private const val METHOD_CALL = "Lio/flutter/plugin/common/MethodCall;"
private const val UXCAM = "Lcom/uxcam/UXCam;"
private const val AIRSHIP_CONFIG_BUILDER = "Lcom/urbanairship/AirshipConfigOptions\$Builder;"
private const val GMA = "Lcom/google/android/gms/ads/"
private const val LOAD_AD_ERROR = "${GMA}LoadAdError;"
private const val AD_LOAD_CALLBACK = "${GMA}AdLoadCallback;"
private const val AD_LISTENER = "${GMA}AdListener;"
private const val BASE_AD_VIEW = "${GMA}BaseAdView;"
private const val FAIL_LOAD_HELPER = "morpheFailLoad"
private val LOAD_AD_ERROR_INIT = listOf("I", STRING, STRING, "${GMA}AdError;", "${GMA}ResponseInfo;")

// Every hooked full-screen class with its number of static load overloads in 2.3.674.
private val FULL_SCREEN_LOADS = mapOf(
    "${GMA}interstitial/InterstitialAd;" to 1,
    "${GMA}admanager/AdManagerInterstitialAd;" to 1,
    "${GMA}rewarded/RewardedAd;" to 2,
    "${GMA}rewardedinterstitial/RewardedInterstitialAd;" to 2,
    "${GMA}appopen/AppOpenAd;" to 1,
)
private val BANNER_LOADS = mapOf(
    BASE_AD_VIEW to listOf("${GMA}AdRequest;"),
    "${GMA}admanager/AdManagerAdView;" to listOf("${GMA}admanager/AdManagerAdRequest;"),
)

class Football433SmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef(): MethodReference? =
        (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun Instruction.fieldRef(): FieldReference? =
        (this as? ReferenceInstruction)?.reference as? FieldReference

    private fun Instruction.typeRef(): String? =
        ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

    private fun Instruction.stringRef(): String? =
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Instruction.registers(): List<Int> = when (this) {
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> emptyList()
    }

    private fun Method.strings(): List<String> = instructions().mapNotNull { it.stringRef() }

    private fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)

    private fun MethodReference.params(): List<String> = parameterTypes.map(CharSequence::toString)

    private fun List<ClassDef>.methods(): List<Pair<ClassDef, Method>> =
        flatMap { classDef -> classDef.methods.map { classDef to it } }

    private fun List<Pair<ClassDef, Method>>.single(label: String, predicate: (Method) -> Boolean): Pair<ClassDef, Method> {
        val found = filter { (_, method) -> method.implementation != null && predicate(method) }
        return found.singleOrNull()
            ?: error("expected one $label, found ${found.map { "${it.first.type}->${it.second.name}" }}")
    }

    /** p-register [p] as a v-register index. */
    private fun Method.p(p: Int): Int {
        val ins = params().sumOf { if (it == "J" || it == "D") 2 else 1 } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        return implementation!!.registerCount - ins + p
    }

    /** Instruction indices to code-unit addresses, to resolve branch offsets. */
    private fun List<Instruction>.addresses(): List<Int> =
        runningFold(0) { address, insn -> address + insn.codeUnits }

    /** Opcode, registers and reference of one instruction (branch offsets left out: they shift with an insert). */
    private fun Instruction.shape(): String {
        val insn = this
        return buildString {
            append(insn.opcode)
            if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
            if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
            append(" ").append(insn.registers())
            if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
            if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
        }
    }

    /**
     * Stock-register check: [method] is its stock body with [inserted] instructions in front, the
     * register count unchanged and every stock instruction (registers included) intact after them.
     */
    private fun assertStockBodyAfter(method: Method, inserted: Int, label: String) {
        val stock = StockMethods.find(method) ?: error("$label has no stock counterpart")
        assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount, "$label register count")
        assertEquals(
            stock.instructions().map { it.shape() },
            method.instructions().drop(inserted).map { it.shape() },
            "$label: the stock body after the $inserted inserted instructions changed"
        )
    }

    /** Asserts the NO_FILL LoadAdError built from instruction [start] on; returns its register (range error .. error + 5). */
    private fun assertNoFillError(insns: List<Instruction>, start: Int, label: String): Int {
        val create = insns.getOrNull(start)
        assertTrue(
            create?.opcode == Opcode.NEW_INSTANCE && create.typeRef() == LOAD_AD_ERROR,
            "$label does not create a LoadAdError at $start; found ${create?.opcode} ${create?.typeRef()}"
        )
        val error = (create as OneRegisterInstruction).registerA
        val code = insns[start + 1]
        assertTrue(
            code.opcode == Opcode.CONST_4 && (code as NarrowLiteralInstruction).narrowLiteral == 3 &&
                (code as OneRegisterInstruction).registerA == error + 1,
            "$label: error code is not const/4 v${error + 1}, 3 (NO_FILL); found ${code.opcode}"
        )
        assertEquals("No fill", insns[start + 2].stringRef(), "$label error message")
        assertEquals(error + 2, (insns[start + 2] as OneRegisterInstruction).registerA, "$label message register")
        assertEquals("com.google.android.gms.ads", insns[start + 3].stringRef(), "$label error domain")
        assertEquals(error + 3, (insns[start + 3] as OneRegisterInstruction).registerA, "$label domain register")
        listOf(4, 5).forEach { k ->
            val nul = insns[start + k]
            assertTrue(
                nul.opcode == Opcode.CONST_4 && (nul as NarrowLiteralInstruction).narrowLiteral == 0 &&
                    (nul as OneRegisterInstruction).registerA == error + k,
                "$label: argument ${k + 1} is not a null in v${error + k}; found ${nul.opcode}"
            )
        }
        val init = insns[start + 6]
        assertTrue(
            init.opcode == Opcode.INVOKE_DIRECT_RANGE && init.methodRef()?.let {
                it.definingClass == LOAD_AD_ERROR && it.name == "<init>" && it.params() == LOAD_AD_ERROR_INIT
            } == true && init.registers() == (error..error + 5).toList(),
            "$label does not call LoadAdError(int, String, String, AdError, ResponseInfo) on v$error..v${error + 5}; " +
                "found ${init.opcode} ${init.methodRef()} ${init.registers()}"
        )
        return error
    }

    @Test
    fun `Disable ads fails every GMA SDK load and Disable telemetry switches off Sentry, UXCam, Airship analytics and Branch tracking`() {
        val root = repoRoot()
        val apk = File(root, "apks/football433/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "2.3.674",
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val allMethods = classes.methods()
        val byType = classes.associateBy { it.type }

        // Disable ads 1: the new public static AdLoadCallback.morpheFailLoad(callback):
        // if-eqz p0 -> return-void; LoadAdError(3, "No fill", GMA domain, null, null) in v0..v5;
        // callback.onAdFailedToLoad(error); return-void.
        val callbackHelper = byType.getValue(AD_LOAD_CALLBACK).methods.singleOrNull {
            it.name == FAIL_LOAD_HELPER && it.params() == listOf(AD_LOAD_CALLBACK) && it.returnType == "V" &&
                AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags)
        } ?: error("$AD_LOAD_CALLBACK has no public static $FAIL_LOAD_HELPER($AD_LOAD_CALLBACK)V")
        val cbLabel = "AdLoadCallback.$FAIL_LOAD_HELPER"
        val cb = callbackHelper.instructions()
        assertEquals(10, cb.size, "$cbLabel instruction count")
        val cbGuard = cb[0]
        assertTrue(
            cbGuard.opcode == Opcode.IF_EQZ && (cbGuard as OneRegisterInstruction).registerA == callbackHelper.p(0),
            "$cbLabel does not null-check the callback (p0) first; found ${cbGuard.opcode}"
        )
        val cbError = assertNoFillError(cb, 1, cbLabel)
        assertTrue(cbError + 5 < callbackHelper.p(0), "$cbLabel: the error range v$cbError..v${cbError + 5} overlaps the callback register")
        val cbReport = cb[8]
        assertTrue(
            cbReport.opcode == Opcode.INVOKE_VIRTUAL && cbReport.methodRef()?.let {
                it.definingClass == AD_LOAD_CALLBACK && it.name == "onAdFailedToLoad" && it.params() == listOf(LOAD_AD_ERROR) && it.returnType == "V"
            } == true && cbReport.registers() == listOf(callbackHelper.p(0), cbError),
            "$cbLabel does not call callback(p0).onAdFailedToLoad(error); found ${cbReport.opcode} ${cbReport.methodRef()} ${cbReport.registers()}"
        )
        assertTrue(cb[9].opcode == Opcode.RETURN_VOID, "$cbLabel does not end with return-void")
        val cbAddresses = cb.addresses()
        assertTrue(
            cbAddresses[0] + (cbGuard as OffsetInstruction).codeOffset == cbAddresses[9],
            "$cbLabel: the null-callback branch does not jump to the final return-void"
        )

        // Disable ads 2: every static load of the five full-screen formats starts with
        // invoke-static/range {callback}, AdLoadCallback.morpheFailLoad; return-void, the callback
        // being its last parameter, and keeps its stock body (registers included) after that.
        FULL_SCREEN_LOADS.forEach { (owner, count) ->
            val loads = byType.getValue(owner).methods.filter {
                it.name == "load" && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
            }
            assertEquals(count, loads.size, "$owner static load overloads: ${loads.map { it.params() }}")
            loads.forEach { load ->
                val label = "$owner->load(${load.params().joinToString("")})"
                val insns = load.instructions()
                val call = insns.getOrNull(0)
                assertTrue(
                    call?.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.let {
                        it.definingClass == AD_LOAD_CALLBACK && it.name == FAIL_LOAD_HELPER && it.params() == listOf(AD_LOAD_CALLBACK)
                    } == true && call.registers() == listOf(load.p(load.params().size - 1)),
                    "$label does not pass its callback (last parameter) to $FAIL_LOAD_HELPER first; " +
                        "found ${call?.opcode} ${call?.methodRef()} ${call?.registers()}"
                )
                assertTrue(insns.getOrNull(1)?.opcode == Opcode.RETURN_VOID, "$label does not return after failing the load")
                assertStockBodyAfter(load, 2, label)
            }
        }

        // Disable ads 3: the new public static BaseAdView.morpheFailLoad(view): listener =
        // view.getAdListener(); if-eqz -> return-void; the NO_FILL error in v1..v6;
        // listener.onAdFailedToLoad(error); return-void.
        val viewHelper = byType.getValue(BASE_AD_VIEW).methods.singleOrNull {
            it.name == FAIL_LOAD_HELPER && it.params() == listOf(BASE_AD_VIEW) && it.returnType == "V" &&
                AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags)
        } ?: error("$BASE_AD_VIEW has no public static $FAIL_LOAD_HELPER($BASE_AD_VIEW)V")
        val vhLabel = "BaseAdView.$FAIL_LOAD_HELPER"
        val vh = viewHelper.instructions()
        assertEquals(12, vh.size, "$vhLabel instruction count")
        assertTrue(
            vh[0].opcode == Opcode.INVOKE_VIRTUAL && vh[0].methodRef()?.let {
                it.definingClass == BASE_AD_VIEW && it.name == "getAdListener" && it.params().isEmpty() && it.returnType == AD_LISTENER
            } == true && vh[0].registers() == listOf(viewHelper.p(0)),
            "$vhLabel does not call view(p0).getAdListener() first; found ${vh[0].opcode} ${vh[0].methodRef()}"
        )
        assertTrue(vh[1].opcode == Opcode.MOVE_RESULT_OBJECT, "$vhLabel does not keep the listener; found ${vh[1].opcode}")
        val listener = (vh[1] as OneRegisterInstruction).registerA
        val vhGuard = vh[2]
        assertTrue(
            vhGuard.opcode == Opcode.IF_EQZ && (vhGuard as OneRegisterInstruction).registerA == listener,
            "$vhLabel does not null-check the listener; found ${vhGuard.opcode}"
        )
        val vhError = assertNoFillError(vh, 3, vhLabel)
        assertTrue(
            listener !in vhError..vhError + 5 && vhError + 5 < viewHelper.p(0) && listener < viewHelper.p(0),
            "$vhLabel: listener v$listener, error range v$vhError..v${vhError + 5} and view p0 overlap"
        )
        val vhReport = vh[10]
        assertTrue(
            vhReport.opcode == Opcode.INVOKE_VIRTUAL && vhReport.methodRef()?.let {
                it.definingClass == AD_LISTENER && it.name == "onAdFailedToLoad" && it.params() == listOf(LOAD_AD_ERROR) && it.returnType == "V"
            } == true && vhReport.registers() == listOf(listener, vhError),
            "$vhLabel does not call listener.onAdFailedToLoad(error); found ${vhReport.opcode} ${vhReport.methodRef()} ${vhReport.registers()}"
        )
        assertTrue(vh[11].opcode == Opcode.RETURN_VOID, "$vhLabel does not end with return-void")
        val vhAddresses = vh.addresses()
        assertTrue(
            vhAddresses[2] + (vhGuard as OffsetInstruction).codeOffset == vhAddresses[11],
            "$vhLabel: the no-listener branch does not jump to the final return-void"
        )

        // Disable ads 4: BaseAdView.loadAd(AdRequest) and AdManagerAdView.loadAd(AdManagerAdRequest)
        // start with invoke-static/range {p0}, BaseAdView.morpheFailLoad; return-void and keep their
        // stock body after that.
        BANNER_LOADS.forEach { (owner, parameters) ->
            val loads = byType.getValue(owner).methods.filter { it.name == "loadAd" && it.implementation != null }
            assertEquals(listOf(parameters), loads.map { it.params() }, "$owner concrete loadAd overloads")
            val load = loads.single()
            val label = "$owner->loadAd"
            val insns = load.instructions()
            val call = insns.getOrNull(0)
            assertTrue(
                call?.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.let {
                    it.definingClass == BASE_AD_VIEW && it.name == FAIL_LOAD_HELPER && it.params() == listOf(BASE_AD_VIEW)
                } == true && call.registers() == listOf(load.p(0)),
                "$label does not pass the view (p0) to $FAIL_LOAD_HELPER first; found ${call?.opcode} ${call?.methodRef()} ${call?.registers()}"
            )
            assertTrue(insns.getOrNull(1)?.opcode == Opcode.RETURN_VOID, "$label does not return after failing the load")
            assertStockBodyAfter(load, 2, label)
        }

        // Disable ads 5: AdLoader's loadAd overloads and loadAds return at once (no stable listener;
        // 433's Dart never loads a native ad).
        val adLoaderLoads = byType.getValue("${GMA}AdLoader;").methods.filter {
            (it.name == "loadAd" || it.name == "loadAds") && it.returnType == "V" && it.implementation != null
        }
        assertEquals(3, adLoaderLoads.size, "AdLoader load methods: ${adLoaderLoads.map { it.name + it.params() }}")
        adLoaderLoads.forEach { assertReturnsEarlyVoid(it, "AdLoader.${it.name}(${it.params().joinToString()})") }

        // MobileAds.initialize stays stock (rule 9: nothing here no-ops it).
        byType.getValue("${GMA}MobileAds;").methods.filter { it.name == "initialize" && it.implementation != null }
            .also { assertTrue(it.isNotEmpty(), "MobileAds.initialize not found") }
            .forEach { assertStockBodyAfter(it, 0, "MobileAds.initialize(${it.params().joinToString()})") }

        // Disable telemetry 1: the manifest disables Sentry.
        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("io.sentry.enabled") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml with io.sentry.enabled under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        val application = manifest.getElementsByTagName("application").item(0) as Element
        val metas = application.getElementsByTagName("meta-data")
        val sentryEnabled = (0 until metas.length).map { metas.item(it) as Element }
            .filter { it.parentNode == application && it.getAttribute("android:name") == "io.sentry.enabled" }
            .map { it.getAttribute("android:value") }
        assertEquals(listOf("false"), sentryEnabled, "meta-data io.sentry.enabled")

        // Disable telemetry 2: UXCam.addVerificationListener answers the listener's failure the way
        // the SDK's verification-failed dispatch does and returns without registering it.
        val addListener = byType.getValue(UXCAM).methods.singleOrNull {
            it.name == "addVerificationListener" && it.params().size == 1 && it.returnType == "V" &&
                AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        } ?: error("no static void UXCam.addVerificationListener(listener)")
        val listenerInterface = addListener.params().single()
        // The list the stock method adds to: the iget-object before CopyOnWriteArrayList.add.
        val stockAdd = StockMethods.find(addListener)?.instructions() ?: error("UXCam.addVerificationListener has no stock counterpart")
        val addIndex = stockAdd.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "Ljava/util/concurrent/CopyOnWriteArrayList;" && r.name == "add" } == true }
        val listField = stockAdd.take(addIndex.coerceAtLeast(0)).lastOrNull { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()
            ?: error("UXCam.addVerificationListener adds to no CopyOnWriteArrayList field")
        // The SDK's failure dispatch, found as the patch does: check-cast interface; check-cast impl;
        // iget-object impl->result; sget-object Boolean.FALSE; invoke result.success(Object).
        data class Dispatch(val impl: String, val field: FieldReference, val answer: MethodReference, val opcode: Opcode)
        val dispatches = allMethods.flatMap { (_, method) ->
            val insns = method.instructions()
            if (insns.none { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() == listField }) return@flatMap emptyList<Dispatch>()
            (0 until insns.size - 4).mapNotNull { i ->
                val impl = insns[i + 1].typeRef()
                val field = insns[i + 2].fieldRef()
                val answer = insns[i + 4].methodRef()
                if (insns[i].opcode == Opcode.CHECK_CAST && insns[i].typeRef() == listenerInterface &&
                    insns[i + 1].opcode == Opcode.CHECK_CAST && impl != null &&
                    insns[i + 2].opcode == Opcode.IGET_OBJECT && field?.definingClass == impl &&
                    insns[i + 3].fieldRef()?.let { it.definingClass == "Ljava/lang/Boolean;" && it.name == "FALSE" } == true &&
                    answer != null && answer.definingClass == field.type && answer.params() == listOf("Ljava/lang/Object;")
                ) Dispatch(impl, field, answer, insns[i + 4].opcode) else null
            }
        }
        val dispatch = dispatches.singleOrNull() ?: error("expected one UXCam verification-failed dispatch, found $dispatches")
        val uxLabel = "UXCam.addVerificationListener"
        val ux = addListener.instructions()
        val listenerP = addListener.p(0)
        val isImpl = ux[0]
        assertTrue(
            isImpl.opcode == Opcode.INSTANCE_OF && isImpl.typeRef() == dispatch.impl && (isImpl as TwoRegisterInstruction).registerB == listenerP,
            "$uxLabel does not test the listener (p0) for ${dispatch.impl} first; found ${isImpl.opcode} ${isImpl.typeRef()}"
        )
        val flag = (isImpl as OneRegisterInstruction).registerA
        val uxGuard = ux[1]
        assertTrue(uxGuard.opcode == Opcode.IF_EQZ && (uxGuard as OneRegisterInstruction).registerA == flag, "$uxLabel does not branch on the instance-of; found ${uxGuard.opcode}")
        val copy = ux[2]
        assertTrue(
            copy.opcode == Opcode.MOVE_OBJECT && (copy as TwoRegisterInstruction).registerB == listenerP,
            "$uxLabel does not copy the listener out of p0; found ${copy.opcode}"
        )
        val cast = (copy as OneRegisterInstruction).registerA
        assertTrue(
            ux[3].opcode == Opcode.CHECK_CAST && ux[3].typeRef() == dispatch.impl && (ux[3] as OneRegisterInstruction).registerA == cast,
            "$uxLabel does not cast the copy to ${dispatch.impl}; found ${ux[3].opcode} ${ux[3].typeRef()}"
        )
        val readResult = ux[4]
        assertTrue(
            readResult.opcode == Opcode.IGET_OBJECT && readResult.fieldRef() == dispatch.field && (readResult as TwoRegisterInstruction).registerB == cast,
            "$uxLabel does not read the listener's ${dispatch.field}; found ${readResult.opcode} ${readResult.fieldRef()}"
        )
        val result = (readResult as OneRegisterInstruction).registerA
        val no = ux[5]
        assertTrue(
            no.opcode == Opcode.SGET_OBJECT && no.fieldRef()?.let { it.definingClass == "Ljava/lang/Boolean;" && it.name == "FALSE" } == true,
            "$uxLabel does not load Boolean.FALSE; found ${no.opcode} ${no.fieldRef()}"
        )
        val answer = ux[6]
        assertTrue(
            answer.opcode == dispatch.opcode && answer.methodRef() == dispatch.answer &&
                answer.registers() == listOf(result, (no as OneRegisterInstruction).registerA),
            "$uxLabel does not answer result.${dispatch.answer.name}(FALSE) like the SDK dispatch; found ${answer.opcode} ${answer.methodRef()} ${answer.registers()}"
        )
        assertTrue(ux[7].opcode == Opcode.RETURN_VOID, "$uxLabel does not return without registering the listener")
        val uxAddresses = ux.addresses()
        assertTrue(uxAddresses[1] + (uxGuard as OffsetInstruction).codeOffset == uxAddresses[7], "$uxLabel: a foreign listener does not jump to the return-void")
        // Stock-register check: the hook writes only locals, never the listener's p0.
        listOf(flag, cast, result, (no as OneRegisterInstruction).registerA).forEach {
            assertTrue(it < listenerP, "$uxLabel writes v$it, which is not a local (p0 = v$listenerP)")
        }
        assertStockBodyAfter(addListener, 8, uxLabel)

        // Disable telemetry 3: every concrete static void UXCam.start* returns at once.
        val uxcamStatics = byType.getValue(UXCAM).methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.name.startsWith("start") && it.implementation != null
        }
        assertTrue(
            uxcamStatics.map { it.name }.containsAll(listOf("startWithConfigurationCrossPlatform", "startApplicationWithKeyForCordova", "startWithKey")),
            "UXCam lacks a start method the plugin calls: ${uxcamStatics.map { it.name }}"
        )
        uxcamStatics.forEach { assertReturnsEarlyVoid(it, "UXCam.${it.name}(${it.params().joinToString()})") }

        // Disable telemetry 4: Airship's config builder reports analytics disabled.
        assertForcedBoolean(
            byType.getValue(AIRSHIP_CONFIG_BUILDER).method("getAnalyticsEnabled", emptyList()),
            expected = false,
            label = "AirshipConfigOptions.Builder.getAnalyticsEnabled",
        )

        // Disable telemetry 5: both reads of the Dart "branchAttributionLevel" argument (init and
        // setConsumerProtectionAttributionLevel, inlined into the plugin's onMethodCall) are
        // MethodCall.argument(String) -> move-result-object vR followed at once by
        // const-string vR, "NONE"; vR then reaches the unboxed BranchAttributionLevel.valueOf.
        val (valueOfClass, valueOf) = allMethods.single("unboxed BranchAttributionLevel.valueOf") {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "I" && it.params() == listOf(STRING) &&
                it.strings().any { s -> s.startsWith("No enum constant io.branch.referral.Defines.BranchAttributionLevel.") }
        }
        val branchHandlers = allMethods.filter { (_, method) ->
            method.implementation != null && method.returnType == "V" && method.params().firstOrNull() == METHOD_CALL &&
                method.strings().containsAll(listOf("FlutterBranchSDK", "branchAttributionLevel"))
        }
        assertTrue(branchHandlers.isNotEmpty(), "no Branch plugin handler reads \"branchAttributionLevel\"")
        var forcedReads = 0
        branchHandlers.forEach { (branchClass, handler) ->
            val insns = handler.instructions()
            val stockInsns = StockMethods.find(handler)?.instructions() ?: error("${branchClass.type}->${handler.name} has no stock counterpart")
            val calls = insns.indices.filter {
                insns[it].opcode == Opcode.INVOKE_STATIC &&
                    insns[it].methodRef()?.let { r -> r.definingClass == valueOfClass.type && r.name == valueOf.name && r.params() == listOf(STRING) } == true
            }
            val forced = insns.indices.filter { insns[it].opcode == Opcode.CONST_STRING && insns[it].stringRef() == "NONE" }
            val stockForced = stockInsns.count { it.opcode == Opcode.CONST_STRING && it.stringRef() == "NONE" }
            calls.forEach { call ->
                val argument = (insns[call] as FiveRegisterInstruction).registerC
                val label = "${branchClass.type}->${handler.name} valueOf at $call"
                val site = forced.lastOrNull { it < call && (insns[it] as OneRegisterInstruction).registerA == argument }
                    ?: error("$label: no const-string v$argument, \"NONE\" before it")
                val result = insns[site - 1]
                val read = insns[site - 2]
                assertTrue(
                    result.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == argument &&
                        read.opcode == Opcode.INVOKE_VIRTUAL && read.methodRef()?.let {
                            it.definingClass == METHOD_CALL && it.params() == listOf(STRING) && it.returnType == "Ljava/lang/Object;"
                        } == true,
                    "$label: \"NONE\" does not follow MethodCall.argument(String) -> move-result-object v$argument; found ${read.opcode} ${read.methodRef()}, ${result.opcode}"
                )
                // Nothing between the forced value and valueOf writes v$argument except a check-cast.
                (site + 1 until call).forEach { k ->
                    val insn = insns[k]
                    assertTrue(
                        !(insn is OneRegisterInstruction && insn.opcode.setsRegister() && insn.registerA == argument) ||
                            (insn.opcode == Opcode.CHECK_CAST && insn.typeRef() == STRING),
                        "$label: ${insn.opcode} at $k overwrites the forced v$argument"
                    )
                }
                forcedReads++
            }
            assertEquals(stockForced + calls.size, forced.size, "${branchClass.type}->${handler.name}: one const-string \"NONE\" added per valueOf read")
        }
        assertEquals(2, forcedReads, "Branch attribution level reads forced to NONE")
    }
}
