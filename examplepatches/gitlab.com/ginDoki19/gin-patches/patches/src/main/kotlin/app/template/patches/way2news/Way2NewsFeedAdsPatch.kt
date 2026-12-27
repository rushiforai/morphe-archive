package app.template.patches.way2news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_WAY2NEWS
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val SESSION_GATE_CLASS =
    "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/request/FlipFeedAdSessionRequestGate;"
private const val INTERNAL_ADS_CLASS =
    "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/internal/FlipInternalAdsCoordinator;"
private const val BACKFILL_CLASS =
    "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/backfill/FlipFeedBackfillRuntimeCoordinator;"
private val adRequestGateFingerprint = Fingerprint(
    definingClass = SESSION_GATE_CLASS,
    name = "tryAcquire",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

private val internalPanelTargets = listOf(
    Fingerprint(
        definingClass = INTERNAL_ADS_CLASS,
        name = "addPanelAdsAtFeedIndex",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "I", "I", "Z",
        ),
    ),
    Fingerprint(
        definingClass = INTERNAL_ADS_CLASS,
        name = "addPanelAdsAtMainPage",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "I", "I", "Z",
        ),
    ),
    Fingerprint(
        definingClass = INTERNAL_ADS_CLASS,
        name = "addPanelAdsForRemainingReadyKeys",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "I", "Z",
        ),
    ),
    Fingerprint(
        definingClass = INTERNAL_ADS_CLASS,
        name = "addPanelAdsOnFirstFeedLoad",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "I", "Z",
        ),
    ),
    Fingerprint(
        definingClass = INTERNAL_ADS_CLASS,
        name = "ensurePanelAdAfterNetworkAdAtMainPage",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "I", "Z",
        ),
    ),
)

private val internalBackfillJsonFingerprint = Fingerprint(
    definingClass = INTERNAL_ADS_CLASS,
    name = "injectBackfillPostsIntoNews",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lsun/way2sms/hyd/com/utilty/SessionManager;",
        "Lorg/json/JSONObject;",
        "Lorg/json/JSONArray;",
        "Z",
        "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/content/FlipFeedPageLocalAssigner\$Snapshot;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

private val backfillTargets = listOf(
    Fingerprint(
        definingClass = BACKFILL_CLASS,
        name = "addBackFillPostToArray",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/FlipFeedGoogleFbAdsState;",
            "Z",
        ),
    ),
    Fingerprint(
        definingClass = BACKFILL_CLASS,
        name = "addBackFillPostToArrayInFlip",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/FlipFeedGoogleFbAdsState;",
            "I", "Z",
        ),
    ),
    Fingerprint(
        definingClass = BACKFILL_CLASS,
        name = "fetchBackfillPostsData",
        returnType = "V",
        parameters = listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Lsun/way2sms/hyd/com/utilty/SessionManager;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/flip_adapter/FlipAdapterNew;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/FlipFeedGoogleFbAdsState;",
            "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/ads/internal/FlipInternalAdsCoordinator;",
            "I",
            "Lkotlinx/coroutines/CoroutineScope;",
        ),
    ),
)

private val blockThirdPartyRequestsOption = booleanOption(
    key = "blockThirdPartyFeedAds",
    default = true,
    title = "Block third-party feed ad requests",
    description = "Stops Google/Meta and other provider requests that use Way2News' shared ad-request gate.",
)

private val suppressInternalPanelAdsOption = booleanOption(
    key = "suppressInternalPanelAds",
    default = true,
    title = "Suppress internal panel ads",
    description = "Disables the app-managed panel ad insertion callbacks in the feed.",
)

private val suppressBackfillPromotionsOption = booleanOption(
    key = "suppressBackfillPromotions",
    default = true,
    title = "Suppress backfill and promoted feed rows",
    description = "Disables Google/Meta backfill insertion and Way2News server/backfill promo rows in the feed.",
)

/**
 * Three independent Morphe apply-time options, all enabled by default. Each ad-suppression path can
 * still be turned off independently in the patch options.
 */
@Suppress("unused")
val way2NewsFeedAdRequestGatePatch = bytecodePatch(
    name = "Suppress third-party feed ad requests",
    description = "Independently control third-party feed requests, internal panel ads, and backfill promotions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAY2NEWS)

    val blockThirdPartyRequests by blockThirdPartyRequestsOption()
    val suppressInternalPanelAds by suppressInternalPanelAdsOption()
    val suppressBackfillPromotions by suppressBackfillPromotionsOption()

    execute {
        val shouldBlockThirdParty = blockThirdPartyRequests == true
        val shouldSuppressInternalPanelAds = suppressInternalPanelAds == true
        val shouldSuppressBackfillPromotions = suppressBackfillPromotions == true

        if (shouldBlockThirdParty) {
            val gateMethod = adRequestGateFingerprint.method
            val existingGateBody = gateMethod.implementation?.instructions?.toList()
                ?: throw PatchException("Way2News ad request gate has no implementation")
            if (isFalseBooleanBody(existingGateBody)) {
                println("Way2News: third-party request gate already disabled.")
            } else {
                val refs = methodRefs(existingGateBody)
                val isAuditedGate = refs.any {
                    it.definingClass == SESSION_GATE_CLASS && it.name == "requestKey" && it.returnType == "Ljava/lang/String;"
                } && refs.any {
                    it.definingClass == "Ljava/util/Set;" && it.name == "add" && it.returnType == "Z"
                }
                if (!isAuditedGate) {
                    throw PatchException(
                        "FlipFeedAdSessionRequestGate.tryAcquire no longer matches the audited stock behavior; " +
                            "refusing to rewrite it.",
                    )
                }
                replaceFingerprintBody(
                    adRequestGateFingerprint,
                    localRegisters = 1,
                    body = """
                        const/4 v0, 0x0
                        return v0
                    """,
                )
                println("Way2News: third-party feed ad request gate disabled.")
            }
        } else if (isFalseBooleanBody(
                adRequestGateFingerprint.method.implementation?.instructions?.toList().orEmpty(),
            )
        ) {
            throw PatchException(
                "Third-party gate is already disabled in the input APK; apply the off option to stock to retain it.",
            )
        }

        if (shouldSuppressInternalPanelAds) {
            for (fingerprint in internalPanelTargets) suppressVoidTarget(fingerprint)
            println("Way2News: internal panel ad insertion callbacks disabled (${internalPanelTargets.size} methods).")
        } else if (internalPanelTargets.any { isVoidNoOp(it.method) }) {
            throw PatchException(
                "Internal panel suppression is already present in the input APK; apply the off option to stock to retain it.",
            )
        }

        if (shouldSuppressBackfillPromotions) {
            for (fingerprint in backfillTargets) suppressVoidTarget(fingerprint)
            suppressZeroResultTarget(internalBackfillJsonFingerprint)
            println(
                "Way2News: backfill ad and promoted-row insertion/fetch disabled " +
                    "(${backfillTargets.size + 1} methods).",
            )
        } else {
            val backfillAlreadyChanged = backfillTargets.any { isVoidNoOp(it.method) } ||
                isZeroIntegerBody(internalBackfillJsonFingerprint.method.implementation?.instructions?.toList().orEmpty())
            if (backfillAlreadyChanged) {
                throw PatchException(
                    "Backfill suppression is already present in the input APK; apply the off option to stock to retain those paths.",
                )
            }
        }
    }
}

