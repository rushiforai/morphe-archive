// Zalo Video ad-fetch & Zinstant ad-route fingerprints adapted from Nezumi-2711/morphe-patches (GPL-3.0).
package io.github.segfawlt.zalo.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO

private const val ADS_RECEIVER_CLASS = "Lcom/zing/zalo/ads/manager/AdsTrackingReceiver;"
private const val ADS_CONTAINER_CLASS =
    "Lcom/zing/zalo/shortvideo/ui/component/rv/item/AdsContainer;"
private const val ADS_NATIVE_CONTAINER_CLASS =
    "Lcom/zing/zalo/shortvideo/ui/component/rv/item/AdsNativeContainer;"
private const val SHORT_VIDEO_CONTENT_CLASS =
    "Lcom/zing/zalo/shortvideo/domain/entity/content/Content;"
private const val ADS_NATIVE_INFO_CLASS =
    "Lcom/zing/zalo/shortvideo/domain/entity/ads/AdsNativeData\$AdsNativeInfo;"
private const val ZINSTANT_ADS_CLASS =
    "Lcom/zing/zalo/social/presentation/timeline/components/ads/FeedItemZInstantAds;"

// 1. Central analytics dispatcher class (Lv9w; in 26.11.02 / Lvzv; in 26.11.01).
private val analyticsClassFingerprint = Fingerprint(
    filters = listOf(string("session_open_source")),
)

// 2. Feed ad pixel tracker class (Lks1; in 26.11.02 / Lbq1; in 26.11.01).
private val feedAdTrackerClassFingerprint = Fingerprint(
    filters = listOf(string("home reload screen=")),
)

// 4. Messages-tab native ads periodic refresh class (Lijt; in 26.11.02 / Leat; in 26.11.01).
private val inboxNativeAdsClassFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Lorg/json/JSONObject;", "Z"),
    filters = listOf(
        string("TAB_MESSAGE_ADS_REMOVED_ITEMS%s"),
    ),
)

// 7. ZaloAnalytics binary upload (Lhzu;->a in 26.11.02 / Lrpu;->a in 26.11.01).
private val zaloAnalyticsUploadFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("L", "I", "[B", "Ljava/lang/String;", "Ljava/lang/String;", "L"),
    filters = listOf(string("doUploadZaloAnalyticsToServer ... ")),
)

// 8. Business tracking log upload (Lv0w;->h in 26.11.02 / Lwqv;->h in 26.11.01).
private val businessTrackingUploadFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("I", "[B", "I", "L"),
    filters = listOf(
        string("doUploadZaloTrackingLogToServer"),
        string("STR_URL_UPLOAD_ZALO_TRACKING_BY_TYPE_%d"),
    ),
)

// 9. Crashlytics initialization (Lte6;->d in 26.11.02 / Lgb6;->d in 26.11.01).
private val crashlyticsInitFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
            name = "getInstance",
        ),
        methodCall(
            definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
            name = "setCrashlyticsCollectionEnabled",
        ),
    ),
)

// 10. QoS upload (Ldek;->c in 26.11.02 / Lt7k;->c in 26.11.01).
private val qosUploadFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(string("Upload QOS: src=")),
)

private val AD_URL_DOMAINS = listOf(
    "adtimaserver.vn",
    "ads-platform.zalo.me",
    "srv.adtima.vn",
    "adtima-common.zadn.vn",
    "wg.zaloapp.com/m/sdk/adtima",
    "pagead2.googlesyndication.com",
    "googleadservices.com",
    "googleads.g.doubleclick.net",
    "pubads.g.doubleclick.net",
    "admob-gmats.uc.r.appspot.com",
    "imasdk.googleapis.com/admob",
    "log.api.zaloapp.com",
    "qos.talk.zing.vn",
    "ztevents.zaloapp.com",
    "log.zalo.video",
    "zvoip-qos.zaloapp.com",
    "qos-talk.zaloapp.com",
)

private val AD_URL_DOMAINS_LONGEST_FIRST = AD_URL_DOMAINS.sortedByDescending { it.length }

private const val BLACKHOLE_URL = "http://127.0.0.1:9/"

