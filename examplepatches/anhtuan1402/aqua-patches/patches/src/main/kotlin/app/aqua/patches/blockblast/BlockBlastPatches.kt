package app.aqua.patches.blockblast

import app.aqua.patches.shared.Constants.COMPATIBILITY_BLOCK_BLAST
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SP_STORE = "Lorg/cocos2dx/javascript/pay/SPStore;"
private const val SP_STORE_SINGLETON = "$SP_STORE->k()$SP_STORE"
private const val NOTIFY_SUB_STATE = "Lorg/cocos2dx/javascript/JsCallJava;->notifySubStateUpdate()V"

private fun Method.stringLiterals(): Set<String> {
    val insns = implementation?.instructions ?: return emptySet()
    val out = HashSet<String>()
    for (ins in insns) {
        val ref = (ins as? ReferenceInstruction)?.reference as? StringReference ?: continue
        out += ref.string
    }
    return out
}

private fun Method.calledMethodRefs(): List<MethodReference> {
    val insns = implementation?.instructions ?: return emptyList()
    return insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
}

private fun Method.findSpStoreBoolSetter(): MethodReference? =
    calledMethodRefs().firstOrNull {
        it.definingClass == SP_STORE &&
            it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Z")
    }

private fun Method.localRegCount(): Int {
    val paramRegs = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    return (implementation?.registerCount ?: paramRegs) - paramRegs
}

private fun findMutableMethod(target: Pair<String, Method>?) = target?.let { (type, m) ->
    mutableClassDefBy(type).methods.firstOrNull {
        it.name == m.name &&
            it.returnType == m.returnType &&
            it.parameterTypes.map(CharSequence::toString) == m.parameterTypes.map(CharSequence::toString)
    }
}

/**
 * Unlocks permanent VIP (ad-free subscription) status in Block Blast!.
 *
 * Handles both 10.4.5 (`wf.*`, `SPStore.N(Z)`) and 11.2.2 (`rg.*`, `SPStore.L(Z)`), including:
 * - Intercepting `QuerySubStateRequest.query` (`rg/g.n`) BEFORE it makes a failing `/user/subscription`
 *   network call that would otherwise overwrite `SPStore.<setVip>(false)`.
 * - Enabling VIP + `JsCallJava.notifySubStateUpdate()` immediately on app startup (`initADConfig`).
 * - Forcing `"isVip": true` in `PayUtils` subscription JSON (`sg/e.s`).
 * - Patching `notifySubStateUpdate` hub (`rg/j.e`), response parser (`rg/g.o`), and purchase verify (`rg/m.q`).
 */
