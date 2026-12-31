package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SHORT_VIDEO = "Lcom/zing/zalo/shortvideo"
private const val COMPLEX_ADS = "$SHORT_VIDEO/domain/entity/ads/ComplexAds;"
private const val COMPLEX_ADS_CONFIG = "$SHORT_VIDEO/domain/entity/ads/ComplexAds\$Config;"
private const val ADS_NATIVE_CONFIG = "$SHORT_VIDEO/domain/entity/ads/AdsNativeData\$Config;"
private const val SECTION = "$SHORT_VIDEO/domain/entity/Section;"
private const val VIDEO = "$SHORT_VIDEO/domain/entity/content/Video;"
private const val BASE_VIDEO_PAGE_VIEW = "$SHORT_VIDEO/ui/view/video/BaseVideoPageView;"
private const val COMMENT_SOURCE = "$SHORT_VIDEO/utils/other/CommentSource;"
private const val BUILDERS_KT = "Lkotlinx/coroutines/BuildersKt;"

// Target 1: the in-feed sponsored video controller. Its constructor holds the Kotlin
// function-reference name of its ad-ready callback.
private object VideoAdsControllerClassFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(string("checkIfAdsIsReady(ZLkotlin/jvm/functions/Function0;)V")),
)

// Launches the NORMAL/BOOST (adsv2 / ads_boost) fetch coroutine.
private object VideoAdsFetchFingerprint : Fingerprint(
    classFingerprint = VideoAdsControllerClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "length"),
        fieldAccess(definingClass = COMPLEX_ADS_CONFIG, type = "I"),
        methodCall(definingClass = BUILDERS_KT, returnType = "Lkotlinx/coroutines/Job;"),
    ),
)

// Target 2: launches the native overlay (box/banner) ad request for nearby organic videos.
private object VideoNativeAdsFetchFingerprint : Fingerprint(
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

// Target 3: comment-panel native ad request; filter [0] is the ad context string read.
private object VideoCommentAdsTriggerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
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

// Target 4: outstream ads mode (0 = off).
private object OutstreamAdsModeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf(),
    filters = listOf(
        string("outstream_ads_mode"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getInt"),
    ),
)

// Target 4b: outstream ads loader (suspend fun returning the loaded ad count).
private object OutstreamAdsLoadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "L", "Ljava/lang/String;"),
    filters = listOf(string("OutAdsLoad")),
)

// Target 5: deeplink parser that turns a single sponsored video payload into the opening item.
private object VideoAdDeeplinkParserFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("data"),
        checkCast(COMPLEX_ADS),
        fieldAccess(definingClass = COMPLEX_ADS, type = SECTION),
    ),
)