private val BARE_AD_HOSTS = setOf(
    "www.googleadservices.com",
    "pagead2.googlesyndication.com",
    "googleads.g.doubleclick.net",
    "pubads.g.doubleclick.net",
    "googleadservices.com",
    "admob-gmats.uc.r.appspot.com",
)

private const val SHORT_VIDEO = "Lcom/zing/zalo/shortvideo"
private const val COMPLEX_ADS = "$SHORT_VIDEO/domain/entity/ads/ComplexAds;"
private const val COMPLEX_ADS_CONFIG = "$SHORT_VIDEO/domain/entity/ads/ComplexAds\$Config;"
private const val ADS_NATIVE_CONFIG = "$SHORT_VIDEO/domain/entity/ads/AdsNativeData\$Config;"
private const val SECTION = "$SHORT_VIDEO/domain/entity/Section;"
private const val VIDEO = "$SHORT_VIDEO/domain/entity/content/Video;"
private const val BASE_VIDEO_PAGE_VIEW = "$SHORT_VIDEO/ui/view/video/BaseVideoPageView;"
private const val COMMENT_SOURCE = "$SHORT_VIDEO/utils/other/CommentSource;"
private const val BUILDERS_KT = "Lkotlinx/coroutines/BuildersKt;"

private const val EMPTY_ADS_RESPONSE =
    """{\"err\":0,\"data\":{\"items\":[],\"hasMore\":false,\"total\":0,\"lastId\":0,\"lastIndex\":0}}"""

private val videoAdsControllerClassFingerprint = Fingerprint(
    name = "<init>",
    filters = listOf(string("checkIfAdsIsReady(ZLkotlin/jvm/functions/Function0;)V")),
)

private val videoAdsFetchFingerprint = Fingerprint(
    classFingerprint = videoAdsControllerClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "length"),
        fieldAccess(definingClass = COMPLEX_ADS_CONFIG, type = "I"),
        methodCall(definingClass = BUILDERS_KT, returnType = "Lkotlinx/coroutines/Job;"),
    ),
)

private val videoNativeAdsFetchFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        instanceOf(VIDEO),
        fieldAccess(definingClass = BASE_VIDEO_PAGE_VIEW),
        methodCall(definingClass = "Ljava/lang/String;", name = "length"),
        methodCall(definingClass = BUILDERS_KT),
    ),
    custom = { _, classDef -> classDef.fields.any { it.type == ADS_NATIVE_CONFIG } },
)

private val videoCommentAdsTriggerFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;"),
        fieldAccess(definingClass = COMMENT_SOURCE, type = "Ljava/lang/String;"),
        methodCall(definingClass = "Ljava/lang/String;", name = "length"),
        methodCall(definingClass = "Ljava/lang/String;", name = "length"),
        fieldAccess(definingClass = COMMENT_SOURCE, type = "Ljava/lang/Boolean;"),
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "TRUE"),
        methodCall(definingClass = BUILDERS_KT),
    ),
)

private val outstreamAdsModeFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        string("outstream_ads_mode"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getInt"),
    ),
)

private val outstreamAdsLoadFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "L", "Ljava/lang/String;"),
    filters = listOf(string("OutAdsLoad")),
)

private val videoAdDeeplinkParserFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("data"),
        checkCast(COMPLEX_ADS),
        fieldAccess(definingClass = COMPLEX_ADS, type = SECTION),
    ),
)

private val zinstantZVideoNetworkFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L"),
    filters = listOf(
        string("_useNativeZVideoAPI"),
        methodCall(definingClass = "Ljava/util/Map;", name = "get"),
        string("true"),
        methodCall(definingClass = BUILDERS_KT, returnType = "Lkotlinx/coroutines/Job;"),
    ),
)

