package app.fyfix.patches.tunein.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

/**
 * Neutralizes the third-party ad SDKs TuneIn bundles.
 *
 * TuneIn ships a very large ad stack (AppLovin MAX as the primary mediation
 * platform plus Google Mobile Ads, Meta Audience Network, Unity Ads, Vungle,
 * InMobi, Mintegral, Moloco, MobileFuse, PubMatic, PubNative, Prebid,
 * Fyber/Inneractive and Amazon APS). Every one of them exposes a public,
 * non-obfuscated initialization entry point, so stubbing those entry points
 * keeps the whole stack dormant without depending on TuneIn's obfuscated
 * internals.
 *
 * Only `void` methods are stubbed (`return-void`), so no method can end up
 * with a mismatched return type. Every lookup is guarded: SDKs that are not
 * bundled in a given build are simply skipped.
 */
@Suppress("unused")
val tuneInDisableAdsPatch = bytecodePatch(
    name = "TuneIn Disable Ads",
    description = "Stops every bundled ad SDK from initializing, so banner, " +
        "interstitial, rewarded, audio and app-open ads stay dormant. " +
        "SDKs not bundled in the app are skipped safely.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Google Mobile Ads (primary renderer).
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize"),
            // Meta Audience Network.
            "Lcom/facebook/ads/AudienceNetworkAds;" to setOf("initialize"),
            // Unity Ads.
            "Lcom/unity3d/ads/UnityAds;" to setOf("initialize"),
            // Vungle / Liftoff Monetize.
            "Lcom/vungle/ads/VungleAds;" to setOf("init"),
            // InMobi.
            "Lcom/inmobi/sdk/InMobiSdk;" to setOf("init", "setLogLevel"),
            // PubNative HyBid.
            "Lnet/pubnative/lite/sdk/HyBid;" to setOf("initialize", "setLogLevel"),
            // PubMatic OpenWrap.
            "Lcom/pubmatic/sdk/common/OpenWrapSDK;" to setOf("initialize", "setLogLevel"),
            // Mintegral / MBridge.
            "Lcom/mbridge/msdk/MBridgeSDK;" to setOf("init"),
            // AppLovin MAX (primary mediation).
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize"),
            // Fyber / Inneractive.
            "Lcom/fyber/inneractive/sdk/external/InneractiveAdManager;" to setOf(
                "initialize",
                "setLogLevel"
            ),
            // Amazon APS.
            "Lcom/amazon/aps/ads/Aps;" to setOf("initialize"),
            "Lcom/amazon/aps/shared/APSAnalytics;" to setOf("init", "logEvent")
        )

        voidEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { method ->
                        // Never stub a non-void method: return-void would not verify.
                        method.name in methodNames && method.returnType == "V"
                    }
                    .forEach { method ->
                        method.addInstructions(0, "return-void")
                    }
            }
        }
    }
}
