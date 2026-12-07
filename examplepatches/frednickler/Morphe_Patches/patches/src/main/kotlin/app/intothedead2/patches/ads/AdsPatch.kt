package app.intothedead2.patches.ads

import app.intothedead2.patches.shared.Constants.COMPATIBILITY_INTO_THE_DEAD_2
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.util.cloneMutable
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField

/**
 * **Into the Dead 2 — Instant Ad Rewards & Interstitial Ad Kill**
 *
 * Combines two complementary ad bypasses in a single patch:
 *
 * ### Part 1 — Instant Rewarded Video Grants (LevelPlay Unity Bridge)
 * 1. `RewardedAd.isAdReady()` returns `true`; `RewardedAd.isPlacementCapped(String)` returns `false`.
 * 2. Adds a private field `mUnityRewardedAdListener` to `RewardedAd` and captures the C# proxy
 *    inside `setupRewardedListener(...)`.
 * 3. `RewardedAd.loadAd()` immediately invokes `onAdLoaded("{}")` on the stored listener.
 * 4. `RewardedAd.showAd(placement)` looks up the live `LevelPlayReward` via `getReward(placement)`
 *    (falling back to `LevelPlayReward(placement, 1)` if null), builds `{"placementName":"<p1>"}`,
 *    and fires `onAdDisplayed` -> `onAdRewarded` -> `onAdClosed` without loading or playing video.
 *    If the listener was never captured, execution falls through cleanly to the original method body.
 *
 * ### Part 2 — Interstitial / Startup Ad Kill (LevelPlay + Tapjoy + Meta)
 * 1. **LevelPlay `InterstitialAd`**: Captures the C# proxy in `setupInterstitialListener(...)`, and
 *    in `showAd(placement)` immediately fires `onAdDisplayed` + `onAdClosed` so Unity never stalls.
 *    *(Updated for v1.89.0: callback renamed from `onAdOpened` to `onAdDisplayed`.)*
 * 2. **Tapjoy `TJPlacement.showContent()`**: Reads the obfuscated listener field `b` (since
 *    `getListener()` was stripped in v1.89.0), notifies `onContentDismiss(this)`, and returns early.
 * 3. **Meta Audience Network `InterstitialAd.show(...)`**: Both overloads return `false` immediately.
 *
 * ### Register Budgets (verified against v1.89.0 DEX)
 * - `RewardedAd.loadAd`                        `.registers 2` -> `cloneMutable(+2)` -> `4`
 * - `RewardedAd.showAd`                        `.registers 4` -> `cloneMutable(+6)` -> `10`
 * - `RewardedAd.setupRewardedListener`         `.registers 4` -> no expansion needed
 * - `InterstitialAd.setupInterstitialListener` `.registers 4` -> no expansion needed
 * - `InterstitialAd.showAd`                    `.registers 4` -> `cloneMutable(+4)` -> `8`
 * - `TJPlacement.showContent`                  `.registers 4` -> `cloneMutable(+2)` -> `6`
 *
 * See `apps/intothedead2/README.md` for update diagnostics when LevelPlay or Tapjoy SDKs change.
 */
