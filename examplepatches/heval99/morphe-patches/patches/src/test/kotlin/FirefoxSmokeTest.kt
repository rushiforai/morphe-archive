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
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

private const val PKG = "org.mozilla.firefox"
private const val PAYWALL_EXTENSION = "Lapp/template/extension/firefox/PaywallBypass;"
private const val PAYWALL_ASSETS = "assets/extensions/bypasspaywalls"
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
private const val CORE = "Lorg/mozilla/fenix/components/Core;"
private const val ENGINE_VIEW = "Lmozilla/components/browser/engine/gecko/GeckoEngineView;"
private const val DARK_COVER = -14013906
private const val VPN_MENU_ITEM = "Lorg/mozilla/fenix/ipprotection/VpnMenuItemProvider;"
private const val VPN_HELPER = "morpheVpnEligibilityWhileInUse"
private const val TRUST_PANEL_FRAGMENT = "Lorg/mozilla/fenix/settings/trustpanel/TrustPanelFragment;"
private const val SET_AS_DEFAULT_PROMPT_LAMBDA = "Lorg/mozilla/fenix/HomeActivity\$maybeShowSetAsDefaultBrowserPrompt\$1;"

class FirefoxSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.registerA(): Int = (this as OneRegisterInstruction).registerA
    private fun Instruction.literal(): Int = (this as NarrowLiteralInstruction).narrowLiteral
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
    fun `Firefox telemetry, sponsored content, about-config, secret settings, prompts, background tabs, duplicate tabs, tab search, DNS, OLED theme and VPN are patched`() {
        val root = repoRoot()
        val apk = File(root, "apks/firefox/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        var patchedApk: File? = null
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "162.0.2",
            patchNames = setOf(
                "Disable telemetry",
                "Hide sponsored content",
                "Enable about:config",
                "Unlock secret settings",
                "Hide promotional prompts",
                "Keep background tabs loaded",
                "Close duplicate tabs",
                "Close tabs from tab search",
                DNS_FILTER,
                "Enable OLED theme",
                "Hide built-in VPN",
                "Bypass paywalls",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patchedApk = it },
        )
        val byType = classes.associateBy { it.type }
        fun classDef(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes")
        fun method(type: String, name: String, params: List<String>): Method = classDef(type).method(name, params)
        val settings = classDef(SETTINGS)

        // ── Bypass paywalls ────────────────────────────────────────────────────────────────────
        ZipFile(patchedApk ?: error("patched APK was not captured")).use { zip ->
            fun text(path: String): String {
                val entry = zip.getEntry("$PAYWALL_ASSETS/$path") ?: error("$PAYWALL_ASSETS/$path not in the patched APK")
                return zip.getInputStream(entry).use { it.readBytes().toString(Charsets.UTF_8) }
            }
            val manifest = text("manifest.json")
            assertTrue(manifest.contains("\"name\": \"Bypass Paywalls Clean\""), "paywall manifest name")
            assertTrue(manifest.contains("\"version\": \"4.5.1.5\""), "paywall manifest version")
            assertTrue(!manifest.contains("update_url"), "paywall manifest still has update_url")
            assertTrue(text("background.js").contains("var optin_update = false;"), "paywall update check is on by default")
            for (file in listOf(
                "sites.js", "contentScript.js", "contentScript_once.js", "contentScript_once_var.js",
                "cs_local/contentScript_en.js", "cs_local/contentScript_fr.js", "cs_local/contentScript_de.js",
                "options/options.html", "options/popup.html", "custom/sites_custom.json", "LICENSE",
            )) {
                assertTrue(zip.getEntry("$PAYWALL_ASSETS/$file") != null, "$PAYWALL_ASSETS/$file missing")
            }
        }
        val paywallCreate = method(
            "Lorg/mozilla/geckoview/GeckoRuntime;", "create",
            listOf("Landroid/content/Context;", "Lorg/mozilla/geckoview/GeckoRuntimeSettings;"),
        )
        val paywallInsns = paywallCreate.instructions()
        val paywallCall = paywallInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC && insn.methodRef()?.let {
                it.definingClass == PAYWALL_EXTENSION && it.name == "install" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && it.returnType == "V"
            } == true
        }
        assertTrue(paywallCall >= 0, "GeckoRuntime.create does not install the paywall add-on")
        val paywallHelper = classDef("Lapp/template/extension/firefox/PaywallBypass;")
        assertTrue(
            paywallHelper.methods.any { it.name == "install" && it.params() == listOf("Ljava/lang/Object;") && it.returnType == "V" },
            "the paywall extension helper class or install method is missing",
        )
        assertTrue(
            paywallInsns.drop(paywallCall + 1).firstOrNull { it.opcode == Opcode.RETURN_OBJECT } != null,
            "the paywall add-on install is after GeckoRuntime.create's return",
        )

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

        // 8. No "set as default browser" banner in the menu; the menu item still asks this getter.
        assertForcedBoolean(settings.method("getShouldShowMenuBanner", emptyList()), false, "Settings.getShouldShowMenuBanner")
        assertTrue(
            classDef("Lorg/mozilla/fenix/browser/DefaultBrowserMenuItemProvider;").methods.single { it.name == "<init>" }
                .instructions().any { it.methodRef()?.name == "getShouldShowMenuBanner" },
            "the menu banner no longer depends on getShouldShowMenuBanner",
        )

        // ── Enable OLED theme ──────────────────────────────────────────────────────────────
        assertOledRowShown(settings, ::classDef)
        val engineSettings = classDef(CORE).methods.single { m -> m.instructions().any { it.fieldRef()?.name == "fx_mobile_surface" } }
        val getColor = engineSettings.instructions().indexOfFirst { it.fieldRef()?.name == "fx_mobile_surface" } + 1
        assertEquals("getColor", engineSettings.instructions()[getColor].methodRef()?.name, "Core's clear colour")
        assertBlackWhenOled(
            engineSettings,
            start = getColor + 2,
            color = engineSettings.instructions()[getColor + 1].registerA(),
            context = (engineSettings.instructions()[getColor] as FiveRegisterInstruction).registerC,
            label = "Core's clear colour",
        )
        val colorScheme = classDef(ENGINE_VIEW).methods.single { m -> m.instructions().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == DARK_COVER } }
        val colorSchemeInsns = colorScheme.instructions()
        val dark = colorSchemeInsns.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == DARK_COVER }
        assertEquals("getContext", colorSchemeInsns[dark + 1].methodRef()?.name, "GeckoEngineView's cover takes the view's context")
        val cover = colorSchemeInsns.drop(dark).first { it.methodRef()?.name == "coverUntilFirstPaint" } as FiveRegisterInstruction
        assertEquals(cover.registerC, (colorSchemeInsns[dark + 1] as FiveRegisterInstruction).registerC, "the view asked for its context")
        assertEquals(colorSchemeInsns[dark].registerA(), cover.registerD, "the painted cover colour")
        assertBlackWhenOled(
            colorScheme,
            start = dark + 3,
            color = cover.registerD,
            context = colorSchemeInsns[dark + 2].registerA(),
            label = "GeckoEngineView's page cover",
            written = 10,
        )

        // ── Hide built-in VPN ──────────────────────────────────────────────────────────────
        assertVpnEntriesHidden(::classDef)
        assertForcedBoolean(
            method("Lorg/mozilla/fenix/ipprotection/store/DefaultIPProtectionPromptRepository;", "canShowIPProtectionPrompt", emptyList()),
            false,
            "canShowIPProtectionPrompt",
        )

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

        // ── Close duplicate tabs ───────────────────────────────────────────────────────────
        assertDuplicatesEntry(::classDef)

        // ── Close tabs from tab search ─────────────────────────────────────────────────────
        assertSearchCloseButtons(classes, ::classDef)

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
        val fallback = applyDnsFilterFallback(apk, workDir, PKG, "162.0.2")
        assertGeckoViewDnsForced(fallback, OTHER_DOH_URL, trrMode = 2)
        val fallbackSettings = fallback.first { it.type == SETTINGS }
        val increasedMode = fallback.first { it.type == "Lorg/mozilla/fenix/settings/doh/ProtectionLevel\$Increased;" }
            .method("toDohSettingsMode", emptyList())
            .instructions().first { it.opcode == Opcode.SGET_OBJECT }.fieldRef()!!.name
        val getFallbackMode = fallbackSettings.method("getDohSettingsMode", emptyList())
        assertReturnsStatic(getFallbackMode, getFallbackMode.returnType, increasedMode, "Settings.getDohSettingsMode (fallback)")
        assertDohEntryHidden(fallback.first { it.type == SETTINGS_FRAGMENT })
    }

    /** getEnableOledTheme() returns getPreferences().getBoolean(<the delegate's key>, true), and still decides the row. */
    private fun assertOledRowShown(settings: ClassDef, classDef: (String) -> ClassDef) {
        val getter = settings.method("getEnableOledTheme", emptyList())
        assertChangedFromStock(getter, "Settings.getEnableOledTheme")
        val insns = getter.instructions()
        assertEquals(
            listOf(
                Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.CONST_4, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.RETURN,
            ),
            insns.take(8).map { it.opcode },
            "getEnableOledTheme",
        )
        val delegate = insns[0].fieldRef()!!
        val key = insns[1].fieldRef()!!
        assertEquals("enableOledTheme\$delegate", delegate.name, "the OLED row's stored setting")
        assertTrue(
            key.definingClass == delegate.type && key.type == "Ljava/lang/String;" &&
                insns[1].registerA() == insns[0].registerA() && (insns[1] as TwoRegisterInstruction).registerB == insns[0].registerA(),
            "the key is not read from the delegate: $key",
        )
        // The stock delegate reads that same field as its preference key.
        assertTrue(
            classDef(delegate.type).method("getValue").instructions().any { it.fieldRef()?.name == key.name },
            "${delegate.type}.getValue does not use ${key.name}",
        )
        assertEquals("getPreferences", insns[2].methodRef()?.name, "the preferences asked")
        val getBoolean = insns[5] as FiveRegisterInstruction
        assertTrue(
            insns[4].literal() == 1 && insns[5].methodRef()?.name == "getBoolean" &&
                listOf(getBoolean.registerC, getBoolean.registerD, getBoolean.registerE) == listOf(insns[3], insns[1], insns[4]).map { it.registerA() } &&
                insns[7].registerA() == insns[6].registerA(),
            "getEnableOledTheme does not return getBoolean(key, true)",
        )
        // setupPreferences shows the row when the getter says so.
        val setup = classDef("Lorg/mozilla/fenix/settings/CustomizationFragment;").methods.single { it.name == "setupPreferences" }.instructions()
        val asked = setup.indexOfFirst { it.methodRef()?.name == "getEnableOledTheme" }
        assertTrue(
            asked >= 0 && setup.drop(asked).take(4).any { insn ->
                insn.methodRef()?.name == "setVisible" && (insn as FiveRegisterInstruction).registerD == setup[asked + 1].registerA()
            },
            "CustomizationFragment.setupPreferences does not show a row by getEnableOledTheme",
        )
    }

    /**
     * From [start]: getComponents(v[context]).getSettings().getShouldUseOledTheme(), and only then v[color] = black.
     * The scratch register must hold nothing the stock code still reads. [written] counts the patch's instructions.
     */
    private fun assertBlackWhenOled(method: Method, start: Int, color: Int, context: Int, label: String, written: Int = 8) {
        assertChangedFromStock(method, label)
        val insns = method.instructions()
        assertEquals(
            listOf("getComponents", "getSettings", "getShouldUseOledTheme"),
            listOf(start, start + 2, start + 4).map { insns[it].methodRef()?.name },
            label,
        )
        assertEquals(context, (insns[start] as FiveRegisterInstruction).registerC, "$label: context register")
        val scratch = insns[start + 1].registerA()
        assertTrue(
            listOf(start + 3, start + 5, start + 6).all { insns[it].registerA() == scratch } &&
                listOf(start + 2, start + 4).all { (insns[it] as FiveRegisterInstruction).registerC == scratch },
            "$label: the check does not stay in v$scratch",
        )
        val (jump, black) = insns[start + 6] to insns[start + 7]
        assertTrue(
            jump.opcode == Opcode.IF_EQZ && (jump as OffsetInstruction).codeOffset == jump.codeUnits + black.codeUnits,
            "$label: any other theme does not skip exactly the black",
        )
        assertTrue(
            black.opcode == Opcode.CONST_HIGH16 && black.literal() == 0xFF000000.toInt() && black.registerA() == color && color != scratch,
            "$label is not set to opaque black",
        )
        val after = start + 8
        val stock = StockMethods.find(method) ?: error("$label: no stock method")
        assertEquals(stock.instructions().size + written, insns.size, "$label: instructions added")
        assertEquals(
            stock.instructions().drop(after - written).take(10).map { it.opcode },
            insns.drop(after).take(10).map { it.opcode },
            "$label: the stock code after the check",
        )
        // Straight-line: the next stock use of the scratch register is a write, or the method returns first.
        for (insn in insns.drop(after)) {
            if (insn.opcode == Opcode.RETURN_VOID) return
            val writes = insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == scratch
            val reads = when (insn) {
                is FiveRegisterInstruction ->
                    scratch in listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
                is RegisterRangeInstruction -> scratch in insn.startRegister until insn.startRegister + insn.registerCount
                is TwoRegisterInstruction -> insn.registerB == scratch || (insn.registerA == scratch && !writes)
                is OneRegisterInstruction -> insn.registerA == scratch && !writes
                else -> false
            }
            assertTrue(!reads, "$label: v$scratch was still in use (${insn.opcode})")
            if (writes) return
            assertTrue(insn !is OffsetInstruction, "$label: v$scratch reaches a branch")
        }
        error("$label: no end found for v$scratch")
    }

    /** Menu item, Settings row and site panel compare the helper's answer; the VPN's own readers keep the real state. */
    private fun assertVpnEntriesHidden(classDef: (String) -> ClassDef) {
        val provider = classDef(VPN_MENU_ITEM)
        val helper = provider.methods.single { it.name == VPN_HELPER }
        val state = helper.params().single()
        assertTrue(
            AccessFlags.STATIC.isSet(helper.accessFlags) && AccessFlags.PUBLIC.isSet(helper.accessFlags) && AccessFlags.PUBLIC.isSet(provider.accessFlags),
            "the VPN helper cannot be called from the other entries",
        )
        val insns = helper.instructions()
        assertEquals(
            listOf(
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.CONST_4,
                Opcode.IF_GE, Opcode.CONST_4, Opcode.RETURN_OBJECT, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT,
            ),
            insns.map { it.opcode },
            "the VPN helper",
        )
        // The threshold is the ordinal of Activating: Disabled and everything before it hides the entries.
        val status = insns[0].methodRef()!!
        val names = classDef(status.returnType).method("<clinit>").instructions()
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertEquals("Activating", names[insns[4].literal()], "the first status that keeps the entries")
        assertEquals("Disabled", names[insns[4].literal() - 1], "the last status that hides the entries")
        assertTrue(
            (insns[5] as TwoRegisterInstruction).let { it.registerA == insns[3].registerA() && it.registerB == insns[4].registerA() } &&
                (insns[5] as OffsetInstruction).codeOffset == insns.subList(5, 8).sumOf { it.codeUnits },
            "a VPN in use does not go to the real eligibility",
        )
        assertEquals(0, insns[6].literal(), "the answer while the VPN is off")
        val eligibility = insns[8].fieldRef()!!
        assertEquals(state, eligibility.definingClass, "the eligibility's owner")

        for (type in listOf(VPN_MENU_ITEM, SETTINGS_FRAGMENT, TRUST_PANEL_FRAGMENT)) {
            val others = classDef(type).methods.filter { it.name != VPN_HELPER }
            assertTrue(
                others.none { m -> m.instructions().any { it.fieldRef()?.let { f -> f.definingClass == state && f.name == eligibility.name } == true } },
                "$type still reads the eligibility itself",
            )
            val entry = others.single { m -> m.instructions().any { it.methodRef()?.name == VPN_HELPER } }
            val patched = entry.instructions()
            val call = patched.indexOfFirst { it.methodRef()?.name == VPN_HELPER }
            val stock = (StockMethods.find(entry) ?: error("$type: no stock method")).instructions()
            val read = stock.first { it.fieldRef()?.let { f -> f.definingClass == state && f.name == eligibility.name } == true } as TwoRegisterInstruction
            val range = patched[call] as RegisterRangeInstruction
            assertTrue(range.registerCount == 1 && range.startRegister == read.registerB, "$type does not pass the VPN state")
            assertTrue(
                patched[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT && patched[call + 1].registerA() == read.registerA,
                "$type does not take the helper's answer in the stock register",
            )
            val equal = patched[call + 3] as FiveRegisterInstruction
            assertTrue(
                patched[call + 2].opcode == Opcode.SGET_OBJECT && patched[call + 3].opcode == Opcode.INVOKE_STATIC &&
                    equal.registerC == read.registerA && equal.registerD == patched[call + 2].registerA(),
                "$type does not compare the answer with Eligible",
            )
        }
        // The status function itself still reads the real eligibility.
        assertTrue(
            classDef(status.definingClass).methods.any { m -> m.instructions().any { it.fieldRef()?.name == eligibility.name && it.fieldRef()?.definingClass == state } },
            "the VPN status no longer uses the real eligibility",
        )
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
