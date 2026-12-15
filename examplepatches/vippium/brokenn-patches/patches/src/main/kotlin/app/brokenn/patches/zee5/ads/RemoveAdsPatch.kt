package app.brokenn.patches.zee5.ads

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.flagFingerprint
import app.brokenn.patches.zee5.shared.returnBoxed
import app.brokenn.patches.zee5.shared.returnFalse
import app.brokenn.patches.zee5.shared.returnNull
import app.brokenn.patches.zee5.shared.returnVoid
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val VIEW_GONE = 0x8

// Remote-config flag keys forced FALSE to disable ad delivery server-side.
private val adFeatureKeys = listOf(
    "feature_enable_ads_on_consumption_live",
    "carousel_video_companion_adview",
    "should_enable_app_exit_display_ad",
    "should_enable_app_exit_display_banner_ads",
    "feature_is_clevertap_native_display",
    "feature_seekbar_with_ad_cue_enabled",
)

// Ad source getters → return null (no ad content fetched).
private val nullAdSources: List<Fingerprint> = listOf(
    AdTagUrlFingerprint, VideoAdTagFingerprint, SplashAdTagFingerprint,
    AppExitAdTagFingerprint, MastheadAdsFingerprint,
    MastheadImageFingerprint, MastheadVideoFingerprint,
    NativeTagsAdsFingerprint, InterstitialAdsFingerprint,
    DisplayAdsKeyValueFingerprint,
    AdDetailsVideoAdsFingerprint, AdDetailsCompanionAdsFingerprint,
    AdDetailsNativeCarouselFingerprint, AdDetailsOverlayAdsFingerprint,
    AdDetailsZasPromoAdsFingerprint, AdDetailsPreRollDaiUrlFingerprint,
)

// Ad slot view methods → erase (void) to prevent rendering.
private val removedAdSlots = listOf(PlayerAdBannerFingerprint, CleverTapNudgeComposableFingerprint)

// On attach hook: scan for updateAdContainer calls → insert setVisibility(GONE).
private fun Fingerprint.hideAdContainerAtAttach() = runCatching {
    val instructions = method.implementation?.instructions?.toList() ?: return@runCatching
    instructions.indices.reversed().forEach { index ->
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@forEach
        if (ref.name != "updateAdContainer\$mediaplayer") return@forEach
        val afterCall = if (instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT) index + 2 else index + 1
        method.addInstructions(afterCall, listOf(
            BuilderInstruction31i(Opcode.CONST_16, 5, VIEW_GONE),
            BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 4, 5, 0, 0, 0,
                ImmutableMethodReference("Landroid/view/View;", "setVisibility", listOf("I"), "V")),
        ))
    }
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Removes all ads including banner, interstitial, video, and app open ads.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        nullAdSources.forEach { it.returnNull() }
        removedAdSlots.forEach { it.returnVoid() }
        adFeatureKeys.forEach { flagFingerprint(it).returnBoxed(false) }
        AdsVisibilityFingerprint.returnBoxed(false)
        OverlayAdsVisibleFingerprint.returnFalse()
        ShowInterstitialFingerprint.returnFalse()
        PlaybackViewAttachFingerprint.hideAdContainerAtAttach()
    }
}