@Suppress("unused")
val intoTheDead2AdsPatch = bytecodePatch(
    name = "AD Instant Rewards",
    description = "Grants rewarded-video rewards instantly and skips interstitial startup ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INTO_THE_DEAD_2)

    execute {
        // ---- Part 1a: Always report rewarded ads as loaded and uncapped. ----
        RewardedAdIsAdReadyFingerprint.method.returnEarly(true)
        RewardedAdIsPlacementCappedFingerprint.method.returnEarly(false)

        // ---- Part 1b: Capture the C# rewarded-ad listener proxy on the bridge instance. ----
        mutableClassDefBy("Lcom/ironsource/unity/androidbridge/RewardedAd;").fields.add(
            ImmutableField(
                "Lcom/ironsource/unity/androidbridge/RewardedAd;",
                "mUnityRewardedAdListener",
                "Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;",
                AccessFlags.PRIVATE.value,
                null,
                null,
                null
            ).toMutable()
        )
        RewardedAdSetupListenerFingerprint.method.addInstructions(
            0, """
            iput-object p1, p0, Lcom/ironsource/unity/androidbridge/RewardedAd;->mUnityRewardedAdListener:Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;
            """.trimIndent()
        )

        // ---- Part 1c: Short-circuit loadAd() to fire onAdLoaded("{}") immediately. ----
        val rewardedLoadAd = RewardedAdLoadAdFingerprint.method.cloneMutable(additionalRegisters = 2)
        mutableClassDefBy(rewardedLoadAd.definingClass).methods.apply {
            remove(RewardedAdLoadAdFingerprint.method)
            add(rewardedLoadAd)
        }
        rewardedLoadAd.addInstructionsWithLabels(
            0, """
            iget-object v0, p0, Lcom/ironsource/unity/androidbridge/RewardedAd;->mUnityRewardedAdListener:Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;
            if-eqz v0, :cond_real
            const-string v1, "{}"
            invoke-interface {v0, v1}, Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;->onAdLoaded(Ljava/lang/String;)V
            return-void
            :cond_real
            nop
            """.trimIndent()
        )

        // ---- Part 1d: Short-circuit showAd(placement) to grant the live reward immediately. ----
        val rewardedShowAd = RewardedAdShowAdFingerprint.method.cloneMutable(additionalRegisters = 6)
        mutableClassDefBy(rewardedShowAd.definingClass).methods.apply {
            remove(RewardedAdShowAdFingerprint.method)
            add(rewardedShowAd)
        }
        rewardedShowAd.addInstructionsWithLabels(
            0, """
            # Retrieve captured C# listener; fall back to original method if unset.
            iget-object v0, p0, Lcom/ironsource/unity/androidbridge/RewardedAd;->mUnityRewardedAdListener:Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;
            if-eqz v0, :cond_real

            # Normalize null placement string to "".
            if-nez p1, :pl_ok
            const-string p1, ""
            :pl_ok
            nop

            # Query the real LevelPlayReward for this placement, falling back to (placement, 1).
            invoke-virtual {p0, p1}, Lcom/ironsource/unity/androidbridge/RewardedAd;->getReward(Ljava/lang/String;)Lcom/unity3d/mediation/rewarded/LevelPlayReward;
            move-result-object v1
            if-nez v1, :has_reward
            new-instance v1, Lcom/unity3d/mediation/rewarded/LevelPlayReward;
            const/4 v2, 0x1
            invoke-direct {v1, p1, v2}, Lcom/unity3d/mediation/rewarded/LevelPlayReward;-><init>(Ljava/lang/String;I)V
            :has_reward
            nop

            # Extract reward name (v2) and amount (v3).
            invoke-virtual {v1}, Lcom/unity3d/mediation/rewarded/LevelPlayReward;->getName()Ljava/lang/String;
            move-result-object v2
            invoke-virtual {v1}, Lcom/unity3d/mediation/rewarded/LevelPlayReward;->getAmount()I
            move-result v3

            # Build adInfo JSON: {"placementName":"<p1>"} so C# adInfo.PlacementName is populated.
            new-instance v4, Ljava/lang/StringBuilder;
            invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V
            const-string v5, "{\"placementName\":\""
            invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v5, "\"}"
            invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v5

            # Dispatch full rewarded lifecycle synchronously.
            invoke-interface {v0, v5}, Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;->onAdDisplayed(Ljava/lang/String;)V
            invoke-interface {v0, v5, v2, v3}, Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;->onAdRewarded(Ljava/lang/String;Ljava/lang/String;I)V
            invoke-interface {v0, v5}, Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;->onAdClosed(Ljava/lang/String;)V
            return-void
            :cond_real
            nop
            """.trimIndent()
        )

        // ---- Part 2a: Kill LevelPlay interstitial ads cleanly via synthetic display+close. ----
        mutableClassDefBy("Lcom/ironsource/unity/androidbridge/InterstitialAd;").fields.add(
            ImmutableField(
                "Lcom/ironsource/unity/androidbridge/InterstitialAd;",
                "mUnityInterstitialAdListener",
                "Lcom/ironsource/unity/androidbridge/IUnityInterstitialAdListener;",
                AccessFlags.PRIVATE.value,
                null,
                null,
                null
            ).toMutable()
        )
        InterstitialAdSetupListenerFingerprint.method.addInstructions(
            0, """
            iput-object p1, p0, Lcom/ironsource/unity/androidbridge/InterstitialAd;->mUnityInterstitialAdListener:Lcom/ironsource/unity/androidbridge/IUnityInterstitialAdListener;
            """.trimIndent()
        )

        val interstitialShowAd = InterstitialAdShowAdFingerprint.method.cloneMutable(additionalRegisters = 4)
        mutableClassDefBy(interstitialShowAd.definingClass).methods.apply {
            remove(InterstitialAdShowAdFingerprint.method)
            add(interstitialShowAd)
        }
        interstitialShowAd.addInstructionsWithLabels(
            0, """
            iget-object v0, p0, Lcom/ironsource/unity/androidbridge/InterstitialAd;->mUnityInterstitialAdListener:Lcom/ironsource/unity/androidbridge/IUnityInterstitialAdListener;
            if-eqz v0, :cond_real
            if-nez p1, :pl_ok
            const-string p1, ""
            :pl_ok
            nop
            new-instance v1, Ljava/lang/StringBuilder;
            invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
            const-string v2, "{\"placementName\":\""
            invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v2, "\"}"
            invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v3
            invoke-interface {v0, v3}, Lcom/ironsource/unity/androidbridge/IUnityInterstitialAdListener;->onAdDisplayed(Ljava/lang/String;)V
            invoke-interface {v0, v3}, Lcom/ironsource/unity/androidbridge/IUnityInterstitialAdListener;->onAdClosed(Ljava/lang/String;)V
            return-void
            :cond_real
            nop
            """.trimIndent()
        )

        // ---- Part 2b: Kill Tapjoy placement display and notify listener (obfuscated field `b`). ----
        val tjShowContent = TJPlacementShowContentFingerprint.method.cloneMutable(additionalRegisters = 2)
        mutableClassDefBy(tjShowContent.definingClass).methods.apply {
            remove(TJPlacementShowContentFingerprint.method)
            add(tjShowContent)
        }
        tjShowContent.addInstructionsWithLabels(
            0, """
            iget-object v0, p0, Lcom/tapjoy/TJPlacement;->b:Lcom/tapjoy/TJPlacementListener;
            if-eqz v0, :cond_no_listener
            invoke-interface {v0, p0}, Lcom/tapjoy/TJPlacementListener;->onContentDismiss(Lcom/tapjoy/TJPlacement;)V
            :cond_no_listener
            return-void
            """.trimIndent()
        )

        // ---- Part 2c: Kill Meta Audience Network interstitial show calls. ----
        MetaInterstitialShowFingerprint.method.returnEarly(false)
        MetaInterstitialShowWithConfigFingerprint.method.returnEarly(false)
    }
}
