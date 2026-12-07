package org.ungoogled.patches.wyn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val googleLoadMethods = listOf(
    "loadAdManagerBannerAd", "loadAdManagerInterstitialAd", "loadAppOpenAd", "loadBannerAd",
    "loadFluidAd", "loadInterstitialAd", "loadNativeAd", "loadRewardedAd", "loadRewardedInterstitialAd",
)

private const val MAX_PLUGIN = "Lcom/applovin/applovin_max/AppLovinMAX;"
private const val MAX_WIDGET = "Lcom/applovin/applovin_max/AppLovinMAXAdViewWidget;"
private const val MAX_NATIVE = "Lcom/applovin/applovin_max/AppLovinMAXNativeAdView;"
private const val MAX_VIEW = "Lcom/applovin/mediation/ads/MaxAdView;"

@Suppress("unused")
val wynNoAdsPatch = bytecodePatch(
    name = "WYN No Ads",
    description = "Stops Google Mobile Ads and AppLovin ad requests. Rewarded ads are unavailable.",
    default = false,
) {
    compatibleWith(wynCompatibility)

    execute {
        val googleHandler = mutableClassDefBy("Lao/x0;").methods.singleOrNull {
            it.name == "onMethodCall" && it.parameterTypes.map(CharSequence::toString) == listOf("Ltm/p;", "Ltm/r;")
        } ?: throw PatchException("WYN Google ads channel was not found")
        if ((googleHandler.implementation?.registerCount ?: 0) < 13) {
            throw PatchException("Unexpected WYN Google ads handler layout")
        }

        val matchLoadMethod = googleLoadMethods.joinToString("\n") { method ->
            """
                const-string v2, "$method"
                invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                if-nez v2, :block_ad
            """.trimIndent()
        }
        // Deliver the plugin's normal asynchronous load failure without creating an ad or granting rewards.
        googleHandler.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p1
                iget-object v1, v0, Ltm/p;->a:Ljava/lang/String;
                $matchLoadMethod
                goto :normal_call
                :block_ad
                move-object/from16 v3, p0
                iget-object v3, v3, Lao/x0;->b:Loh/f;
                if-eqz v3, :normal_call
                const-string v4, "adId"
                invoke-virtual {v0, v4}, Ltm/p;->a(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v4
                instance-of v2, v4, Ljava/lang/Integer;
                if-eqz v2, :normal_call
                check-cast v4, Ljava/lang/Integer;
                invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I
                move-result v4
                new-instance v5, Lao/h;
                const/4 v6, 0x3
                const-string v7, "com.google.android.gms.ads"
                const-string v8, "Ad unavailable"
                const/4 v9, 0x0
                invoke-direct {v5, v6, v7, v8, v9}, Lao/h;-><init>(ILjava/lang/String;Ljava/lang/String;Lao/j;)V
                invoke-virtual {v3, v4, v5}, Loh/f;->F(ILao/h;)V
                move-object/from16 v0, p2
                check-cast v0, Lsm/g;
                const/4 v1, 0x0
                invoke-virtual {v0, v1}, Lsm/g;->a(Ljava/lang/Object;)V
                return-void
            """,
            ExternalLabel("normal_call", 0),
        )

        val max = mutableClassDefBy(MAX_PLUGIN)
        for (name in listOf("loadAppOpenAd", "loadInterstitial", "loadRewardedAd")) {
            val method = max.methods.singleOrNull {
                it.name == name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            } ?: throw PatchException("WYN AppLovin $name was not found")
            method.addInstructions(0, "return-void")
        }
        for (type in listOf(MAX_PLUGIN, MAX_WIDGET, MAX_NATIVE)) {
            var removedLoads = 0
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions ?: continue
                for ((index, instruction) in instructions.withIndex()) {
                    val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (target.returnType != "V" || target.name !in listOf("loadAd", "startAutoRefresh")) continue
                    if (target.definingClass != MAX_VIEW &&
                        target.definingClass != "Lcom/applovin/mediation/nativeAds/MaxNativeAdLoader;") continue
                    method.replaceInstruction(index, "nop")
                    if (target.name == "loadAd") removedLoads++
                }
            }
            if (removedLoads == 0) throw PatchException("WYN AppLovin ad-view load was not found in $type")
        }
    }
}
