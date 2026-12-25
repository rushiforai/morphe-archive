package app.template.patches.fctv33

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * fctv33 3.0.324 — turn the app's own ad switch off.
 *
 * Tapping a stream runs `hb/d.onClick -> PlayerActivity.i(callback) -> AdMavenManager.
 * showPlayerInterstitial`, which renders a full-screen Mintegral interstitial (the golden slot
 * creatives and the ৳-balance crash game in the recording). Every one of those paths asks
 * `ADManager.isEnableAD()` first and bails when it says no:
 *
 *     showPlayerInterstitial      isSdkSupported -> isEnableAD -> isConfigValid -> isFrequencyCapped -> show
 *     preloadPlayerInterstitial   isSdkSupported -> isEnableAD -> load
 *     DirectLinkManager.handleAds isEnableAD -> ... or callback(false)
 *
 * `isEnableAD()` is three instructions reading one boolean, `enabledAD`, which `disableAD()` clears
 * for a user whose activation succeeded. So this is the app's own paid-user path rather than a
 * broken build: the callback still fires, the player still receives `false`, and playback proceeds
 * exactly as it does for a licensed user.
 *
 * Making the switch read `false` covers the interstitial, the preload, and the DirectLink ad in one
 * edit. The bundled ad bridge (`Lb2/...`) is not touched: it only ever shows what it has already
 * loaded, and loading stops at this same gate.
 */
@Suppress("unused")
val fctv33RemoveAdsPatch = bytecodePatch(
    name = "Remove stream ads",
    description = "Stops the full-screen ad that appears when you tap a stream. " +
        "Playback is not affected, videos start straight away.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV33)

    execute {
        val switchMethod = AdSwitchFingerprint.method

        // Idempotency first: once the body has been replaced the shape check below no longer applies,
        // and re-applying a bundle to its own output is a normal workflow.
        if (switchMethod.returnsBooleanLiteral(0)) {
            println("fctv33: ad switch already off — nothing to do.")
            return@execute
        }

        // ---- guard 1: the switch is still the switch -------------------------------------------
        //
        // Stock is exactly `iget-boolean v0, v1, ADManager->enabledAD:Z` / `return v0`. If it has
        // grown a body, this is no longer a plain field read and forcing `false` might skip work the
        // app expects to happen.
        val switchBody = switchMethod.implementation?.instructions?.toList().orEmpty()
        val readsEnabledAd = switchBody.size == 2 &&
            switchBody[0].let { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                ref != null && ref.definingClass == AD_MANAGER_CLASS && ref.name == "enabledAD"
            }
        if (!readsEnabledAd) {
            throw PatchException(
                "ADManager->isEnableAD is no longer a bare read of ADManager->enabledAD " +
                    "(${switchBody.size} instructions). Re-audit before forcing it to false.",
            )
        }

        // ---- guard 2: nothing else shows a player ad -------------------------------------------
        //
        // A second, ungated path would make this patch look effective while the recording still
        // shows an ad. Count the call sites rather than assume: showPlayerInterstitial must have the
        // two player callers the report found (phone + TV), and handleAds the one.
        val showInterstitialCallers = mutableListOf<String>()
        val handleAdsCallers = mutableListOf<String>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val body = method.implementation?.instructions ?: continue
                for (insn in body) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val where = "${classDef.type}->${method.name}"
                    if (ref.definingClass == AD_MAVEN_MANAGER_CLASS && ref.name == "showPlayerInterstitial") {
                        if (where !in showInterstitialCallers) showInterstitialCallers += where
                    }
                    if (ref.definingClass == DIRECT_LINK_MANAGER_CLASS && ref.name == "handleAds") {
                        if (where !in handleAdsCallers) handleAdsCallers += where
                    }
                }
            }
        }
        if (showInterstitialCallers.size != 2) {
            throw PatchException(
                "Expected 2 showPlayerInterstitial callers (phone + TV player), found " +
                    "${showInterstitialCallers.size}: $showInterstitialCallers. An ad path has moved.",
            )
        }
        if (handleAdsCallers.isEmpty()) {
            throw PatchException(
                "DirectLinkManager->handleAds has no caller; the DirectLink ad path has moved. Re-audit.",
            )
        }
        println("fctv33: ad switch off covers showPlayerInterstitial <= $showInterstitialCallers")

        // Both manager fingerprints are resolved so that a build where these classes were renamed or
        // restructured fails here, by name, instead of silently patching a switch nothing reads.
        PlayerInterstitialFingerprint.method
        DirectLinkAdsFingerprint.method

        // ---- the patch -------------------------------------------------------------------------
        // `const/4 v0, 0x0` / `return v0`, in place of the field read. Frame: p0 = this, v0 = local.
        val mutableManager = mutableClassDefBy(AD_MANAGER_CLASS)
        val mutableSwitch = mutableManager.methods.firstOrNull { candidate ->
            candidate.name == switchMethod.name &&
                candidate.parameterTypes == switchMethod.parameterTypes
        } ?: throw PatchException("ADManager->isEnableAD is not mutable in this build.")
        mutableSwitch.replaceWithCleanBody(
            owner = mutableManager,
            registerCount = 2,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """,
        )

        println(
            "fctv33: ads disabled — isEnableAD() now returns false " +
                "(interstitial, preload and DirectLink all read it).",
        )
    }
}