// Target 6: Zinstant network bridge (i2v.b GET, i2v.a POST) for the Zalo Video feature templates,
// including the Tường nhà > Zalo Video grid, whose template JS fetches its ads separately.
// "_useNativeZVideoAPI" occurs only in these two methods.
private object ZinstantZVideoNetworkFingerprint : Fingerprint(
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

/** The template's own "no ads" response shape: no items, no more pages. */
private const val EMPTY_ADS_RESPONSE =
    """{\"err\":0,\"data\":{\"items\":[],\"hasMore\":false,\"total\":0,\"lastId\":0,\"lastIndex\":0}}"""

/** Returns early (with [returnSmali]) at [index] when Zalo Video ads are hidden; [register] must be free there. */
private fun MutableMethod.returnEarlyWhenHidden(index: Int, register: Int, returnSmali: String) {
    addInstructionsWithLabels(index, """
        invoke-static {}, $VIDEO_ADS->hide()Z
        move-result v$register
        if-eqz v$register, :nezumi_show_video_ads
        $returnSmali
    """.trimIndent(), ExternalLabel("nezumi_show_video_ads", getInstruction(index)))
}

@Suppress("unused")
val hideZaloVideoAdsPatch = patch(
    name = "Hide Zalo Video ads",
    description = "Stops Zalo Video from loading sponsored videos and overlay, comment and outstream ads.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_ZALO_VIDEO_ADS)
        val hooks = mutableListOf<MutableMethod>()

        // 1. In-feed NORMAL/BOOST ads: skip the fetch, as Zalo does when the ad context is empty.
        val feedFetch = VideoAdsFetchFingerprint.method
        check(feedFetch.implementation!!.registerCount - feedFetch.parameters.size - 1 >= 1)
        feedFetch.returnEarlyWhenHidden(0, 0, "return-void")
        hooks += feedFetch

        // 2. Native overlay ads: return right after the first instruction (iput of the page index).
        val nativeFetch = VideoNativeAdsFetchFingerprint.method
        check(nativeFetch.implementation!!.registerCount == 11)
        check(nativeFetch.getInstruction(0).opcode == Opcode.IPUT)
        check(nativeFetch.getInstruction(1).opcode == Opcode.NEW_INSTANCE)
        nativeFetch.returnEarlyWhenHidden(1, 0, "return-void")
        hooks += nativeFetch

        // 3. Comment-panel ads: empty the ad context so Zalo takes its own skip branch. The context string
        // (state.m, with the debug-mock fallback) is final in one register that the method null-checks and then
        // length-checks (filter [2]); filter it right before that null check, which no branch targets.
        val commentTrigger = VideoCommentAdsTriggerFingerprint.method
        val contextRead = VideoCommentAdsTriggerFingerprint.instructionMatches.first()
        val contextField = (contextRead.instruction as ReferenceInstruction).reference as FieldReference
        check(contextField.definingClass != COMMENT_SOURCE)
        val lengthMatch = VideoCommentAdsTriggerFingerprint.instructionMatches[2]
        val contextRegister = lengthMatch.getInstruction<FiveRegisterInstruction>().registerC
        check(contextRegister < 16)
        val nullCheckIndex = lengthMatch.index - 1
        val nullCheck = commentTrigger.getInstruction<OneRegisterInstruction>(nullCheckIndex)
        check(nullCheck.opcode == Opcode.IF_EQZ && nullCheck.registerA == contextRegister)
        check((commentTrigger.getInstruction(nullCheckIndex) as BuilderInstruction).location.labels.isEmpty())
        commentTrigger.addInstructions(nullCheckIndex, """
            invoke-static {v$contextRegister}, $VIDEO_ADS->filterContext(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$contextRegister
        """.trimIndent())
        hooks += commentTrigger

        // 4. Outstream ads: report mode 0 (off).
        val outstreamMode = OutstreamAdsModeFingerprint.method
        check(outstreamMode.implementation!!.registerCount >= 1)
        outstreamMode.returnEarlyWhenHidden(0, 0, "const/4 v0, 0x0\nreturn v0")
        hooks += outstreamMode

        // 4b. Outstream loader: report zero loaded ads. Optional; target 4 already disables it.
        OutstreamAdsLoadFingerprint.methodOrNull?.let { outstreamLoad ->
            check(outstreamLoad.implementation!!.registerCount - outstreamLoad.parameters.size - 1 >= 1)
            outstreamLoad.returnEarlyWhenHidden(0, 0, """
                const/4 v0, 0x0
                invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                return-object v0
            """.trimIndent())
            hooks += outstreamLoad
        }

        // 5. Deeplinked sponsored video: drop the parsed payload so the link opens without the ad.
        val deeplinkParser = VideoAdDeeplinkParserFingerprint.method
        val castIndex = VideoAdDeeplinkParserFingerprint.instructionMatches[1].index
        val payloadRegister = deeplinkParser.getInstruction<OneRegisterInstruction>(castIndex).registerA
        val previous = deeplinkParser.getInstruction<OneRegisterInstruction>(castIndex - 1)
        check(previous.opcode == Opcode.MOVE_RESULT_OBJECT && previous.registerA == payloadRegister)
        check(payloadRegister < 16)
        deeplinkParser.addInstructions(castIndex, """
            invoke-static {v$payloadRegister}, $VIDEO_ADS->filterAdPayload(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$payloadRegister
        """.trimIndent())
        hooks += deeplinkParser

        // 6. Zalo Video grid ads (Zinstant template): answer ad-endpoint requests locally with an empty
        // ad list, so nothing is sent and the template inserts no ad cards. Not in registerHooks: these
        // methods carry every Zinstant request of the feature, so an entry breadcrumb would fire without
        // any ad request; VideoAds.blockZinstantRequest logs the breadcrumb only when it blocks.
        val urlFields = mutableSetOf<String>()
        ZinstantZVideoNetworkFingerprint.matchAll(2..2).forEach { match ->
            val bridge = match.method
            val parameterTypes = bridge.parameterTypes.map { it.toString() }
            val urlField = bridge.implementation!!.instructions
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .map { (it as ReferenceInstruction).reference as FieldReference }
                .first { it.definingClass == parameterTypes[0] && it.type == "Ljava/lang/String;" }
            check(classDefBy(parameterTypes[0]).fields.any {
                it.name == urlField.name && it.type == urlField.type && !AccessFlags.STATIC.isSet(it.accessFlags)
            }) { "Zinstant request url field not found: $urlField" }
            urlFields += urlField.toString()
            val callbackClass = classDefBy(parameterTypes[1])
            check(callbackClass.methods.any {
                it.name == "onSuccess" && it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;")
            }) { "${parameterTypes[1]} has no onSuccess(Ljava/lang/String;)V" }
            val invoke = if (AccessFlags.INTERFACE.isSet(callbackClass.accessFlags)) "invoke-interface" else "invoke-virtual"

            val registerCount = bridge.implementation!!.registerCount
            val requestRegister = registerCount - 2 // p1
            val callbackRegister = registerCount - 1 // p2
            check(registerCount - bridge.parameters.size - 1 >= 1 && callbackRegister < 16)
            val first: Instruction = bridge.getInstruction(0)
            check(first.opcode == Opcode.IGET) { "Unexpected first instruction ${first.opcode} in Zinstant bridge" }

            bridge.addInstructionsWithLabels(0, """
                iget-object v0, v$requestRegister, $urlField
                invoke-static {v0}, $VIDEO_ADS->blockZinstantRequest(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :nezumi_zinstant_request
                const-string v0, "$EMPTY_ADS_RESPONSE"
                $invoke {v$callbackRegister, v0}, ${parameterTypes[1]}->onSuccess(Ljava/lang/String;)V
                return-void
            """.trimIndent(), ExternalLabel("nezumi_zinstant_request", first))
            registerTouched(PatchId.HIDE_ZALO_VIDEO_ADS, bridge)
        }
        // GET and POST read the same request url field.
        check(urlFields.size == 1) { "Zinstant bridges read different url fields: $urlFields" }

        registerHooks(PatchId.HIDE_ZALO_VIDEO_ADS, *hooks.toTypedArray())
        attachNezumiSettings("attachVideoAds")
    }
}
