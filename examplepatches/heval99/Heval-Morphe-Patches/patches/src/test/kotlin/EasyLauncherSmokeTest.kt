import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "easy.launcher"
private const val ANALYTICS_SERVICE = "Lcom/eet/core/analytics/AnalyticsService;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val EMPTY_LIST_OWNER = "Ljava/util/Collections;"
private val SEND_METHODS = setOf(
    "logEvent", "logException", "setUserId", "setUserProperties", "setUserProperty",
    "setCustomKey", "dropBreadcrumb", "sendScreenshot",
)
private val KEPT_ANALYTICS_METHODS = setOf("getAppInstanceId", "generateUserId", "isTestLabDevice", "getName")
private val PROMO_CONFIGS = listOf(
    "Lcom/eet/promos/getjar/config/GetJarRemoteConfig\$BannerConfig;",
    "Lcom/eet/promos/getjar/config/GetJarRemoteConfig\$SearchConfig;",
    // 1.10.31 merged the SportsPass banner, icon, tile (and new folder) configs into one entry config.
    "Lcom/eet/promos/sportspass/config/SportsPassRemoteConfig\$SportsPassEntryConfig;",
    "Lcom/eet/promos/sportspass/config/SportsPassRemoteConfig\$SearchConfig;",
)

private val EASYLAUNCHER_PATCHES = setOf(
    "Disable ads",
    "Disable default launcher reminder",
    "Disable promotions",
    "Disable rating prompts",
    "Disable telemetry",
    "Hide sponsored content",
)

class EasyLauncherSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.hasStringStartingWith(prefix: String) = strings().any { it.startsWith(prefix) }

    private fun methodRef(insn: Any?) = (insn as? ReferenceInstruction)?.reference as? MethodReference

    /** The unpatched classes, read straight from the APK's dex files. */
    private fun originalClasses(apk: File): List<ClassDef> = ZipFile(apk).use { zip ->
        zip.entries().toList()
            .filter { Regex("classes\\d*\\.dex").matches(it.name) }
            .flatMap { entry ->
                val bytes = zip.getInputStream(entry).use { it.readBytes() }
                DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.toList()
            }
    }

    @Test
    fun `all Easy Launcher patches apply and mutate the expected bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/easylauncher/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "1.10.37",
            patchNames = EASYLAUNCHER_PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        val diagnostics = "emitted classes=${classes.size}"
        val original = originalClasses(apk).associateBy { it.type }

        fun klass(type: String) = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
        fun allMethods(pkg: String = "") = classes.filter { it.type.startsWith(pkg) }.flatMap { it.methods }
        fun label(method: Method) = "${method.definingClass}.${method.name}(${method.params().joinToString()})"

        // Disable ads: the static (Context)Z gate reading "ads.enabled" + "INSIDE_WALDO".
        val adsGate = allMethods().single {
            it.isStatic() && it.returnType == "Z" && it.params() == listOf("Landroid/content/Context;") &&
                it.strings().containsAll(listOf("ads.enabled", "INSIDE_WALDO"))
        }
        assertForcedBoolean(adsGate, expected = false, label = "ads gate ${label(adsGate)}", diagnostics)

        // GMA/CloudX startup and the UMP consent request return at once.
        val consent = allMethods("Lcom/eet/core/ads/consent/").filter { it.isStatic() && it.returnType == "V" }
        val initSdk = consent.single {
            it.params() == listOf("Landroid/content/Context;") && it.hasStringStartingWith("initializeMobileAdsSdk: ")
        }
        assertReturnsEarlyVoid(initSdk, label = "initializeMobileAdsSdk ${label(initSdk)}", diagnostics)
        val consentUpdate = consent.single {
            it.params() == listOf("Landroid/app/Activity;") && it.hasStringStartingWith("requestConsentInfoUpdate: activity=")
        }
        assertReturnsEarlyVoid(consentUpdate, label = "requestConsentInfoUpdate ${label(consentUpdate)}", diagnostics)

        // App-open ads: loadAd returns; showAd runs only its Function0 (p4) and returns.
        val appOpen = allMethods("Lcom/eet/core/ads/activity/")
        val loadAd = appOpen.single { it.hasStringStartingWith("loadAd: new ad wrapper created for key, ") }
        assertReturnsEarlyVoid(loadAd, label = "app-open loadAd ${label(loadAd)}", diagnostics)
        val showAd = appOpen.single {
            it.params() == listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;", FUNCTION0) &&
                it.hasStringStartingWith("showAd: failed to show ad, ")
        }
        val showInsns = showAd.instructions()
        val invokeCallback = showInsns.firstOrNull()
        val callbackRegister = showAd.implementation!!.registerCount - 1 // p4, the last parameter
        assertTrue(
            invokeCallback is RegisterRangeInstruction && invokeCallback.opcode == Opcode.INVOKE_INTERFACE_RANGE &&
                invokeCallback.startRegister == callbackRegister && invokeCallback.registerCount == 1 &&
                methodRef(invokeCallback)?.definingClass == FUNCTION0 && methodRef(invokeCallback)?.name == "invoke",
            "${label(showAd)} does not invoke its Function0 (v$callbackRegister) first; got ${invokeCallback?.opcode} ${methodRef(invokeCallback)}\n$diagnostics"
        )
        assertTrue(
            showInsns.getOrNull(1)?.opcode == Opcode.RETURN_VOID,
            "${label(showAd)} does not return after the callback; got ${showInsns.getOrNull(1)?.opcode}\n$diagnostics"
        )

        // The native ad cache never replenishes; the ad-free view model's gate is off.
        val replenish = allMethods("Lcom/eet/core/ads/nativead/").single {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.hasStringStartingWith("replenishAds: size=")
        }
        assertReturnsEarlyVoid(replenish, label = "native cache ${label(replenish)}", diagnostics)
        assertForcedBoolean(
            klass("Lcom/eet/core/iap/AdFreeViewModel;").method("isAdsEnabled", emptyList()),
            expected = false, label = "AdFreeViewModel.isAdsEnabled()", diagnostics
        )

        // Disable telemetry: every send method of every AnalyticsService subclass returns at once,
        // and the value getters are byte-for-byte the stock code.
        val services = classes.filter { it.superclass == ANALYTICS_SERVICE }
        assertTrue(services.size >= 3, "only ${services.size} AnalyticsService subclasses\n$diagnostics")
        val sends = services.flatMap { cls ->
            cls.methods.filter { it.name in SEND_METHODS && it.returnType == "V" && it.implementation != null }
        }
        assertTrue(sends.count { it.name == "logEvent" } >= 3, "fewer than 3 concrete logEvent methods\n$diagnostics")
        sends.forEach { assertReturnsEarlyVoid(it, label = label(it), diagnostics) }
        for (cls in services) {
            val stock = original[cls.type] ?: error("${cls.type} not in the stock APK")
            for (method in cls.methods.filter { it.name in KEPT_ANALYTICS_METHODS }) {
                val before = stock.methods.single { it.name == method.name && it.params() == method.params() }
                assertTrue(
                    before.instructions().map { it.opcode } == method.instructions().map { it.opcode },
                    "${label(method)} changed; it must stay untouched\n$diagnostics"
                )
            }
        }

        // Amplitude was removed from the app in 1.10.29, so there is no client to initialise.

        // Rudderstack: the write key's length is overwritten with 0 before the "key empty" guard.
        val rudderInit = klass("Lcom/eet/service/rudderstack/analytics/RudderstackAnalyticsService;").methods.single {
            it.name == "<init>" && it.hasStringStartingWith("init: failed to initialize Rudderstack")
        }
        val rudderInsns = rudderInit.instructions()
        val lengthCall = rudderInsns.indexOfFirst {
            methodRef(it)?.definingClass == "Ljava/lang/String;" && methodRef(it)?.name == "length"
        }
        val lengthResult = rudderInsns.getOrNull(lengthCall + 1) as? OneRegisterInstruction
        val zeroed = rudderInsns.getOrNull(lengthCall + 2)
        assertTrue(
            lengthCall >= 0 && lengthResult != null && zeroed is NarrowLiteralInstruction &&
                zeroed.opcode == Opcode.CONST_4 && zeroed.narrowLiteral == 0 &&
                (zeroed as OneRegisterInstruction).registerA == lengthResult.registerA,
            "Rudderstack <init> does not zero the write key length; got ${zeroed?.opcode}\n$diagnostics"
        )
        assertTrue(
            rudderInsns.getOrNull(lengthCall + 3)?.opcode in setOf(Opcode.IF_LEZ, Opcode.IF_EQZ),
            "Rudderstack <init> key guard moved; got ${rudderInsns.getOrNull(lengthCall + 3)?.opcode}\n$diagnostics"
        )

        // Singular: both init overloads report failure.
        val singularInits = klass("Lcom/singular/sdk/Singular;").methods.filter {
            it.name == "init" && it.returnType == "Z" && it.implementation != null
        }
        assertTrue(singularInits.size == 2, "expected 2 Singular.init overloads, found ${singularInits.size}\n$diagnostics")
        singularInits.forEach { assertForcedBoolean(it, expected = false, label = label(it), diagnostics) }

        // Braze: initialize returns Unit.INSTANCE without enqueuing its init worker.
        // The Continuation parameter is R8-renamed since 1.10.31, so match the method by name and arity.
        val brazeInit = klass("Lcom/eet/service/braze/push/BrazePushService;").methods.single {
            it.name == "initialize" && it.parameterTypes.size == 2 && it.parameterTypes[0] == "Landroid/content/Context;"
        }
        // kotlin.Unit is R8-renamed since 1.10.31: it is the class whose toString returns "kotlin.Unit".
        val unitType = classes.single { cls ->
            cls.methods.any { it.name == "toString" && it.parameterTypes.isEmpty() && "kotlin.Unit" in it.strings() }
        }.type
        val unitField = (brazeInit.instructions().firstOrNull() as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            brazeInit.instructions().firstOrNull()?.opcode == Opcode.SGET_OBJECT &&
                unitField?.definingClass == unitType && unitField.type == unitType,
            "BrazePushService.initialize does not load kotlin.Unit ($unitType) first; got $unitField\n$diagnostics"
        )
        assertTrue(
            brazeInit.instructions().getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "BrazePushService.initialize does not return Unit at once\n$diagnostics"
        )

        // Firebase: setCrashCollectionEnabled always passes false (p1 is the last register).
        val setCrash = klass("Lcom/eet/core/analytics/service/firebase/FirebaseAnalyticsService;")
            .method("setCrashCollectionEnabled", listOf("Z"))
        val forcedArg = setCrash.instructions().firstOrNull()
        assertTrue(
            forcedArg is NarrowLiteralInstruction && forcedArg.opcode == Opcode.CONST_4 && forcedArg.narrowLiteral == 0 &&
                (forcedArg as OneRegisterInstruction).registerA == setCrash.implementation!!.registerCount - 1,
            "FirebaseAnalyticsService.setCrashCollectionEnabled does not force p1 = false; got ${forcedArg?.opcode}\n$diagnostics"
        )

        // Disable rating prompts.
        val reviewOnResume = allMethods().single {
            it.name == "onResume" && it.returnType == "V" && "app_launch_count_for_review" in it.strings() &&
                it.hasStringStartingWith("getDaysSinceInstall")
        }
        assertReturnsEarlyVoid(reviewOnResume, label = "review observer ${label(reviewOnResume)}", diagnostics)
        for (prefix in listOf("isUserPrimedForReview -> true", "shouldRequestAppReview -> true")) {
            val check = allMethods().single {
                it.returnType == "Z" && it.parameterTypes.isEmpty() && it.hasStringStartingWith(prefix)
            }
            assertForcedBoolean(check, expected = false, label = "\"$prefix\" ${label(check)}", diagnostics)
        }

        // Disable promotions.
        for (type in PROMO_CONFIGS) {
            val getters = klass(type).methods.filter {
                it.name in setOf("getEnabled", "getActionCardEnabled", "getSuggestEnabled") && it.returnType == "Z"
            }
            assertTrue(getters.isNotEmpty(), "$type has no enabled getter\n$diagnostics")
            getters.forEach { assertForcedBoolean(it, expected = false, label = label(it), diagnostics) }
        }
        assertForcedBoolean(
            klass("Lcom/eet/feature/cpa/action/CpaOffersActionCardProvider;")
                .method("isEnabled", listOf("Landroid/content/Context;")),
            expected = false, label = "CpaOffersActionCardProvider.isEnabled(Context)", diagnostics
        )
        assertReturnsEarlyVoid(
            klass("Leasy/launcher/ime/promo/ImePromoHandler;").methods.single { it.name == "pitchIme" },
            label = "ImePromoHandler.pitchIme", diagnostics
        )

        // Disable default launcher reminder: right after the role-held check (the helper method
        // whose RoleManager implementation calls isRoleHeld) the result is forced to 1.
        val roleHeldChecks = classes.flatMap { cls ->
            cls.methods.filter { method ->
                method.returnType == "Z" && method.parameterTypes.isEmpty() && method.instructions().any {
                    methodRef(it)?.definingClass == "Landroid/app/role/RoleManager;" && methodRef(it)?.name == "isRoleHeld"
                }
            }.flatMap { listOfNotNull(cls.type to it.name, cls.superclass?.let { sup -> sup to it.name }) }
        }.toSet()
        val work = klass("Leasy/launcher/role/HomeRoleReminderWorker;").methods.single {
            it.returnType == "Ljava/lang/Object;" && it.hasStringStartingWith("doWork: Home role is already held")
        }
        val workInsns = work.instructions()
        val heldCall = workInsns.indices.single { index ->
            val ref = methodRef(workInsns[index])
            ref != null && ref.returnType == "Z" && ref.parameterTypes.isEmpty() && (ref.definingClass to ref.name) in roleHeldChecks
        }
        val heldResult = workInsns[heldCall + 1] as OneRegisterInstruction
        val forcedHeld = workInsns.getOrNull(heldCall + 2)
        assertTrue(
            forcedHeld is NarrowLiteralInstruction && forcedHeld.opcode == Opcode.CONST_4 && forcedHeld.narrowLiteral == 1 &&
                (forcedHeld as OneRegisterInstruction).registerA == heldResult.registerA,
            "HomeRoleReminderWorker does not force the role-held result to true; got ${forcedHeld?.opcode}\n$diagnostics"
        )

        // Hide sponsored content: all sources return an empty list. The Shopping stores and categories come from
        // the two R8-renamed loaders that call the kept TilesApi.
        val model = "Lcom/eet/core/search/data/model/"
        fun tileLoader(apiMethod: String) = allMethods("Lcom/eet/promos/shopping/").single { method ->
            method.instructions().any {
                methodRef(it)?.definingClass == "Lcom/eet/promos/shopping/data/TilesApi;" && methodRef(it)?.name == apiMethod
            }
        }
        for ((method, name) in listOf(
            klass("${model}SponsoredLinksResponse;").method("getData", emptyList()) to "SponsoredLinksResponse.getData",
            klass("${model}SponsoredSites;").method("getSponsoredSites", emptyList()) to "SponsoredSites.getSponsoredSites",
            klass("${model}SponsoredPostsResponse;").method("getArticles", emptyList()) to "SponsoredPostsResponse.getArticles",
            klass("Lcom/eet/feature/search2/suggest/SponsoredLinkSuggestionProvider;").methods.single {
                it.name == "getSuggestions" && it.parameterTypes.size == 4 && it.implementation != null
            } to "SponsoredLinkSuggestionProvider.getSuggestions",
            tileLoader("getTiles") to "TilesRepository.getTiles",
            tileLoader("getCategories") to "TilesRepository.getCategories",
        )) {
            assertReturnsMethodCall(method, EMPTY_LIST_OWNER, "emptyList", label = name, diagnostics)
        }

        // The Shopping card in search is off.
        assertForcedBoolean(
            klass("Lcom/eet/promos/shopping/search/ShoppingActionCardProvider;")
                .method("isEnabled", listOf("Landroid/content/Context;")),
            expected = false, label = "ShoppingActionCardProvider.isEnabled(Context)", diagnostics
        )

        // The feature list behind the search suggestions skips the feature "shopping", right after the
        // null check of the id, and is the stock code otherwise.
        val featureList = allMethods().single { "feature_query_matcher" in it.strings() }
        val featureInsns = featureList.instructions()
        fun string(index: Int) = ((featureInsns[index] as? ReferenceInstruction)?.reference as? StringReference)?.string
        fun register(index: Int) = (featureInsns[index] as OneRegisterInstruction).registerA
        val check = featureInsns.indices.single { string(it) == "shopping" }
        val featureId = featureInsns.indices.first { string(it) == "feature_id" }
        assertEquals(featureId + 4, check, "the feature check does not follow the id's null check\n$diagnostics")
        assertEquals(
            listOf(
                Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, featureInsns[check].opcode, Opcode.INVOKE_VIRTUAL,
                Opcode.MOVE_RESULT, Opcode.IF_NEZ,
            ),
            featureInsns.subList(check - 2, check + 4).map { it.opcode }, "feature check\n$diagnostics"
        )
        val scratch = register(check)
        val idRegister = register(check - 2)
        val equalsCall = featureInsns[check + 1] as FiveRegisterInstruction
        assertEquals("Ljava/lang/String;->equals", methodRef(equalsCall)?.let { "${it.definingClass}->${it.name}" }, "feature check call")
        assertEquals(listOf(2, scratch, idRegister), listOf(equalsCall.registerCount, equalsCall.registerC, equalsCall.registerD), "feature check arguments")
        assertEquals(listOf(idRegister, scratch, scratch), listOf(register(check - 1), register(check + 2), register(check + 3)), "feature check registers")
        // It jumps to the loop's hasNext call.
        val offsets = featureInsns.runningFold(0) { offset, insn -> offset + insn.codeUnits }
        val nextFeature = offsets.indexOf(offsets[check + 3] + (featureInsns[check + 3] as OffsetInstruction).codeOffset)
        assertTrue(
            nextFeature in 0 until featureId && methodRef(featureInsns[nextFeature])?.name == "hasNext",
            "a skipped feature does not continue with the next one; got ${methodRef(featureInsns[nextFeature])}\n$diagnostics"
        )
        // The scratch register holds nothing the stock code still needs: it is written first on the way on, and
        // on the way back nothing reads it before the id's key overwrites it, nor is it the returned list.
        assertTrue(string(check + 4) != null && register(check + 4) == scratch, "v$scratch is live behind the feature check\n$diagnostics")
        assertEquals(scratch, register(featureId), "v$scratch is not overwritten by the next feature\n$diagnostics")
        val loopHead = featureInsns.subList(nextFeature, featureId).flatMap { insn ->
            when (insn) {
                is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE).take(insn.registerCount)
                is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                is TwoRegisterInstruction -> listOf(insn.registerA, insn.registerB)
                is OneRegisterInstruction -> listOf(insn.registerA)
                else -> emptyList()
            }
        }
        assertTrue(scratch !in loopHead, "v$scratch is used in the loop head $loopHead\n$diagnostics")
        val returned = featureInsns.filter { it.opcode == Opcode.RETURN_OBJECT }.map { (it as OneRegisterInstruction).registerA }
        assertTrue(returned.isNotEmpty() && scratch !in returned, "v$scratch is returned\n$diagnostics")
        val stockList = original.getValue(featureList.definingClass).methods
            .single { it.name == featureList.name && it.params() == featureList.params() && it.returnType == featureList.returnType }
        // The width of a string index or a jump depends on the rest of the dex, not on the patch.
        fun Instruction.plainOpcode() = when (opcode) {
            Opcode.CONST_STRING_JUMBO -> Opcode.CONST_STRING
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> opcode
        }
        assertEquals(
            stockList.instructions().map { it.plainOpcode() },
            (featureInsns.take(check) + featureInsns.drop(check + 4)).map { it.plainOpcode() }, "feature list besides the check"
        )

        // Disable telemetry (manifest): the collection switches are set on <application>.
        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("firebase_analytics_collection_deactivated") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml with the telemetry meta-data under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        val application = manifest.children("application").single()
        val metaData = application.children("meta-data")
            .filter { it.parentNode == application }
            .groupBy({ it.getAttribute("android:name") }, { it.getAttribute("android:value") })
        for ((name, value) in mapOf(
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_analytics_collection_deactivated" to "true",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_deferred_deep_link_enabled" to "false",
            "com.facebook.sdk.AutoInitEnabled" to "false",
            "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
            // Not ours: FCM's installation ID switch keeps its stock value.
            "firebase_messaging_installation_id_enabled" to "true",
        )) {
            check(metaData[name] == listOf(value)) { "meta-data $name is ${metaData[name]}, expected [$value]" }
        }

        // "shopping" is the feature id of the Shopping page, and of nothing else.
        val shoppingFeatures = application.children("activity").filter { activity ->
            activity.children("meta-data").any {
                it.getAttribute("android:name") == "feature_id" && it.getAttribute("android:value") == "shopping"
            }
        }.map { it.getAttribute("android:name") }
        assertEquals(listOf("com.eet.promos.shopping.ShoppingActivityLauncher"), shoppingFeatures, "activities with the feature id shopping")

        // Push must keep working: the app's MESSAGING_EVENT service is the stock code.
        val messagingServices = application.children("service").filter { service ->
            service.children("action").any { it.getAttribute("android:name") == "com.google.firebase.MESSAGING_EVENT" }
        }.map { "L" + it.getAttribute("android:name").replace('.', '/') + ";" }
        val appService = messagingServices.singleOrNull { it != "Lcom/google/firebase/messaging/FirebaseMessagingService;" }
            ?: error("no single app MESSAGING_EVENT service in $messagingServices")
        val stockService = original[appService] ?: error("$appService not in the stock APK")
        for (method in klass(appService).methods) {
            val before = stockService.methods.single { it.name == method.name && it.params() == method.params() }
            assertTrue(
                before.instructions().map { it.opcode } == method.instructions().map { it.opcode },
                "$appService.${method.name} changed; push handling must stay untouched\n$diagnostics"
            )
        }
    }
}
