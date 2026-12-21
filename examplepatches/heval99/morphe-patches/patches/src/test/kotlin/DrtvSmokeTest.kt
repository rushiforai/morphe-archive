import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "dk.dr.webplayer"
private const val DRX11_VIEW_HOLDER = "Laxis/android/sdk/app/templates/pageentry/webview/viewholder/DRX11ViewHolder;"
private const val NPAW_OPTIONS = "Lcom/npaw/core/options/AnalyticsOptions;"
private const val BINGE_MARKER_UTILITY = "Laxis/android/sdk/common/bingemarkers/BingeMarkerUtility;"

class DrtvSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    private fun Method.params() = parameterTypes.map(CharSequence::toString)
    private fun Method.strings() = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }
    private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun List<ClassDef>.classDef(type: String) =
        singleOrNull { it.type == type } ?: error("$type not emitted")

    private fun List<Method>.single(what: String, predicate: (Method) -> Boolean): Method {
        val found = filter(predicate)
        assertEquals(1, found.size, "$what: ${found.map { it.label() }}")
        return found.single()
    }

    /** Index of the single `invoke` of [name] (with [params]) in [insns]. */
    private fun indexOfCall(insns: List<Instruction>, name: String, params: List<String>, label: String): Int {
        val calls = insns.indices.filter { index ->
            insns[index].methodRef()?.let { it.name == name && it.parameterTypes.map(CharSequence::toString) == params } == true
        }
        assertEquals(1, calls.size, "$label: calls to $name$params at $calls")
        return calls.single()
    }

    private fun Instruction.isConst(register: Int, literal: Int, vararg opcodes: Opcode) =
        opcode in opcodes && (this as OneRegisterInstruction).registerA == register &&
            (this as NarrowLiteralInstruction).narrowLiteral == literal

    @Test
    fun `DRTV patches disable ads and telemetry, skip intros, free the player rotation and keep chainplay going`() {
        val root = repoRoot()
        val apk = File(root, "apks/drtv/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "4.40.6",
            patchNames = setOf(
                "Disable ads", "Disable telemetry", "Auto skip intro", "Allow free rotation",
                "Keep autoplaying episodes", "Next episode countdown",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"
        val methods = classes.flatMap { it.methods }
        val stockMethods = patchedApkClasses(apk).flatMap { it.methods }

        // --- Disable ads ---

        // 1. The banner row's registerViewItems() starts with the app's own "no banner" path
        // (binding = null, itemView GONE, return) and the stock body stays behind it unchanged.
        val isRegisterViewItems: (Method) -> Boolean = { it.name == "registerViewItems" && it.params().isEmpty() }
        val registerViewItems = classes.classDef(DRX11_VIEW_HOLDER).methods.toList().single("registerViewItems", isRegisterViewItems)
        val stockRegisterViewItems = patchedApkClasses(apk).classDef(DRX11_VIEW_HOLDER).methods.toList().single("stock registerViewItems", isRegisterViewItems)
        val bannerInsns = registerViewItems.instructions()
        assertEquals(
            listOf(
                Opcode.CONST_4, Opcode.IPUT_OBJECT, Opcode.IGET_OBJECT, Opcode.CONST_16,
                Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID,
            ),
            bannerInsns.take(6).map { it.opcode },
            "registerViewItems prefix\n$diagnostics",
        )
        assertTrue(bannerInsns[0].isConst(0, 0, Opcode.CONST_4), "registerViewItems does not null the binding")
        val bindingField = (bannerInsns[1] as ReferenceInstruction).reference as FieldReference
        assertEquals(DRX11_VIEW_HOLDER, bindingField.definingClass)
        assertEquals("binding", bindingField.name)
        assertEquals((bannerInsns[1] as OneRegisterInstruction).registerA, 0, "binding is not set from the null register")
        val itemViewField = (bannerInsns[2] as ReferenceInstruction).reference as FieldReference
        assertEquals("itemView", itemViewField.name)
        assertTrue(bannerInsns[3].isConst(1, 8, Opcode.CONST_16), "registerViewItems does not pass GONE (8)")
        val hide = bannerInsns[4]
        assertTrue(
            hide.methodRef()?.let { it.definingClass == "Landroid/view/View;" && it.name == "setVisibility" } == true &&
                (hide as FiveRegisterInstruction).registerC == 0 && hide.registerD == 1,
            "registerViewItems does not call itemView.setVisibility(8)",
        )
        // The layout inflation is only reachable behind that return, and the stock body is intact.
        val inflate = bannerInsns.indexOfFirst { it.methodRef()?.name == "inflate" }
        assertTrue(inflate > 5, "binding inflation is not behind the early return (index $inflate)")
        assertEquals(
            stockRegisterViewItems.instructions().map { it.opcode },
            bannerInsns.drop(6).map { it.opcode },
            "registerViewItems body changed beyond the inserted prefix",
        )

        // populate() stays the only code that asks the Smart AdServer banner to load an ad.
        val loadCallers = methods.filter { method ->
            method.instructions().any { it.methodRef()?.let { r -> r.name == "loadAd" && r.definingClass.contains("SASBannerView") } == true }
        }.map { it.label() }
        assertEquals(1, loadCallers.size, "banner loadAd callers: $loadCallers")
        assertTrue(loadCallers.single().contains("DRX11ViewHolder;->populate"), "unexpected loadAd caller $loadCallers")

        // 2. SASConfiguration.configure(Context, int) returns at entry; the 3-argument overload
        // still delegates to it.
        val sasConfiguration = classes.classDef("Lcom/smartadserver/android/library/util/SASConfiguration;")
        assertReturnsEarlyVoid(
            sasConfiguration.method("configure", listOf("Landroid/content/Context;", "I")),
            "SASConfiguration.configure(Context, int)", diagnostics,
        )
        val configure3 = sasConfiguration.method("configure", listOf("Landroid/content/Context;", "I", "Ljava/lang/String;"))
        val stockConfigure3 = patchedApkClasses(apk).classDef("Lcom/smartadserver/android/library/util/SASConfiguration;")
            .method("configure", listOf("Landroid/content/Context;", "I", "Ljava/lang/String;"))
        assertEquals(
            stockConfigure3.instructions().map { it.opcode }, configure3.instructions().map { it.opcode },
            "SASConfiguration.configure(Context, int, String) changed",
        )

        // --- Disable telemetry ---

        // 1-2. Crashlytics automatic collection and Firebase Performance monitoring read as off.
        assertForcedBoolean(
            classes.classDef("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;")
                .method("isAutomaticDataCollectionEnabled", emptyList()),
            false, "Crashlytics isAutomaticDataCollectionEnabled", diagnostics,
        )
        assertForcedBoolean(
            classes.classDef("Lcom/google/firebase/perf/config/ConfigResolver;")
                .method("isPerformanceMonitoringEnabled", emptyList()),
            false, "Firebase Performance isPerformanceMonitoringEnabled", diagnostics,
        )

        // 3. Segment is never initialised.
        val segmentInit = classes.classDef("Laxis/android/sdk/client/analytics/SegmentAnalyticsProvider;")
            .method("initializeSegmentSDK", listOf("Laxis/android/sdk/client/config/ConfigModel;"))
        assertReturnsEarlyVoid(segmentInit, "Segment initializeSegmentSDK", diagnostics)

        // 4. Nielsen: the "Nielsen_AppSDK" initialiser returns at entry.
        val nielsenInit = methods.single("Nielsen initialisers") {
            it.returnType == "V" && "Nielsen_AppSDK" in it.strings() &&
                it.params() == listOf(
                    "Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;",
                    "Ljava/lang/String;", "Z", "Z",
                )
        }
        assertReturnsEarlyVoid(nielsenInit, "Nielsen initNielsen ${nielsenInit.label()}", diagnostics)

        // 5. NPAW: the "npawEnabled" flag reads false ...
        val npawFlag = methods.single("npawEnabled readers") {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && "npawEnabled" in it.strings()
        }
        assertForcedBoolean(npawFlag, false, "NPAW feature flag ${npawFlag.label()}", diagnostics)

        // ... and initializeNpaw passes false to AnalyticsOptions.setEnabled, with nothing else changed.
        val isNpawInit: (Method) -> Boolean = { method ->
            method.returnType == "Lcom/npaw/NpawPlugin;" && "accountCode" in method.strings() &&
                method.instructions().any { it.methodRef()?.let { r -> r.definingClass == NPAW_OPTIONS && r.name == "setEnabled" } == true }
        }
        val npawInit = methods.single("NPAW initialisers", isNpawInit)
        val stockNpawInit = stockMethods.single("stock NPAW initialisers", isNpawInit)
        val npawInsns = npawInit.instructions()
        val setEnabled = indexOfCall(npawInsns, "setEnabled", listOf("Z"), "initializeNpaw")
        val enabledArg = (npawInsns[setEnabled] as FiveRegisterInstruction).registerD
        assertTrue(
            npawInsns[setEnabled - 1].isConst(enabledArg, 0, Opcode.CONST_4),
            "initializeNpaw does not pass false to setEnabled: ${npawInsns[setEnabled - 1].opcode}\n$diagnostics",
        )
        val stockNpawInsns = stockNpawInit.instructions()
        assertTrue(
            stockNpawInsns[setEnabled - 1].isConst(enabledArg, 1, Opcode.CONST_4),
            "stock initializeNpaw did not pass true to setEnabled",
        )
        assertEquals(stockNpawInsns.map { it.opcode }, npawInsns.map { it.opcode }, "initializeNpaw changed beyond the flag")
        assertEquals(Opcode.RETURN_OBJECT, npawInsns.last().opcode, "initializeNpaw no longer returns the plugin")

        // --- Auto skip intro ---

        // The progress-tick check calls skipButton.callOnClick() right after making it visible.
        val isSkipCheck: (Method) -> Boolean = { method ->
            method.definingClass == "Laxis/android/sdk/app/player/PlayerFragment;" &&
                method.returnType == "V" && method.params() == listOf("J") &&
                method.instructions().any { it.methodRef()?.let { r -> r.definingClass == BINGE_MARKER_UTILITY && r.name == "checkSkipThresholdInRange" } == true }
        }
        val skipCheck = methods.single("skip button checks", isSkipCheck)
        val stockSkipCheck = stockMethods.single("stock skip button checks", isSkipCheck)
        val skipInsns = skipCheck.instructions()
        val click = indexOfCall(skipInsns, "callOnClick", emptyList(), "checkForBingMarkerButton")
        val show = skipInsns[click - 1]
        val showRef = show.methodRef()
        assertTrue(
            show.opcode == Opcode.INVOKE_STATIC && showRef?.name == "setViewVisibility" &&
                skipInsns[click - 2].isConst((show as FiveRegisterInstruction).registerD, 0, Opcode.CONST_4),
            "callOnClick does not follow setViewVisibility(skipButton, 0): ${show.opcode} $showRef\n$diagnostics",
        )
        assertEquals(
            (show as FiveRegisterInstruction).registerC, (skipInsns[click] as FiveRegisterInstruction).registerC,
            "callOnClick is not called on the button that was just shown",
        )
        assertEquals("Landroid/view/View;", skipInsns[click].methodRef()!!.definingClass, "callOnClick owner")
        assertEquals(
            stockSkipCheck.instructions().map { it.opcode },
            skipInsns.map { it.opcode }.filterIndexed { index, _ -> index != click },
            "checkForBingMarkerButton changed beyond the inserted callOnClick",
        )

        // --- Allow free rotation ---

        // PlayerActivity.onResume requests FULL_SENSOR (10) instead of SENSOR_LANDSCAPE (6).
        val onResume = classes.classDef("Laxis/android/sdk/app/player/PlayerActivity;").method("onResume", emptyList())
        val resumeInsns = onResume.instructions()
        val request = indexOfCall(resumeInsns, "setRequestedOrientation", listOf("I"), "PlayerActivity.onResume")
        val orientationArg = (resumeInsns[request] as FiveRegisterInstruction).registerD
        assertTrue(
            resumeInsns[request - 1].isConst(orientationArg, 10, Opcode.CONST_16),
            "PlayerActivity.onResume does not request FULL_SENSOR: ${resumeInsns[request - 1].opcode}\n$diagnostics",
        )

        // --- Keep autoplaying episodes ---

        val viewModel = classes.classDef(DRTV_PLAYER_VIEW_MODEL)
        val stockViewModel = patchedApkClasses(apk).classDef(DRTV_PLAYER_VIEW_MODEL)

        // 1. chainplayTimedOut() answers false, with its stock body behind the early return.
        val timedOut = viewModel.method("chainplayTimedOut", emptyList())
        assertForcedBoolean(timedOut, false, "PlayerViewModel.chainplayTimedOut", diagnostics)
        assertEquals(
            stockViewModel.method("chainplayTimedOut", emptyList()).instructions().map { it.drtvShape() },
            timedOut.instructions().drop(2).map { it.drtvShape() },
            "chainplayTimedOut changed beyond the early return",
        )

        // 2. shouldAutoPlayNextEpisode: the if-gtz right after the single cmp-long (the inactivity
        // comparison) is a nop; the next-item and countdown > 0 checks and every register stay.
        val autoPlay = viewModel.method("shouldAutoPlayNextEpisode", emptyList()).instructions()
        val stockAutoPlay = stockViewModel.method("shouldAutoPlayNextEpisode", emptyList()).instructions()
        val compare = stockAutoPlay.indices.single { stockAutoPlay[it].opcode == Opcode.CMP_LONG }
        assertEquals(Opcode.IF_GTZ, stockAutoPlay[compare + 1].opcode, "stock shouldAutoPlayNextEpisode guard")
        assertEquals(Opcode.NOP, autoPlay[compare + 1].opcode, "shouldAutoPlayNextEpisode still compares the inactivity time\n$diagnostics")
        assertTrue(autoPlay.none { it.opcode == Opcode.IF_GTZ }, "shouldAutoPlayNextEpisode keeps an if-gtz")
        assertEquals(
            stockAutoPlay.map { it.drtvShape() }.filterIndexed { index, _ -> index != compare + 1 },
            autoPlay.map { it.drtvShape() }.filterIndexed { index, _ -> index != compare + 1 },
            "shouldAutoPlayNextEpisode changed beyond the removed comparison",
        )
        assertTrue(
            autoPlay.any { it.opcode == Opcode.IF_LEZ } && autoPlay.any { it.opcode == Opcode.IF_EQZ },
            "shouldAutoPlayNextEpisode lost its next-item or countdown check",
        )

        // --- Next episode countdown (default 5 s) ---

        assertDrtvCountdown(classes, patchedApkClasses(apk), 5_000)
    }
}

internal const val DRTV_PLAYER_VIEW_MODEL = "Laxis/android/sdk/app/player/viewmodel/PlayerViewModel;"

/** Opcode, registers and reference: enough to tell a moved or rewired instruction apart. */
internal fun Instruction.drtvShape() = buildString {
    append(opcode)
    when (val insn = this@drtvShape) {
        is FiveRegisterInstruction -> append(" {${insn.registerC},${insn.registerD},${insn.registerE}}")
        is TwoRegisterInstruction -> append(" a=${insn.registerA} b=${insn.registerB}")
        is OneRegisterInstruction -> append(" a=${insn.registerA}")
    }
    (this@drtvShape as? ReferenceInstruction)?.let { append(" r=").append(it.reference) }
    (this@drtvShape as? NarrowLiteralInstruction)?.let { append(" #").append(it.narrowLiteral) }
}

/**
 * The PlayerViewModel constructor loads [millis] into the register of the one chainPlayCountdown
 * store right before it (after the stock long-to-int of the server value), and nothing else changed.
 */
internal fun assertDrtvCountdown(classes: List<ClassDef>, stockClasses: List<ClassDef>, millis: Int) {
    fun List<ClassDef>.init() = single { it.type == DRTV_PLAYER_VIEW_MODEL }.methods.single { method ->
        method.name == "<init>" && method.instructions().any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getChainPlayCountdown"
        }
    }
    fun List<Instruction>.store() = indices.single { index ->
        val field = (this[index] as? ReferenceInstruction)?.reference as? FieldReference
        this[index].opcode == Opcode.IPUT && field?.definingClass == DRTV_PLAYER_VIEW_MODEL && field.name == "chainPlayCountdown"
    }
    val insns = classes.init().instructions()
    val stockInsns = stockClasses.init().instructions()
    val store = insns.store()
    val register = (insns[store] as TwoRegisterInstruction).registerA
    val load = insns[store - 1]
    assertTrue(
        load.opcode in setOf(Opcode.CONST, Opcode.CONST_16) && (load as OneRegisterInstruction).registerA == register &&
            (load as NarrowLiteralInstruction).narrowLiteral == millis,
        "chainPlayCountdown is not set to $millis ms: ${load.drtvShape()}",
    )
    assertTrue(
        insns[store - 2].opcode == Opcode.LONG_TO_INT && (insns[store - 2] as OneRegisterInstruction).registerA == register,
        "the countdown load does not follow the server value's long-to-int: ${insns[store - 2].drtvShape()}",
    )
    assertEquals(store - 1, stockInsns.store(), "the countdown store moved by more than the inserted load")
    assertEquals(
        stockInsns.map { it.drtvShape() },
        insns.map { it.drtvShape() }.filterIndexed { index, _ -> index != store - 1 },
        "PlayerViewModel.<init> changed beyond the countdown load",
    )
}
