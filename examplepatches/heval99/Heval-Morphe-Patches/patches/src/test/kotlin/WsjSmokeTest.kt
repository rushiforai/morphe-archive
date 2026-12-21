import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "wsj.reader_sp"
private const val ADS = "Lcom/dowjones/advertisement/"
private const val SECTION_STRATEGY = "${ADS}SectionAdPlacementStrategyContract;"
private const val VIDEO_ADS_HANDLER = "Lcom/dowjones/video/VideoPlayerAdsHandler;"
private const val MEDIA_ITEM_BUILDER = "Landroidx/media3/common/MediaItem\$Builder;"
private const val GMA = "Lcom/google/android/gms/ads/"

class WsjSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

    // The value register is overwritten with Unit.INSTANCE right before the call.
    private fun assertUnitBefore(instructions: List<Instruction>, index: Int, register: Int, label: String) {
        val previous = instructions.getOrNull(index - 1)
        val field = (previous as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            previous?.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Lkotlin/Unit;" &&
                field.name == "INSTANCE" && (previous as OneRegisterInstruction).registerA == register,
            "$label: the value v$register is not set to Unit.INSTANCE first; previous is ${previous?.opcode} $field"
        )
    }

    // Opcode, registers, literal and reference of each instruction: equal lists mean identical code.
    private fun Method.code(): List<String> = instructions().map { insn ->
        buildString {
            append(insn.opcode)
            if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
            if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
            if (insn is FiveRegisterInstruction) {
                append(" regs=").append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount))
            }
            if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
            if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
        }
    }

    private fun Method.stock(): Method = StockMethods.find(this) ?: error("stock $definingClass->$name not found")

    @Test
    fun `Disable ads removes every ad slot and video pre-rolls, Disable telemetry declines every analytics reporter, and the nag, rating, prediction market and incognito patches change their targets`() {
        val root = repoRoot()
        val apk = File(root, "apks/wsj/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "15.15.0.46456",
            patchNames = setOf(
                "Disable ads", "Disable telemetry", "Disable nags", "Disable rating prompts",
                "Hide prediction markets", "Incognito reading",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        fun cls(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // 1. Every SectionAdPlacementStrategyContract implementation returns Collections.emptyList()
        // from getAdSlotConfigList([sectionId,] cardCount, isSingleModule, placementModel).
        val sectionStrategies = classes.filter { SECTION_STRATEGY in it.interfaces }
        check(sectionStrategies.isNotEmpty()) { "no $SECTION_STRATEGY implementation" }
        for (strategy in sectionStrategies) {
            val slots = strategy.methods.filter {
                it.implementation != null && it.returnType == "Ljava/util/List;" &&
                    it.params().takeLast(3) == listOf("I", "Z", "${ADS}data/model/SectionAdPlacementModel;")
            }
            check(slots.size == 1) { "${strategy.type}: expected one ad-slots method, found ${slots.size}" }
            assertReturnsMethodCall(
                slots.single(),
                targetClass = "Ljava/util/Collections;",
                targetName = "emptyList",
                label = "${strategy.type} ad slots",
            )
        }

        // 2. ArticleAdPlacementStrategy.shouldInsertAd(index, widthSizeClass) answers false.
        val shouldInsertAd = cls("${ADS}util/ArticleAdPlacementStrategy;").methods.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" &&
                it.params() == listOf("I", "I") && it.implementation != null
        }
        check(shouldInsertAd.size == 1) { "expected one ArticleAdPlacementStrategy (II)Z, found ${shouldInsertAd.size}" }
        assertForcedBoolean(shouldInsertAd.single(), expected = false, label = "ArticleAdPlacementStrategy.shouldInsertAd")

        // 3. AdManagerAdViewStore publishes only Unit: every MutableStateFlow(initial) and every
        // setValue(value) gets Unit.INSTANCE in the value register right before the call.
        var created = 0
        var set = 0
        for (method in cls("${ADS}uac/AdManagerAdViewStore;").methods) {
            val instructions = method.instructions()
            instructions.forEachIndexed { index, instruction ->
                val ref = instruction.methodRef() ?: return@forEachIndexed
                val registers = (instruction as? FiveRegisterInstruction)?.let {
                    listOf(it.registerC, it.registerD, it.registerE).take(it.registerCount)
                } ?: return@forEachIndexed
                if (ref.definingClass == "Lkotlinx/coroutines/flow/StateFlowKt;" && ref.name == "MutableStateFlow") {
                    assertUnitBefore(instructions, index, registers[0], "AdManagerAdViewStore.${method.name} MutableStateFlow")
                    created++
                } else if (ref.definingClass == "Lkotlinx/coroutines/flow/MutableStateFlow;" && ref.name == "setValue") {
                    assertUnitBefore(instructions, index, registers[1], "AdManagerAdViewStore.${method.name} setValue")
                    set++
                }
            }
        }
        assertTrue(created >= 1, "AdManagerAdViewStore creates no ad flow")
        // removeEntry (failure / dispose reset) and storeView (a loaded ad).
        assertTrue(set >= 2, "AdManagerAdViewStore sets $set ad flows, expected removeEntry and storeView")

        // 4. AdPaddingDefaults' vertical padding (its only float getter) is 0.
        val padding = cls("${ADS}ui/component/AdPaddingDefaults;").methods.filter {
            it.returnType == "F" && it.parameterTypes.isEmpty() && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        check(padding.size == 1) { "expected one AdPaddingDefaults float getter, found ${padding.size}" }
        assertReturnsInt(padding.single(), expected = 0, label = "AdPaddingDefaults vertical padding")

        // 5. The "ADVERTISEMENT" caption: UACModule keeps its own empty ad title lambda because
        // every static setter of the field its Function3 getter reads returns at once.
        val function3 = "Lkotlin/jvm/functions/Function3;"
        val uacModule = cls("${ADS}di/UACModule;")
        val titleGetter = uacModule.methods.filter {
            it.returnType == function3 && it.parameterTypes.isEmpty() && it.implementation != null
        }
        check(titleGetter.size == 1) { "expected one UACModule Function3 getter, found ${titleGetter.size}" }
        val titleField = titleGetter.single().instructions()
            .first { it.opcode == Opcode.SGET_OBJECT }
            .let { (it as ReferenceInstruction).reference as FieldReference }
        fun Method.writesTitle() = instructions().any {
            it.opcode == Opcode.SPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { ref ->
                ref.definingClass == titleField.definingClass && ref.name == titleField.name
            }
        }
        val titleSetters = uacModule.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.params() == listOf(function3) &&
                it.implementation != null && it.writesTitle()
        }
        check(titleSetters.isNotEmpty()) { "no static UACModule (Function3)V setter writes ${titleField.name}" }
        titleSetters.forEach { assertReturnsEarlyVoid(it, label = "UACModule.${it.name} (ad title setter)") }
        // The empty default is still installed by the static initializer.
        assertTrue(uacModule.method("<clinit>").writesTitle(), "UACModule.<clinit> no longer sets its default ad title")

        // 6. Remote feature flags.
        val flags = cls("${ADS}config/UACFeatureFlagRepository;")
        for (name in listOf("getAreNativeAdsInSectionsEnabled", "getAreNativeAdsInArticlesEnabled", "isOzoneSDKEnabled")) {
            assertForcedBoolean(flags.method(name, emptyList()), expected = false, label = "UACFeatureFlagRepository.$name")
        }

        // 7. Google Mobile Ads never starts, and no MobileAds static can throw (rule 9).
        assertReturnsEarlyVoid(cls("${ADS}util/DJMobileAds;").method("initialize", emptyList()), label = "DJMobileAds.initialize")
        assertMobileAdsStaticsNeutralised(cls("${GMA}MobileAds;"), required = GMA_THROWING_STATICS + "registerWebView")

        val adRequest = "${GMA}AdRequest;"
        val amRequest = "${GMA}admanager/AdManagerAdRequest;"
        val gmaLoads = listOf(
            Triple("BaseAdView", "loadAd", listOf(adRequest)),
            // What DJAdViewModel.buildAdManagerAdView calls; it does not delegate to super.
            Triple("admanager/AdManagerAdView", "loadAd", listOf(amRequest)),
            Triple("AdLoader", "loadAd", listOf(adRequest)),
            Triple("AdLoader", "loadAd", listOf(amRequest)),
            Triple("AdLoader", "loadAds", listOf(adRequest, "I")),
        )
        for ((relative, name, parameters) in gmaLoads) {
            assertReturnsEarlyVoid(
                cls("$GMA$relative;").method(name, parameters),
                label = "$relative.$name(${parameters.joinToString()})",
            )
        }

        // 8. Video pre-rolls: every VideoPlayerAdsHandler returns CompletableDeferred(null) for
        // the ad tag and a null ImaAdsLoader.
        val handlers = classes.filter { VIDEO_ADS_HANDLER in it.interfaces }
        check(handlers.isNotEmpty()) { "no $VIDEO_ADS_HANDLER implementation" }
        var adTags = 0
        var loaders = 0
        for (handler in handlers) {
            handler.methods.filter { it.implementation != null }.forEach { method ->
                val insns = method.instructions()
                val nullConst = (insns.getOrNull(0) as? NarrowLiteralInstruction)
                    ?.takeIf { it.opcode == Opcode.CONST_4 && it.narrowLiteral == 0 }
                if (method.returnType == "Lkotlinx/coroutines/Deferred;" &&
                    method.params() == listOf("Lcom/dowjones/query/fragment/VideoData;", "Z", "Z")
                ) {
                    val call = insns.getOrNull(1)?.methodRef()
                    assertTrue(
                        nullConst != null && call?.definingClass == "Lkotlinx/coroutines/CompletableDeferredKt;" &&
                            call.name == "CompletableDeferred" && insns.getOrNull(3)?.opcode == Opcode.RETURN_OBJECT,
                        "${handler.type}.${method.name} does not return CompletableDeferred(null); starts ${insns.take(4).map { it.opcode }}"
                    )
                    adTags++
                }
                if (method.returnType == "Landroidx/media3/exoplayer/ima/ImaAdsLoader;" &&
                    method.params() == listOf("Ljava/lang/String;", "Landroidx/media3/common/Player;", "Landroid/net/Uri;")
                ) {
                    assertTrue(
                        nullConst != null && insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
                        "${handler.type}.${method.name} does not return null; starts ${insns.take(2).map { it.opcode }}"
                    )
                    loaders++
                }
            }
        }
        assertTrue(adTags >= 1 && loaders >= 1, "video ads handler hooks missing ($adTags ad tag, $loaders loader)")

        // media3's MediaItem.Builder ignores every ad configuration / ad tag setter.
        val setters = cls(MEDIA_ITEM_BUILDER).methods.filter {
            (it.name == "setAdsConfiguration" || it.name == "setAdTagUri") && it.implementation != null
        }
        assertTrue(setters.any { it.name == "setAdsConfiguration" }, "MediaItem.Builder has no setAdsConfiguration")
        setters.forEach { setter ->
            assertTrue(
                setter.instructions().firstOrNull()?.opcode == Opcode.RETURN_OBJECT,
                "MediaItem.Builder.${setter.name}(${setter.params().joinToString()}) does not return this at once"
            )
        }

        // 9. Live coverage: LiveCoveragePlacementStrategy.shouldInsertAdBeforeCard (its only (I)Z)
        // answers false.
        val liveCoverageGate = cls("${ADS}util/LiveCoveragePlacementStrategy;").methods.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" &&
                it.params() == listOf("I") && it.implementation != null
        }
        check(liveCoverageGate.size == 1) { "expected one LiveCoveragePlacementStrategy (I)Z, found ${liveCoverageGate.size}" }
        assertForcedBoolean(liveCoverageGate.single(), expected = false, label = "LiveCoveragePlacementStrategy.shouldInsertAdBeforeCard")

        // 10. Discover feed: every store to DiscoverScreenViewModel's ad frequency (its only int
        // field) stores 0 (const/4 vA, 0x0 right before the iput), so the feed builder adds no ad page.
        val discover = cls("Lcom/dowjones/section/ui/DiscoverScreenViewModel;")
        val frequency = discover.fields.single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" }
        var frequencyStores = 0
        for (method in discover.methods) {
            val instructions = method.instructions()
            instructions.forEachIndexed { index, instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (instruction.opcode != Opcode.IPUT || ref?.definingClass != discover.type || ref.name != frequency.name) {
                    return@forEachIndexed
                }
                val register = (instruction as TwoRegisterInstruction).registerA
                val previous = instructions.getOrNull(index - 1)
                assertTrue(
                    previous?.opcode == Opcode.CONST_4 && (previous as OneRegisterInstruction).registerA == register &&
                        (previous as NarrowLiteralInstruction).narrowLiteral == 0,
                    "DiscoverScreenViewModel.${method.name}: the ad frequency v$register is not set to 0 first; previous is ${previous?.opcode}"
                )
                frequencyStores++
            }
        }
        assertTrue(frequencyStores >= 1, "nothing in DiscoverScreenViewModel stores the ad frequency")
        // The consumer is untouched: the feed builder (buildFeed since 15.15) still reads the frequency
        // and is the only place that creates the DiscoverFeedItem.Ad pages.
        val adCreators = discover.methods.filter { method ->
            method.instructions().any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    (it as ReferenceInstruction).reference.toString() == "Lcom/dowjones/section/data/DiscoverFeedItem\$Ad;"
            }
        }
        assertTrue(adCreators.isNotEmpty(), "no DiscoverScreenViewModel method builds Ad pages")
        adCreators.forEach { method ->
            assertTrue(
                method.instructions().any {
                    val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
                    it.opcode == Opcode.IGET && ref?.definingClass == discover.type && ref.name == frequency.name
                },
                "DiscoverScreenViewModel.${method.name} builds Ad pages without reading the ad frequency"
            )
        }

        // 11. Disable telemetry: every analytics/crash reporter's consent entry initialize(Z) first sets its
        // granted parameter (p1, the last register) to false; the rest of the body is the stock code.
        val reporters = listOf(
            "Lcom/dowjones/analytics/reporters/AdobeAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/AppsFlyerAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/ComscoreAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/HeartbeatReporter;",
            "Lcom/dowjones/analytics/reporters/ParselyAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/PermutiveAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/PermutiveVideoAnalyticsReporter;",
            "Lcom/dowjones/analytics/mediator/PermutiveAaidAliasProvider;",
            "Lcom/dowjones/analytics/reporters/SnowplowAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/firebase/FirebaseAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/firebase/FirebaseCrashlyticsReporter;",
            "Lcom/dowjones/analytics/reporters/firebase/FirebasePerformanceAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/firebase/FirebaseIndexingAnalyticsReporter;",
        )
        for (type in reporters) {
            val initialize = cls(type).method("initialize", listOf("Z"))
            val label = "$type.initialize(Z)"
            val granted = initialize.implementation!!.registerCount - 1
            val first = initialize.instructions().first()
            assertTrue(
                first.opcode == Opcode.CONST_4 && (first as NarrowLiteralInstruction).narrowLiteral == 0 &&
                    (first as OneRegisterInstruction).registerA == granted,
                "$label does not set its granted parameter v$granted to false first; first is ${first.opcode}"
            )
            assertEquals(initialize.stock().code(), initialize.code().drop(1), "$label: the stock body behind the forced parameter changed")
        }

        // The consent components, and therefore the consent value they store (updateConsentValue), stay
        // stock, and so do the non-telemetry consent receivers (push, comments, paywall, feature flags,
        // in-app messages).
        val components = classes.filter { it.type.startsWith("Lcom/dowjones/consent/component/") && it.type.endsWith("Component;") }
        assertTrue(components.size >= 18, "expected the consent components, found ${components.size}")
        for (component in components) {
            component.methods.filter { it.name == "handleConsent" }.forEach {
                assertEquals(it.stock().code(), it.code(), "${component.type}.handleConsent changed")
            }
        }
        for (type in listOf(
            "Lcom/dowjones/pushnotification/PushNotificationAnalyticsConsent;",
            "Lcom/dowjones/pushnotification/InAppNotificationConsent;",
            "Lcom/dowjones/comment/OpenWebCommentService;",
            "Lcom/dowjones/paywall/piano/repository/DjPianoRepository;",
            "Lcom/dowjones/analytics/reporters/PianoAnalyticsReporter;",
            "Lcom/dowjones/analytics/reporters/StatsigReporter;",
            "Lcom/dowjones/analytics/reporters/BrazeAnalyticsReporter;",
            "Lcom/dowjones/contentcards/braze/BrazeContentCardsRepository;",
        )) {
            val initialize = cls(type).method("initialize", listOf("Z"))
            assertEquals(initialize.stock().code(), initialize.code(), "$type.initialize(Z) changed")
        }

        // 12. Firebase Analytics, Crashlytics, Sessions and Performance read their manifest switches as off.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = true)

        // Hide prediction markets: the Polymarket flag getter answers false, stock body kept behind it.
        val polymarket = cls("Lcom/dowjones/storycard/models/StoryCardsFeatureFlags;")
            .method("isPolymarketTopStoriesEnabled", emptyList())
        assertForcedBoolean(polymarket, expected = false, label = "StoryCardsFeatureFlags.isPolymarketTopStoriesEnabled")
        assertEquals(polymarket.stock().code(), polymarket.code().drop(2), "isPolymarketTopStoriesEnabled: stock body changed")

        // Disable rating prompts: Airship's rate-app action rejects every situation.
        val rateApp = cls("Lcom/urbanairship/actions/RateAppAction;")
            .method("acceptsArguments", listOf("Lcom/urbanairship/actions/ActionArguments;"))
        assertForcedBoolean(rateApp, expected = false, label = "RateAppAction.acceptsArguments")
        assertEquals(rateApp.stock().code(), rateApp.code().drop(2), "RateAppAction.acceptsArguments: stock body changed")

        // Disable nags 1: the app's Braze listener (found the way the patch finds it) answers DISCARD.
        val brazeListener = "Lcom/braze/ui/inappmessage/listeners/IInAppMessageManagerListener;"
        val operation = "Lcom/braze/ui/inappmessage/InAppMessageOperation;"
        val brazeHooks = classes.filter { it.type.startsWith("Lcom/dowjones/") && brazeListener in it.interfaces }
            .flatMap { c -> c.methods.filter { it.name == "beforeInAppMessageDisplayed" && it.implementation != null } }
        assertTrue(brazeHooks.isNotEmpty(), "no app Braze in-app message listener found")
        brazeHooks.forEach { m ->
            val code = m.instructions()
            val sget = code[0]
            assertEquals(Opcode.SGET_OBJECT, sget.opcode, "${m.definingClass}: first instruction is not sget-object")
            assertEquals("$operation->DISCARD:$operation", ReferenceUtil.getReferenceString((sget as ReferenceInstruction).reference))
            assertEquals(Opcode.RETURN_OBJECT, code[1].opcode, "${m.definingClass}: DISCARD is not returned at once")
            assertEquals((sget as OneRegisterInstruction).registerA, (code[1] as OneRegisterInstruction).registerA,
                "${m.definingClass}: returns a different register than DISCARD")
            assertEquals(m.stock().code(), m.code().drop(2), "${m.definingClass}: stock body changed")
        }

        // Disable nags 2: the CandyBar accessor returns before it publishes anything.
        val candyBar = cls("Lcom/dowjones/candybar/CandyBarManager;").methods.single { it.name == "access\$showCandyBar" }
        assertReturnsEarlyVoid(candyBar, "CandyBarManager.access\$showCandyBar")
        assertEquals(candyBar.stock().code(), candyBar.code().drop(1), "access\$showCandyBar: stock body changed")

        // Disable nags 3: the welcome pop-up and every tip are seen, the tour is off.
        val tooltip = cls("Lcom/dowjones/android/tooltip/WsjTooltipStrategy;")
        for ((name, value) in listOf(
            "isWelcomeDialogSeen" to true, "isTooltipFlowSeen" to true, "isTooltipSeen" to true,
            "isTooltipFlowEnabled" to false, "needsToShow" to false,
        )) {
            val m = tooltip.methods.single { it.name == name && it.returnType == "Z" }
            assertForcedBoolean(m, expected = value, label = "WsjTooltipStrategy.$name")
            assertEquals(m.stock().code(), m.code().drop(2), "WsjTooltipStrategy.$name: stock body changed")
        }

        // Incognito reading: the Cxense ID (p3) is cleared on entry; the URL (p1) and channel (p2) and
        // the rest of the body are stock, so presentIfNotNull leaves the ID out of the query.
        val recommendations = cls("Lcom/dowjones/network/DJGraphQLClient;").method(
            "getThenFetchRecommendationsAsFlow",
            listOf("Ljava/lang/String;", "Lcom/dowjones/schema/type/CxenseChannelInput;", "Ljava/lang/String;"),
        )
        val clear = recommendations.instructions()[0]
        val p3 = recommendations.implementation!!.registerCount - 1
        assertTrue(clear is NarrowLiteralInstruction && clear.narrowLiteral == 0 &&
            clear.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16), "Cxense ID is not cleared with a zero constant: ${clear.opcode}")
        assertEquals(p3, (clear as OneRegisterInstruction).registerA, "the cleared register is not p3 (cxenseId)")
        assertEquals(recommendations.stock().code(), recommendations.code().drop(1), "recommendations query: stock body changed")
    }
}
