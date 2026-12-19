import com.android.tools.smali.dexlib2.AccessFlags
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
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "org.mozilla.firefox"
private const val SETTINGS = "Lorg/mozilla/fenix/utils/Settings;"
private const val HTTP_STATUS = "Lmozilla/telemetry/glean/internal/UploadResult\$HttpStatus;"
private const val PING_UPLOADER = "Lmozilla/telemetry/glean/net/PingUploader;"
private const val UPLOAD_REQUEST = "Lmozilla/telemetry/glean/net/CapablePingUploadRequest;"
private const val CRASH_REPORTER_SERVICE = "Lmozilla/components/lib/crash/service/CrashReporterService;"
private const val INSTANCE_INFO = "Lorg/mozilla/gecko/process/ServiceAllocator\$e;"
private const val PRIORITY_LEVEL = "Lorg/mozilla/gecko/process/ServiceAllocator\$PriorityLevel;"
private const val GECKO_PROCESS_TYPE = "Lorg/mozilla/gecko/process/GeckoProcessType;"
private const val ONBOARDING_CARD_TYPE = "Lorg/mozilla/fenix/nimbus/OnboardingCardType;"
private const val CUSTOM_EXTENSION_COLLECTION = "customExtensionCollectionFeature"
private const val SETTINGS_FRAGMENT = "Lorg/mozilla/fenix/settings/SettingsFragment;"
private const val SET_AS_DEFAULT_PROMPT_LAMBDA = "Lorg/mozilla/fenix/HomeActivity\$maybeShowSetAsDefaultBrowserPrompt\$1;"

class FirefoxSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
    private fun Instruction.typeRef(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
    private fun Instruction.registerA(): Int = (this as OneRegisterInstruction).registerA
    private fun Instruction.literal(): Int = (this as NarrowLiteralInstruction).narrowLiteral
    private fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)
    private fun Method.p(index: Int): Int = implementation!!.registerCount - params().size - 1 + index

    private fun assertReturnsNull(method: Method, label: String) {
        val insns = method.instructions()
        assertTrue(
            insns.getOrNull(0)?.opcode == Opcode.CONST_4 && insns[0].literal() == 0 &&
                insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT && insns[1].registerA() == insns[0].registerA(),
            "$label does not return null at once: ${insns.take(2).map { it.opcode }}",
        )
    }

    private fun assertReturnsStatic(method: Method, owner: String, field: String, label: String) {
        val insns = method.instructions()
        val ref = insns.getOrNull(0)?.fieldRef()
        assertTrue(
            insns.getOrNull(0)?.opcode == Opcode.SGET_OBJECT && ref?.definingClass == owner && ref.name == field &&
                insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT && insns[1].registerA() == insns[0].registerA(),
            "$label does not return $owner->$field at once: ${insns.take(2).map { it.opcode }} $ref",
        )
    }

    /** `new-instance vX, type` + `invoke-direct {vX, ...}, type-><init>` + ... + `return-object vX` at entry. */
    private fun assertReturnsNew(method: Method, type: String, label: String, constructorParams: List<String>) {
        val insns = method.instructions()
        assertTrue(insns.getOrNull(0)?.opcode == Opcode.NEW_INSTANCE && insns[0].typeRef() == type, "$label does not start with new $type")
        val register = insns[0].registerA()
        val init = insns.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
        val ctor = insns[init].methodRef()!!
        assertTrue(
            ctor.definingClass == type && ctor.name == "<init>" && ctor.parameterTypes.map(CharSequence::toString) == constructorParams &&
                (insns[init] as FiveRegisterInstruction).registerC == register,
            "$label does not construct $type($constructorParams): $ctor",
        )
        assertTrue(
            insns.getOrNull(init + 1)?.opcode == Opcode.RETURN_OBJECT && insns[init + 1].registerA() == register,
            "$label does not return the new $type",
        )
    }

    @Test
    fun `Firefox telemetry, sponsored content, about-config, secret settings, prompts, background tabs and DNS are patched`() {
        val root = repoRoot()
        val apk = File(root, "apks/firefox/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "162.0.1",
            patchNames = setOf(
                "Disable telemetry",
                "Hide sponsored content",
                "Enable about:config",
                "Unlock secret settings",
                "Hide promotional prompts",
                "Keep background tabs loaded",
                DNS_FILTER,
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun classDef(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes")
        fun method(type: String, name: String, params: List<String>): Method = classDef(type).method(name, params)
        val settings = classDef(SETTINGS)

        // ── Disable telemetry ──────────────────────────────────────────────────────────────
        // 1. Every PingUploader that builds an HttpStatus answers HttpStatus(200) at once.
        val uploaders = classes.filter { PING_UPLOADER in it.interfaces }
        val hooked = uploaders.mapNotNull { uploader ->
            uploader.methods.singleOrNull { it.name == "upload" && it.params() == listOf(UPLOAD_REQUEST) && it.implementation != null }
                ?.takeIf { upload -> upload.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == HTTP_STATUS } }
                ?.let { uploader.type to it }
        }
        assertEquals(
            2,
            hooked.size,
            "expected the two Glean uploaders, found ${hooked.map { it.first }}",
        )
        for ((type, upload) in hooked) {
            assertReturnsNew(upload, HTTP_STATUS, "$type->upload", listOf("I"))
            val insns = upload.instructions()
            assertTrue(insns[1].opcode == Opcode.CONST_16 && insns[1].literal() == 200, "$type->upload status is not 200")
            assertEquals(insns[1].registerA(), (insns[2] as FiveRegisterInstruction).registerD, "$type->upload status register")
        }
        // BaseUploader only delegates and is left alone.
        assertEquals(
            Opcode.INVOKE_VIRTUAL,
            method("Lmozilla/telemetry/glean/net/BaseUploader;", "upload", listOf(UPLOAD_REQUEST)).instructions().first().opcode,
            "BaseUploader.upload changed",
        )

        // 2. Telemetry, daily usage ping, marketing and Studies read as off.
        listOf("isTelemetryEnabled", "isDailyUsagePingEnabled", "isMarketingTelemetryEnabled", "isExperimentationEnabled")
            .forEach { assertForcedBoolean(settings.method(it, emptyList()), false, "Settings.$it") }

        // 3. The Adjust statics Fenix calls return at once.
        val adjust = classDef("Lcom/adjust/sdk/Adjust;")
        mapOf(
            "initSdk" to listOf("Lcom/adjust/sdk/AdjustConfig;"),
            "enable" to emptyList(),
            "trackEvent" to listOf("Lcom/adjust/sdk/AdjustEvent;"),
            "trackThirdPartySharing" to listOf("Lcom/adjust/sdk/AdjustThirdPartySharing;"),
            "gdprForgetMe" to listOf("Landroid/content/Context;"),
        ).forEach { (name, params) -> assertReturnsEarlyVoid(adjust.method(name, params), "Adjust.$name") }

        // 4. Sentry never initialises when present; every concrete report overload on every crash
        // service answers at once.
        classes.firstOrNull { it.type == "Lmozilla/components/lib/crash/sentry/SentryService;" }
            ?.method("initIfNeeded", emptyList())
            ?.let { assertReturnsEarlyVoid(it, "SentryService.initIfNeeded") }
        val services = classes.filter { CRASH_REPORTER_SERVICE in it.interfaces }
        if (services.isNotEmpty()) {
            assertTrue(
                "Lmozilla/components/lib/crash/service/socorro/MozillaSocorroService;" in services.map { it.type },
                "Socorro crash service missing: ${services.map { it.type }}",
            )
        }
        for (service in services) {
            val reports = service.methods.filter { it.name == "report" && it.implementation != null }
            assertTrue(reports.size >= 3, "${service.type} has ${reports.size} report overloads")
            assertTrue(
                reports.any { it.params() == listOf("Lmozilla/components/lib/crash/Crash\$UncaughtExceptionCrash;") },
                "${service.type} has no report(UncaughtExceptionCrash)",
            )
            for (report in reports) {
                val label = "${service.type}->report(${report.params().joinToString()})"
                if (report.returnType == "V") assertReturnsEarlyVoid(report, label) else assertReturnsNull(report, label)
            }
        }

        // 5. Nimbus downloads no experiments. 162.0 renamed the application-services class; the AC
        // subclass does not override fetchExperiments, so assert the concrete fetch on its superclass.
        val acNimbus = classDef("Lmozilla/components/service/nimbus/Nimbus;")
        val appServicesNimbus = classDef(acNimbus.superclass ?: error("${acNimbus.type} has no superclass"))
        val nimbusFetch = appServicesNimbus.methods.single {
            it.name == "fetchExperiments" && it.params().isEmpty() && it.returnType == "V"
        }
        assertTrue(acNimbus.methods.none { it.name == "fetchExperiments" }, "AC Nimbus overrides fetchExperiments")
        assertReturnsEarlyVoid(nimbusFetch, "Nimbus.fetchExperiments")

        // ── Hide sponsored content ─────────────────────────────────────────────────────────
        listOf("getShowContileFeature", "getShowPocketSponsoredStories", "getShowSponsoredSuggestions")
            .forEach { assertForcedBoolean(settings.method(it, emptyList()), false, "Settings.$it") }
        // Non-sponsored suggestions are not touched.
        assertTrue(
            settings.method("getShowNonSponsoredSuggestions", emptyList()).instructions().first().opcode != Opcode.CONST_4,
            "getShowNonSponsoredSuggestions was changed",
        )
        assertForcedBoolean(
            method("Lorg/mozilla/fenix/home/pocket/ContentRecommendationsFeatureHelper;", "isPocketSponsoredStoriesFeatureEnabled", listOf("Landroid/content/Context;")),
            false,
            "isPocketSponsoredStoriesFeatureEnabled",
        )
        classes.firstOrNull { it.type == "Lmozilla/components/service/mars/MacTopSitesProvider;" }?.let { provider ->
            val getTopSites = provider.methods.filter { it.name == "getTopSites" && it.implementation != null }
            if (getTopSites.isNotEmpty()) {
                getTopSites.forEach {
                    val first = it.instructions().first()
                    assertTrue(
                        first.opcode == Opcode.INVOKE_STATIC &&
                            first.methodRef()?.let { ref -> ref.definingClass == "Ljava/util/Collections;" && ref.name == "emptyList" } == true,
                        "MacTopSitesProvider.getTopSites does not return Collections.emptyList()",
                    )
                }
            }
        }

        // ── Enable about:config ────────────────────────────────────────────────────────────
        val aboutConfig = method("Lorg/mozilla/geckoview/GeckoRuntimeSettings\$Builder;", "aboutConfigEnabled", listOf("Z"))
        val first = aboutConfig.instructions().first()
        assertTrue(
            first.opcode == Opcode.CONST_4 && first.literal() == 1 && first.registerA() == aboutConfig.p(1),
            "aboutConfigEnabled does not set p1 to true first: ${first.opcode}",
        )

        // ── Unlock secret settings ─────────────────────────────────────────────────────────
        assertForcedBoolean(settings.method("getShowSecretDebugMenuThisSession", emptyList()), true, "Settings.getShowSecretDebugMenuThisSession")
        val clinit = method("Lorg/mozilla/fenix/FeatureFlags;", "<clinit>", emptyList()).instructions()
        val stores = clinit.indices.filter { clinit[it].opcode == Opcode.SPUT_BOOLEAN && clinit[it].fieldRef()?.name == CUSTOM_EXTENSION_COLLECTION }
        assertEquals(2, stores.size, "customExtensionCollectionFeature stores")
        val (stock, forced) = stores
        assertEquals(stock + 2, forced, "the forced store does not follow the stock one")
        assertTrue(
            clinit[forced - 1].opcode == Opcode.CONST_16 && clinit[forced - 1].literal() == 1 &&
                clinit[forced - 1].registerA() == clinit[forced].registerA(),
            "customExtensionCollectionFeature is not forced to true",
        )

        // ── Hide promotional prompts ───────────────────────────────────────────────────────
        // 1-3. No next message, no microsurveys, the notification worker succeeds at once.
        assertReturnsNull(
            method("Lmozilla/components/service/nimbus/messaging/NimbusMessagingStorage;", "getNextMessage", listOf("Ljava/lang/String;", "Ljava/util/List;", "Ljava/util/Map;")),
            "NimbusMessagingStorage.getNextMessage(String, List, Map)",
        )
        assertForcedBoolean(settings.method("getMicrosurveyFeatureEnabled", emptyList()), false, "Settings.getMicrosurveyFeatureEnabled")
        val worker = classDef("Lorg/mozilla/fenix/messaging/MessageNotificationWorker;")
        val doWork = worker.methods.single {
            it.name == "doWork" && it.returnType == "Ljava/lang/Object;" && it.params().size == 1
        }
        val stockDoWork = StockMethods.find(doWork) ?: error("stock MessageNotificationWorker.doWork not found")
        val successType = stockDoWork.instructions().mapNotNull { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) insn.typeRef() else null
        }.distinct().single { it.startsWith("Landroidx/work/") && '$' in it }
        assertReturnsNew(doWork, successType, "MessageNotificationWorker.doWork", emptyList())

        // 4. HomeActivity.onCreate: the default-browser prompt guard (uc2$a.b(Context)) is forced true.
        val onCreate = method("Lorg/mozilla/fenix/HomeActivity;", "onCreate", listOf("Landroid/os/Bundle;")).instructions()
        val prompt = onCreate.indices.singleOrNull { i ->
            onCreate[i].opcode == Opcode.SGET_OBJECT && onCreate[i].fieldRef()?.let {
                it.definingClass == SET_AS_DEFAULT_PROMPT_LAMBDA && it.name == "INSTANCE"
            } == true
        } ?: error("HomeActivity.onCreate does not build the default-browser prompt lambda")
        val skip = (prompt - 1 downTo maxOf(0, prompt - 12)).firstOrNull { onCreate[it].opcode == Opcode.IF_NEZ }
            ?: error("HomeActivity.onCreate: no default-browser prompt if-nez guard")
        val defaultRegister = (onCreate[skip] as OneRegisterInstruction).registerA
        val guardForced = (skip - 1 downTo maxOf(0, skip - 40)).any {
            onCreate[it].opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) && onCreate[it].literal() == 1 &&
                onCreate[it].registerA() == defaultRegister
        }
        assertTrue(guardForced, "the default-browser prompt guard v$defaultRegister is not forced to true")

        // 5. Onboarding: the card filter lambda (found by shape, like the patch) gets no default browser card and drops SYNC_SIGN_IN.
        val lambda = classes.singleOrNull { classDef ->
            classDef.type.startsWith("Lorg/mozilla/fenix/onboarding/view/OnboardingMapperKt\$\$") &&
                "Lkotlin/jvm/functions/Function1;" in classDef.interfaces &&
                classDef.methods.any { m -> m.name == "<init>" && m.params().let { it.isNotEmpty() && it.all { p -> p == "Z" } } }
        }
        if (lambda != null) {
        val lambdaInit = lambda.methods.single { it.name == "<init>" }
        val initFirst = lambdaInit.instructions().first()
        assertTrue(
            initFirst.opcode == Opcode.CONST_4 && initFirst.literal() == 0 && initFirst.registerA() == lambdaInit.p(1),
            "the onboarding default browser flag is not forced to false",
        )
        val filter = lambda.method("invoke", listOf("Ljava/lang/Object;")).instructions()
        val cast = filter.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.typeRef() == ONBOARDING_CARD_TYPE }
        val syncSignIn = filter[cast + 1]
        val compare = filter[cast + 2]
        assertTrue(
            syncSignIn.opcode == Opcode.SGET_OBJECT && syncSignIn.fieldRef()?.let { it.definingClass == ONBOARDING_CARD_TYPE && it.name == "SYNC_SIGN_IN" } == true,
            "the onboarding filter does not load SYNC_SIGN_IN after the card type",
        )
        assertTrue(
            compare.opcode == Opcode.IF_NE && (compare as TwoRegisterInstruction).registerA == filter[cast].registerA() &&
                compare.registerB == syncSignIn.registerA(),
            "the onboarding filter does not compare the card type with SYNC_SIGN_IN",
        )
        assertEquals(
            listOf(Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
            filter.subList(cast + 3, cast + 7).map { it.opcode },
            "the onboarding filter does not answer false for SYNC_SIGN_IN",
        )
        assertEquals(0, filter[cast + 3].literal(), "SYNC_SIGN_IN answer")
        }

        // 6-7. Follow-up onboarding and the automatic rating prompt.
        assertReturnsEarlyVoid(method("Lorg/mozilla/fenix/onboarding/continuous/ContinuousOnboardingFeature;", "start", emptyList()), "ContinuousOnboardingFeature.start")
        val reviewPrompt = classDef("Lorg/mozilla/fenix/reviewprompt/ShowReviewPromptBinding;")
        val onState = reviewPrompt.methods.single {
            it.name == "onState" && it.returnType == "Ljava/lang/Object;" && it.params().size == 2
        }
        val stockOnState = StockMethods.find(onState) ?: error("stock ShowReviewPromptBinding.onState not found")
        val stockInsns = stockOnState.instructions()
        val unit = stockInsns.withIndex().firstNotNullOfOrNull { (index, insn) ->
            if (insn.opcode != Opcode.SGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = insn.fieldRef() ?: return@firstNotNullOfOrNull null
            val returned = stockInsns.drop(index + 1).take(2).any {
                it.opcode == Opcode.RETURN_OBJECT &&
                    (it as OneRegisterInstruction).registerA == (insn as OneRegisterInstruction).registerA
            }
            if (ref.type == ref.definingClass && returned) ref else null
        } ?: error("stock ShowReviewPromptBinding.onState has no Unit singleton return")
        assertReturnsStatic(onState, unit.definingClass, unit.name, "ShowReviewPromptBinding.onState")

        // ── Keep background tabs loaded ────────────────────────────────────────────────────
        val instanceInfo = classDef(INSTANCE_INFO)
        val helper = instanceInfo.methods.single { it.name == "morpheKeepContentProcessPriority" }
        assertTrue(
            AccessFlags.STATIC.isSet(helper.accessFlags) && helper.params() == listOf(INSTANCE_INFO, PRIORITY_LEVEL) &&
                helper.returnType == PRIORITY_LEVEL,
            "the priority helper is not static PriorityLevel(InstanceInfo, PriorityLevel)",
        )
        val helperFields = helper.instructions().mapNotNull { it.fieldRef() }.map { "${it.definingClass}->${it.name}" }
        assertEquals(
            listOf("$INSTANCE_INFO->b") +
                listOf("CONTENT", "CONTENT_ISOLATED", "CONTENT_ISOLATED_WITH_ZYGOTE").map { "$GECKO_PROCESS_TYPE->$it" } +
                listOf("$PRIORITY_LEVEL->IDLE", "$PRIORITY_LEVEL->BACKGROUND"),
            helperFields,
            "priority helper fields",
        )
        val setPriority = instanceInfo.method("d", listOf(PRIORITY_LEVEL, "I"))
        val setInsns = setPriority.instructions()
        val call = setInsns[0] as FiveRegisterInstruction
        assertTrue(
            setInsns[0].opcode == Opcode.INVOKE_STATIC && setInsns[0].methodRef()?.name == helper.name &&
                call.registerCount == 2 && call.registerC == setPriority.p(0) && call.registerD == setPriority.p(1),
            "d does not pass (this, level) to the helper first",
        )
        assertTrue(
            setInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && setInsns[1].registerA() == setPriority.p(1),
            "d does not take the helper's level",
        )
        assertForcedBoolean(settings.method("getTabReloadCoverEnabled", emptyList()), true, "Settings.getTabReloadCoverEnabled")

        // ── DNS filter ─────────────────────────────────────────────────────────────────────
        // Default options: GeckoView TRR only (3) with the default resolver, the stored choice
        // reads as Max protection and the Settings entry is hidden.
        assertGeckoViewDnsForced(classes, DEFAULT_DOH_URL, trrMode = 3)
        val maxMode = classes.single { it.type == "Lorg/mozilla/fenix/settings/doh/ProtectionLevel\$Max;" }
            .method("toDohSettingsMode", emptyList())
            .instructions().first { it.opcode == Opcode.SGET_OBJECT }.fieldRef()!!.name
        val getMode = settings.method("getDohSettingsMode", emptyList())
        assertReturnsStatic(getMode, getMode.returnType, maxMode, "Settings.getDohSettingsMode")
        assertDohEntryHidden(classes.first { it.type == SETTINGS_FRAGMENT })

        // Fallback mode and another resolver: TRR first (2) and Increased protection.
        val fallback = applyDnsFilterFallback(apk, workDir, PKG, "162.0.1")
        assertGeckoViewDnsForced(fallback, OTHER_DOH_URL, trrMode = 2)
        val fallbackSettings = fallback.first { it.type == SETTINGS }
        val increasedMode = fallback.first { it.type == "Lorg/mozilla/fenix/settings/doh/ProtectionLevel\$Increased;" }
            .method("toDohSettingsMode", emptyList())
            .instructions().first { it.opcode == Opcode.SGET_OBJECT }.fieldRef()!!.name
        val getFallbackMode = fallbackSettings.method("getDohSettingsMode", emptyList())
        assertReturnsStatic(getFallbackMode, getFallbackMode.returnType, increasedMode, "Settings.getDohSettingsMode (fallback)")
        assertDohEntryHidden(fallback.first { it.type == SETTINGS_FRAGMENT })
    }

    /** SettingsFragment.onResume: the getShowDohEntryPoint() result is overwritten with false right before setVisible(Z). */
    private fun assertDohEntryHidden(fragment: ClassDef) {
        val onResume = fragment.method("onResume", emptyList())
        val insns = onResume.instructions()
        val call = insns.indices.firstOrNull { i ->
            insns[i].methodRef()?.let {
                it.definingClass == SETTINGS && it.name == "getShowDohEntryPoint" &&
                    it.parameterTypes.isEmpty() && it.returnType == "Z"
            } == true
        } ?: error("SettingsFragment.onResume does not call Settings.getShowDohEntryPoint")
        val setVisible = (call + 1 until insns.size).first { insns[it].methodRef()?.name == "setVisible" }
        val forced = insns[setVisible - 1]
        val visible = (insns[setVisible] as FiveRegisterInstruction).registerD
        assertTrue(
            (forced.opcode == Opcode.CONST_4 || forced.opcode == Opcode.CONST_16) && forced.literal() == 0 && forced.registerA() == visible &&
                insns[setVisible - 2].opcode == Opcode.MOVE_RESULT && insns[setVisible - 2].registerA() == visible,
            "SettingsFragment.onResume does not force the DoH entry's visibility to false: ${insns.subList(setVisible - 2, setVisible + 1).map { it.opcode }}",
        )
    }
}