private fun methodRefs(method: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): List<MethodReference> =
    method.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

private fun isFalseBooleanBody(instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): Boolean =
    instructions.size == 2 &&
        instructions[0].opcode == Opcode.CONST_4 &&
        (instructions[0] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
        instructions[1].opcode == Opcode.RETURN

private fun isZeroIntegerBody(instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): Boolean =
    instructions.size == 4 &&
        instructions[0].opcode == Opcode.CONST_4 &&
        (instructions[0] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
        instructions[1].opcode == Opcode.INVOKE_STATIC &&
        (instructions[1] as? ReferenceInstruction)?.reference.let { ref ->
            ref is MethodReference && ref.definingClass == "Ljava/lang/Integer;" &&
                ref.name == "valueOf" && ref.parameterTypes == listOf("I") &&
                ref.returnType == "Ljava/lang/Integer;"
        } && instructions[2].opcode == Opcode.MOVE_RESULT_OBJECT &&
        instructions[3].opcode == Opcode.RETURN_OBJECT

private fun isVoidNoOp(method: Method): Boolean =
    method.implementation?.instructions?.toList()?.let { insns ->
        insns.size == 1 && insns[0].opcode == Opcode.RETURN_VOID
    } == true

private fun suppressVoidTarget(fingerprint: Fingerprint) {
    val original = fingerprint.method
    val originalInstructions = original.implementation?.instructions?.toList()
        ?: throw PatchException("Target method has no implementation")
    if (isVoidNoOp(original)) return
    if (originalInstructions.size < 3) {
        throw PatchException(
            "Target method changed shape; refusing to suppress it.",
        )
    }
    replaceFingerprintBody(fingerprint, localRegisters = 0, body = "return-void")
}

private fun suppressZeroResultTarget(fingerprint: Fingerprint) {
    val original = fingerprint.method
    val instructions = original.implementation?.instructions?.toList()
        ?: throw PatchException("Target method has no implementation")
    if (isZeroIntegerBody(instructions)) return
    val usesBackfillFields = instructions.any { insn ->
        (insn as? ReferenceInstruction)?.reference?.let { ref ->
            ref is FieldReference && ref.definingClass == INTERNAL_ADS_CLASS && ref.name == "internalAdsSnapshot"
        } == true
    }
    val hasInternalBackfillTags = instructions.any { insn ->
        (insn as? ReferenceInstruction)?.reference?.let { ref ->
            ref is com.android.tools.smali.dexlib2.iface.reference.StringReference &&
                ref.string in setOf("INTERNAL_ADS", "BACKFILL_DATA")
        } == true
    }
    if (!usesBackfillFields || !hasInternalBackfillTags) {
        throw PatchException(
            "Backfill JSON method no longer matches the audited insertion path.",
        )
    }
    replaceFingerprintBody(
        fingerprint,
        localRegisters = 1,
        body = """
            const/4 v0, 0x0
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            return-object v0
        """,
    )
}

private fun replaceFingerprintBody(
    fingerprint: Fingerprint,
    localRegisters: Int,
    body: String,
) {
    val owner = fingerprint.classDef
    val source = fingerprint.method
    val mutable = owner.methods.singleOrNull { method ->
        method.name == source.name &&
            method.returnType == source.returnType &&
            method.parameterTypes == source.parameterTypes
    } ?: throw PatchException("Could not obtain the mutable target method")
    val parameterWords = source.parameterTypes.sumOf { type ->
        if (type == "J" || type == "D") 2 else 1
    } + if (AccessFlags.STATIC.isSet(source.accessFlags)) 0 else 1
    mutable.replaceWithCleanBody(
        owner = owner,
        registerCount = parameterWords + localRegisters,
        smaliBody = body,
    )
}

private fun MutableMethod.replaceWithCleanBody(
    owner: MutableClass,
    registerCount: Int,
    smaliBody: String,
): MutableMethod {
    val cleanMethod = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    cleanMethod.addInstructions(0, smaliBody.trimIndent())
    owner.methods.remove(this)
    owner.methods.add(cleanMethod)
    return cleanMethod
}