@Suppress("unused")
val blockBlastUnlockVipPatch = patch(
    name = "Unlock VIP",
    description = "Grants permanent VIP (ad-free subscription) status on startup and blocks server VIP resets in Block Blast!.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BLOCK_BLAST)

    execute {
        var serverParserTarget: Pair<String, Method>? = null
        var serverQueryTarget: Pair<String, Method>? = null
        var notifyHubTarget: Pair<String, Method>? = null
        var purchaseHandlerTarget: Pair<String, Method>? = null
        var payUtilsJsonTarget: Pair<String, Method>? = null
        var startupInitTarget: Pair<String, Method>? = null
        var setVipMethodRef: MethodReference? = null

        classDefForEach { classDef ->
            for (method in classDef.methods) {
                if (method.implementation == null) continue
                val strings = method.stringLiterals()
                val params = method.parameterTypes.map(CharSequence::toString)

                if (method.returnType == "V" &&
                    params.isEmpty() &&
                    "org/cocos2dx/javascript/arch/ArcAppActivityManager" in strings &&
                    "initADConfig" in strings &&
                    method.localRegCount() >= 2
                ) {
                    startupInitTarget = classDef.type to method
                }

                if (method.returnType == "V" &&
                    params == listOf("Lorg/json/JSONObject;") &&
                    "isVip" in strings &&
                    "expire_in_seconds" in strings &&
                    "expire_time" in strings &&
                    method.localRegCount() >= 2
                ) {
                    payUtilsJsonTarget = classDef.type to method
                }

                val calls = method.calledMethodRefs()
                if (calls.none { it.toString() == SP_STORE_SINGLETON }) continue

                if (method.returnType == "I" &&
                    "expire_in_seconds" in strings &&
                    "expire_time" in strings &&
                    "sign_status" in strings
                ) {
                    val setter = method.findSpStoreBoolSetter()
                    if (setter != null) {
                        serverParserTarget = classDef.type to method
                        setVipMethodRef = setter
                    }
                } else if (method.returnType == "Lorg/json/JSONObject;" &&
                    "query_sub_state" in strings &&
                    "code" in strings
                ) {
                    val setter = method.findSpStoreBoolSetter()
                    if (setter != null) {
                        serverQueryTarget = classDef.type to method
                        if (setVipMethodRef == null) setVipMethodRef = setter
                    }
                } else if (method.returnType == "V" &&
                    params == listOf("Ljava/lang/String;") &&
                    calls.any { it.toString() == NOTIFY_SUB_STATE }
                ) {
                    notifyHubTarget = classDef.type to method
                } else if (method.returnType == "V" &&
                    "expire_in_seconds" in strings &&
                    "expire_time" in strings &&
                    "sign_status" in strings
                ) {
                    val setter = method.findSpStoreBoolSetter()
                    if (setter != null) {
                        purchaseHandlerTarget = classDef.type to method
                        if (setVipMethodRef == null) setVipMethodRef = setter
                    }
                }
            }
        }

        val setVipSig = setVipMethodRef?.toString()
            ?: throw PatchException("Block Blast Unlock VIP: could not find SPStore boolean VIP setter")

        val setVipOnly = """
            invoke-static {}, $SP_STORE_SINGLETON
            move-result-object v0
            const/4 v1, 0x1
            invoke-virtual {v0, v1}, $setVipSig
            invoke-static {}, $NOTIFY_SUB_STATE
        """.trimIndent()

        val setVipAndReturn = "$setVipOnly\nreturn-void"

        // 1. Subscription notify hub (rg/j.e)
        val notifyHub = findMutableMethod(notifyHubTarget)
            ?: throw PatchException("Block Blast Unlock VIP: could not find notifySubStateUpdate hub")
        notifyHub.addInstructions(0, setVipAndReturn)

        // 2. Server subscription response parser (rg/g.o)
        val serverParser = findMutableMethod(serverParserTarget)
            ?: throw PatchException("Block Blast Unlock VIP: could not find subscription response parser")
        serverParser.addInstructions(
            0,
            """
                invoke-static {}, $SP_STORE_SINGLETON
                move-result-object v0
                const/4 v1, 0x1
                invoke-virtual {v0, v1}, $setVipSig
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // 3. Server subscription network query (rg/g.n) — intercept BEFORE network error resets SPStore.L(false)!
        findMutableMethod(serverQueryTarget)?.let { queryMethod ->
            val cbType = queryMethod.parameterTypes.getOrNull(1)?.toString()
            val hasCallbackInt = cbType != null &&
                queryMethod.calledMethodRefs().any {
                    it.definingClass == cbType &&
                        it.name == "b" &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("I")
                }
            if (!AccessFlags.STATIC.isSet(queryMethod.accessFlags) &&
                queryMethod.localRegCount() >= 2 &&
                hasCallbackInt
            ) {
                queryMethod.addInstructions(
                    0,
                    """
                        invoke-static {}, $SP_STORE_SINGLETON
                        move-result-object v0
                        const/4 v1, 0x1
                        invoke-virtual {v0, v1}, $setVipSig
                        if-eqz p2, :skip_cb
                        const/4 v0, 0x0
                        invoke-interface {p2, v0}, $cbType->b(I)V
                        :skip_cb
                        invoke-static {}, $NOTIFY_SUB_STATE
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                )
            } else if (queryMethod.localRegCount() >= 2) {
                queryMethod.addInstructions(
                    0,
                    """
                        $setVipOnly
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                )
            }
        }

        // 4. Purchase handler fallback (rg/m.q)
        findMutableMethod(purchaseHandlerTarget)?.addInstructions(0, setVipAndReturn)

        // 5. App startup hook (ArcAppActivityManager.initADConfig) so VIP is active from second 0 (even offline)
        findMutableMethod(startupInitTarget)?.addInstructions(0, setVipOnly)

        // 6. PayUtils JSON builder (sg/e.s) — force "isVip": true before returning to JS
        findMutableMethod(payUtilsJsonTarget)?.let { jsonMethod ->
            val insns = jsonMethod.implementation?.instructions?.toList() ?: return@let
            val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
            for (retIdx in retIndices.asReversed()) {
                jsonMethod.addInstructions(
                    retIdx,
                    """
                        const-string v0, "isVip"
                        const/4 v1, 0x1
                        invoke-virtual {p0, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                    """.trimIndent(),
                )
            }
        }
    }
}

private val INTERNAL_VOID_AD_TAGS = setOf(
    "gameEndFillAd",
    "loadOptSmallAdxRewardAd",
    "showDirectAdInters",
    "showDirectAdIntersImpl",
    "showDirectRewardAd",
    "showDirectRewardAdImpl",
    "initClient2CloudDirectAdSDK",
    "openBanner",
    "initDirectAdSdkByChannelType",
    "initDirectAdSdkByChannelTypeCore",
    "initDirectAdSdkByChannelTypeOnAll",
    "initDirectAllAdSdk",
    "loadInsert",
    "loadInter",
    "showInter",
    "loadReward",
    "showReward",
    "loadBanner",
    "showBanner",
    "initAdxAdSdk",
    "loadAdxAdInsert",
    "loadAdxAdReward",
    "initMolocoAdSdk",
    "loadMolocoInsert",
    "loadMolocoReward",
    "initDirectAdPreLoadInsert",
    "initDirectAdPreLoadReward",
)

private val INTERNAL_FALSE_AD_TAGS = setOf(
    "shouldRnInitAdSdk",
    "parseCanInitDirectAdSdk",
    "isAdReady",
    "isReady",
    "createDirectInsertAd",
    "createDirectRewardAd",
    "createDirectBannerAd",
)

private val INTERNAL_NULL_AD_TAGS = setOf(
    "getMaxAdxInterReadyAd",
    "getMaxAdxRewardReadyAd",
    "getMaxPriceDirectAdAndNotifyBiddingResult",
    "getMaxPriceDirectAdAndNotifyBiddingResultForAdmob",
)

/**
 * Disables ALL ads in Block Blast! across:
 * 1. Block Blast's in-house Direct Ad / ADX / React Native (`RNBundles/ad.bundle`) ad engine
 *    (`ArcAppActivityManager.gameEndFillAd`, `shouldRnInitAdSdk`, `DirectAdAndMaxManager`,
 *    `DirectAdAndAdmobManager`, `DirectAdChannelManager`, `AdxAdManager`, `HuDirectInsertAdManager`,
 *    `HuDirectRewardAdManager`, `HuDirectBannerAdManager`, `MolocoAdManager`, `RctDirectAdSdkAdapter`,
 *    `RctDirectAdHelper`), matched dynamically via embedded trace literals.
 * 2. Hungry Studio's global adapter kill-switch (`Landroidx/startup/StartUp2Trace;`).
 * 3. AppLovin MAX internals, Hungry Ads adapters, AdMob, Pangle, Unity, IronSource, InMobi,
 *    Vungle, Meta Audience Network, Bigo, and Moloco.
 */
@Suppress("unused")
val blockBlastRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks all ads across Block Blast!'s internal DirectAd/ADX/ReactNative engine, StartUp2Trace kill-switch, and all bundled ad SDKs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BLOCK_BLAST)

    execute {
        var patchedCount = 0

        // 1. Dynamically neutralize Block Blast's internal DirectAd / ADX / ReactNative ad managers
        val internalVoidTargets = ArrayList<Pair<String, Method>>()
        val internalFalseTargets = ArrayList<Pair<String, Method>>()
        val internalNullTargets = ArrayList<Pair<String, Method>>()

        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                val strings = method.stringLiterals()
                if (strings.isEmpty()) continue
                val isBlockBlastClass = strings.any {
                    it.startsWith("com/block/juggle/ad/") || it.startsWith("org/cocos2dx/javascript/")
                }
                if (!isBlockBlastClass) continue

                when {
                    method.returnType == "V" && strings.any { it in INTERNAL_VOID_AD_TAGS } -> {
                        internalVoidTargets += classDef.type to method
                    }
                    method.returnType == "Z" && impl.registerCount >= 1 &&
                        strings.any { it in INTERNAL_FALSE_AD_TAGS } -> {
                        internalFalseTargets += classDef.type to method
                    }
                    method.returnType.startsWith("L") && impl.registerCount >= 1 &&
                        strings.any { it in INTERNAL_NULL_AD_TAGS } -> {
                        internalNullTargets += classDef.type to method
                    }
                }
            }
        }

        for (target in internalVoidTargets) {
            findMutableMethod(target)?.let {
                it.addInstructions(0, "return-void")
                patchedCount++
            }
        }
        for (target in internalFalseTargets) {
            findMutableMethod(target)?.let {
                it.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                )
                patchedCount++
            }
        }
        for (target in internalNullTargets) {
            findMutableMethod(target)?.let {
                it.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                )
                patchedCount++
            }
        }

        // 2. Global StartUp2Trace kill-switch & third-party ad SDKs
        val trueStubs = mapOf(
            "Landroidx/startup/StartUp2Trace;" to setOf(
                "stopAdmobADSLoad",
                "stopAdmobCollectSignal",
                "stopAdmobInitialize",
                "stopCollectSignal",
                "stopInitialize",
                "stopLoadAdViewAd",
                "stopLoadInterstitialAd",
                "stopLoadRewardedAd",
                "stopLoadRewardedInterstitialAd",
                "stopRequestBannerAd",
            ),
        )

        val falseStubs = mapOf(
            "Landroidx/startup/StartUp2Trace;" to setOf("isInitAPS", "isInitPubMatic"),
            "Lcom/applovin/impl/mediation/ads/MaxFullscreenAdImpl;" to setOf("isReady"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("isReady"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("isReady"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("isReady"),
            "Lcom/inmobi/ads/InMobiInterstitial;" to setOf("isReady"),
            "Lcom/ironsource/mediationsdk/IronSource;" to setOf(
                "isInterstitialReady",
                "isRewardedVideoAvailable",
            ),
            "Lcom/vungle/ads/BaseAd;" to setOf("canPlayAd"),
        )

        val voidStubs = mapOf(
            // AppLovin MAX internals & SDK init
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize"),
            "Lcom/applovin/impl/mediation/MediationServiceImpl;" to setOf(
                "loadAd",
                "loadThirdPartyMediatedAd",
                "showFullscreenAd",
            ),
            "Lcom/applovin/impl/mediation/ads/MaxFullscreenAdImpl;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("showAd", "loadAd"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("showAd", "loadAd"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("showAd", "loadAd"),
            "Lcom/applovin/mediation/ads/MaxAdView;" to setOf("loadAd", "startAutoRefresh"),
            // Hungry Studio direct ad adapters (MAX & AdMob custom events)
            "Lcom/applovin/mediation/adapters/ALHungryAdsMediationAdapter;" to setOf(
                "initialize",
                "loadAdViewAd",
                "loadInterstitialAd",
                "loadRewardedAd",
                "showInterstitialAd",
                "showRewardedAd",
            ),
            "Lcom/applovin/mediation/adapters/HungryExchangeMediationAdapter;" to setOf(
                "initialize",
                "loadAdViewAd",
                "loadInterstitialAd",
                "loadRewardedAd",
                "showInterstitialAd",
                "showRewardedAd",
            ),
            "Lcom/google/ads/mediation/hungryads/AdmobCustomEventInterstitial;" to setOf(
                "loadInterstitialAd",
                "showAd",
            ),
            "Lcom/google/ads/mediation/hungryads/AdmobCustomEventRewarded;" to setOf(
                "loadRewardedAd",
                "showAd",
            ),
            // Google AdMob & Ad Manager
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize"),
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load", "show"),
            "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;" to setOf("load", "show"),
            "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load", "show"),
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load", "show"),
            "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to setOf("load", "show"),
            "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
            // ByteDance Pangle (TikTok Ads)
            "Lcom/bytedance/sdk/openadsdk/api/interstitial/PAGInterstitialAd;" to setOf("loadAd", "show"),
            "Lcom/bytedance/sdk/openadsdk/api/open/PAGAppOpenAd;" to setOf("loadAd", "show"),
            "Lcom/bytedance/sdk/openadsdk/api/reward/PAGRewardedAd;" to setOf("loadAd", "show"),
            // Unity Ads
            "Lcom/unity3d/ads/UnityAds;" to setOf("load", "show"),
            // IronSource
            "Lcom/ironsource/mediationsdk/IronSource;" to setOf(
                "showInterstitial",
                "loadInterstitial",
                "showRewardedVideo",
                "loadRewardedVideo",
            ),
            // InMobi
            "Lcom/inmobi/ads/InMobiInterstitial;" to setOf("load", "loadAdUnit", "show"),
            "Lcom/inmobi/ads/InMobiBanner;" to setOf("load"),
            // Vungle / Liftoff
            "Lcom/vungle/ads/BaseFullscreenAd;" to setOf("load", "play"),
            "Lcom/vungle/ads/VungleBannerView;" to setOf("load"),
            "Lcom/vungle/ads/BannerAd;" to setOf("load"),
            // Meta / Facebook Audience Network
            "Lcom/facebook/ads/AdView;" to setOf("loadAd"),
            "Lcom/facebook/ads/InterstitialAd;" to setOf("loadAd", "show"),
            "Lcom/facebook/ads/RewardedVideoAd;" to setOf("loadAd", "show"),
            "Lcom/facebook/ads/RewardedInterstitialAd;" to setOf("loadAd", "show"),
            "Lcom/facebook/ads/NativeAdBase;" to setOf("loadAd", "downloadMedia"),
            "Lcom/facebook/ads/NativeAdsManager;" to setOf("loadAds"),
            // Bigo Ads
            "Lsg/bigo/ads/api/InterstitialAd;" to setOf("show"),
            "Lsg/bigo/ads/api/SplashAd;" to setOf("show", "showInAdContainer"),
            // Moloco
            "Lcom/moloco/sdk/internal/unity_bridge/MolocoUnityPlugin;" to setOf(
                "initializeSdk",
                "loadInterstitial",
                "showInterstitial",
            ),
        )

        for ((classType, methodNames) in trueStubs) {
            val mutableClass = mutableClassDefByOrNull(classType) ?: continue
            for (method in mutableClass.methods) {
                if (method.returnType == "Z" && method.name in methodNames &&
                    (method.implementation?.registerCount ?: 0) >= 1
                ) {
                    method.addInstructions(
                        0,
                        """
                            const/4 v0, 0x1
                            return v0
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            }
        }
        for ((classType, methodNames) in falseStubs) {
            val mutableClass = mutableClassDefByOrNull(classType) ?: continue
            for (method in mutableClass.methods) {
                if (method.returnType == "Z" && method.name in methodNames &&
                    (method.implementation?.registerCount ?: 0) >= 1
                ) {
                    method.addInstructions(
                        0,
                        """
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            }
        }
        for ((classType, methodNames) in voidStubs) {
            val mutableClass = mutableClassDefByOrNull(classType) ?: continue
            for (method in mutableClass.methods) {
                if (method.returnType == "V" && method.name in methodNames && method.implementation != null) {
                    method.addInstructions(0, "return-void")
                    patchedCount++
                }
            }
        }
        check(patchedCount > 0) { "Block Blast Remove ads: no ad methods matched" }
    }
}