@Suppress("unused")
val removeAdsAndTelemetryPatch = patch(
    name = "Remove ads and telemetry",
    description = "Disables ad loaders, tracking sinks, sponsored feed cards, and blackholes 45 ad/telemetry URLs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    execute {
        // 1. Central analytics dispatcher.
        val analyticsMatches = analyticsClassFingerprint.matchAll(1..4)
        val analyticsClassTypes = analyticsMatches.map { it.classDef.type }.distinct()
        if (analyticsClassTypes.size != 1) {
            throw PatchException("Expected 1 analytics dispatcher class, found $analyticsClassTypes")
        }
        val analyticsCls = mutableClassDefBy(analyticsClassTypes.single())
        val analyticsDispatch = analyticsCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameters.size == 1 &&
                m.implementation?.instructions?.let { insns ->
                    val hasScope = insns.any { insn ->
                        insn.opcode == Opcode.SGET_OBJECT &&
                            ((insn as ReferenceInstruction).reference as? FieldReference)?.type ==
                            "Lkotlinx/coroutines/internal/ContextScope;"
                    }
                    val launchesJob = insns.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.returnType == "Lkotlinx/coroutines/Job;"
                    }
                    hasScope && launchesJob
                } == true
        } ?: throw PatchException("Missing analytics dispatcher on ${analyticsCls.type}")
        analyticsDispatch.returnEarly()

        // 2. Feed ad pixel tracker.
        if (feedAdTrackerClassFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique FeedAdTracker class fingerprint match")
        }
        val feedAdTrackerCls = mutableClassDefBy(feedAdTrackerClassFingerprint.classDef.type)
        val feedPixelMethod = feedAdTrackerCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                (m.accessFlags and AccessFlags.FINAL.value) != 0 &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("Ljava/util/List;") &&
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == BUILDERS_KT && ref.returnType == "Lkotlinx/coroutines/Job;"
                } == true
        } ?: throw PatchException("Missing feed ad pixel tracker on ${feedAdTrackerCls.type}")
        feedPixelMethod.returnEarly()

        // 3. AdsTrackingReceiver & attribution batch coroutines.
        val receiverCls = mutableClassDefBy(ADS_RECEIVER_CLASS)
        val onReceive = receiverCls.methods.singleOrNull { m ->
            m.name == "onReceive" &&
                m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("Landroid/content/Context;", "Landroid/content/Intent;")
        } ?: throw PatchException("Missing $ADS_RECEIVER_CLASS->onReceive")
        val batchCallRefs = onReceive.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .filter { ref ->
                ref.returnType == "V" &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == "Landroid/content/Context;"
            }
            .distinct()
        if (batchCallRefs.size != 1) {
            throw PatchException("Expected 1 attribution batch dispatch in onReceive, found $batchCallRefs")
        }
        val batchCallRef = batchCallRefs.single()
        onReceive.returnEarly()

        val attributionCls = mutableClassDefBy(batchCallRef.definingClass)
        val attributionBatch = attributionCls.methods.singleOrNull { m ->
            m.name == batchCallRef.name &&
                m.returnType == "V" &&
                m.parameters.map { it.type } == batchCallRef.parameterTypes.map(Any::toString)
        } ?: throw PatchException("Missing attribution method $batchCallRef")
        attributionBatch.returnEarly()

        val attributionUrls = attributionCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameters.size == 3 &&
                m.parameters[0].type == "Landroid/content/Context;" &&
                m.parameters[1].type == "Ljava/util/List;"
        } ?: throw PatchException("Missing 3-arg attribution helper on ${attributionCls.type}")
        attributionUrls.returnEarly()

        // 4. Messages-tab native ads periodic refresh.
        if (inboxNativeAdsClassFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique InboxNativeAds class fingerprint match")
        }
        val inboxAdsCls = mutableClassDefBy(inboxNativeAdsClassFingerprint.classDef.type)
        val inboxRefresh = inboxAdsCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameters.isEmpty() &&
                m.implementation?.instructions?.let { insns ->
                    val readsCoreUid = insns.any { insn ->
                        insn.opcode == Opcode.SGET_OBJECT &&
                            ((insn as ReferenceInstruction).reference as? FieldReference)?.let {
                                it.definingClass == "Lcom/zing/zalocore/CoreUtility;" && it.type == "Ljava/lang/String;"
                            } == true
                    }
                    val checksCooldown = insns.any { it.opcode == Opcode.CMP_LONG }
                    readsCoreUid && checksCooldown
                } == true
        } ?: throw PatchException("Missing periodic inbox ads refresh on ${inboxAdsCls.type}")
        inboxRefresh.returnEarly()

        // 5-6. Short-video ad template bindings.
        val adsContainerCls = mutableClassDefBy(ADS_CONTAINER_CLASS)
        val adsContainerBind = adsContainerCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.size == 4 &&
                m.parameters[0].type == SHORT_VIDEO_CONTENT_CLASS &&
                m.parameters[1].type == "Ljava/lang/String;"
        } ?: throw PatchException("Missing bind method on $ADS_CONTAINER_CLASS")
        adsContainerBind.returnEarly()

        val adsNativeCls = mutableClassDefBy(ADS_NATIVE_CONTAINER_CLASS)
        val adsNativeBind = adsNativeCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.size == 2 &&
                m.parameters[0].type == ADS_NATIVE_INFO_CLASS
        } ?: throw PatchException("Missing bind method on $ADS_NATIVE_CONTAINER_CLASS")
        adsNativeBind.returnEarly()

        // 7-10. Telemetry uploads & Crashlytics init.
        if (zaloAnalyticsUploadFingerprint.matchAll(1..1).size != 1 ||
            businessTrackingUploadFingerprint.matchAll(1..1).size != 1 ||
            crashlyticsInitFingerprint.matchAll(1..1).size != 1 ||
            qosUploadFingerprint.matchAll(1..1).size != 1
        ) {
            throw PatchException("Expected unique telemetry/Crashlytics fingerprint matches")
        }
        zaloAnalyticsUploadFingerprint.method.returnEarly()
        businessTrackingUploadFingerprint.method.returnEarly()
        crashlyticsInitFingerprint.method.returnEarly()
        qosUploadFingerprint.method.returnEarly()

        // 11. FeedItemZInstantAds: never bind payload & force GONE even when RecyclerView reuses the view.
        val zinstantCls = mutableClassDefBy(ZINSTANT_ADS_CLASS)
        val zinstantBind = zinstantCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.size == 4 &&
                m.parameters[1].type == "I" &&
                m.parameters[3].type == "I"
        } ?: throw PatchException("Missing 4-arg bind method on $ZINSTANT_ADS_CLASS")
        zinstantBind.returnEarly()

        val fMethod = zinstantCls.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("I")
        } ?: throw PatchException("Missing (I)V visibility method on $ZINSTANT_ADS_CLASS")
        fMethod.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, $ZINSTANT_ADS_CLASS->setVisibility(I)V
                return-void
            """.trimIndent(),
        )

        // Version-safe Zalo Video ad-fetch, parser, and Zinstant ad-route suppression.
        if (videoAdsFetchFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique VideoAdsFetchFingerprint match")
        }
        videoAdsFetchFingerprint.method.returnEarly()

        if (videoNativeAdsFetchFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique VideoNativeAdsFetchFingerprint match")
        }
        val nativeFetch = videoNativeAdsFetchFingerprint.method
        if ((nativeFetch.implementation?.registerCount ?: 0) < 2 ||
            nativeFetch.getInstruction(0).opcode != Opcode.IPUT
        ) {
            throw PatchException("Unexpected VideoNativeAdsFetch prologue")
        }
        nativeFetch.addInstructions(1, "return-void")

        if (videoCommentAdsTriggerFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique VideoCommentAdsTriggerFingerprint match")
        }
        val commentTrigger = videoCommentAdsTriggerFingerprint.method
        val contextRead = videoCommentAdsTriggerFingerprint.instructionMatches.first()
        val contextField = (contextRead.instruction as ReferenceInstruction).reference as FieldReference
        val contextRegister = (contextRead.instruction as TwoRegisterInstruction).registerA
        if (contextField.definingClass == COMMENT_SOURCE || contextRegister !in 0..15) {
            throw PatchException("Unexpected comment ad context read in ${commentTrigger.definingClass}")
        }
        commentTrigger.addInstructions(
            contextRead.index + 1,
            "const-string v$contextRegister, \"\"",
        )

        if (outstreamAdsModeFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique OutstreamAdsModeFingerprint match")
        }
        val outstreamMode = outstreamAdsModeFingerprint.method
        if ((outstreamMode.implementation?.registerCount ?: 0) < 1) {
            throw PatchException("Insufficient registers in OutstreamAdsMode")
        }
        outstreamMode.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        outstreamAdsLoadFingerprint.methodOrNull?.let { outstreamLoad ->
            val impl = outstreamLoad.implementation ?: return@let
            if (impl.registerCount - outstreamLoad.parameters.size - 1 >= 1) {
                outstreamLoad.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
            }
        }

        if (videoAdDeeplinkParserFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique VideoAdDeeplinkParserFingerprint match")
        }
        val deeplinkParser = videoAdDeeplinkParserFingerprint.method
        val castIndex = videoAdDeeplinkParserFingerprint.instructionMatches[1].index
        val payloadRegister = (deeplinkParser.getInstruction(castIndex) as OneRegisterInstruction).registerA
        if (payloadRegister !in 0..15) {
            throw PatchException("Unexpected deeplink payload register v$payloadRegister")
        }
        deeplinkParser.addInstructions(castIndex, "const/4 v$payloadRegister, 0x0")

        val urlFields = mutableSetOf<String>()
        val zinstantMatches = zinstantZVideoNetworkFingerprint.matchAll(2..2)
        if (zinstantMatches.size != 2) {
            throw PatchException("Expected 2 ZinstantZVideoNetwork matches, found ${zinstantMatches.size}")
        }
        for (match in zinstantMatches) {
            val bridge = match.method
            val parameterTypes = bridge.parameterTypes.map { it.toString() }
            val urlField = bridge.implementation!!.instructions
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .map { (it as ReferenceInstruction).reference as FieldReference }
                .firstOrNull { it.definingClass == parameterTypes[0] && it.type == "Ljava/lang/String;" }
                ?: throw PatchException("Missing Zinstant URL field on ${parameterTypes[0]}")
            urlFields += urlField.toString()
            val callbackClass = classDefBy(parameterTypes[1])
            if (callbackClass.methods.none {
                    it.name == "onSuccess" &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;")
                }
            ) {
                throw PatchException("${parameterTypes[1]} has no onSuccess(Ljava/lang/String;)V")
            }
            val invoke = if (AccessFlags.INTERFACE.isSet(callbackClass.accessFlags)) {
                "invoke-interface"
            } else {
                "invoke-virtual"
            }
            val registerCount = bridge.implementation!!.registerCount
            val requestRegister = registerCount - 2
            val callbackRegister = registerCount - 1
            if (registerCount - bridge.parameters.size - 1 < 2 || callbackRegister !in 0..15) {
                throw PatchException("Insufficient registers in Zinstant bridge ${bridge.definingClass}->${bridge.name}")
            }
            val first = bridge.getInstruction(0)
            bridge.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, v$requestRegister, $urlField
                    if-eqz v0, :zvideo_zinstant_orig
                    const-string v1, "/vsocial/ads/"
                    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v0
                    if-eqz v0, :zvideo_zinstant_orig
                    const-string v0, "$EMPTY_ADS_RESPONSE"
                    $invoke {v$callbackRegister, v0}, ${parameterTypes[1]}->onSuccess(Ljava/lang/String;)V
                    return-void
                """.trimIndent(),
                ExternalLabel("zvideo_zinstant_orig", first),
            )
        }
        if (urlFields.size != 1) {
            throw PatchException("Zinstant bridges read different url fields: $urlFields")
        }

        val replaced = replaceStrings(
            AD_URL_DOMAINS.map { string(it, StringComparisonType.CONTAINS) },
        ) { _, _, value ->
            when {
                value.startsWith("http") && AD_URL_DOMAINS.any { it in value } ->
                    if (value == BLACKHOLE_URL) null else BLACKHOLE_URL
                value.startsWith("//") && AD_URL_DOMAINS.any { it in value } -> {
                    var updated = value
                    for (domain in AD_URL_DOMAINS_LONGEST_FIRST) {
                        updated = updated.replace(domain, "127.0.0.1")
                    }
                    if (updated == value) null else updated
                }
                value in BARE_AD_HOSTS -> "127.0.0.1"
                else -> null
            }
        }
        if (replaced < 45) {
            throw PatchException("Expected at least 45 blackholed ad URL constants, replaced $replaced")
        }
    }
}
