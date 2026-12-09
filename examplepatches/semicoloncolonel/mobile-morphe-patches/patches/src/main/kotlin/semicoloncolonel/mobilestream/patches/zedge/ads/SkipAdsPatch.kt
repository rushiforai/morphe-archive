package semicoloncolonel.mobilestream.patches.zedge.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.zedge.pairip.disablePairipVmCheckPatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Skip ads (Zedge 9.46.1).
//
// Zedge mediates ads through XMediator (etermax / X3M Ads) over AppLovin MAX.
// Each ad format is a separate XMediator api class with its own load()/show():
// Interstitial, AppOpen, Banner, Native (and MREC via Banner), plus Rewarded.
//
// This neutralises load() on the FORCED formats — Interstitial (AdFormat
// FULLSCREEN), AppOpen, Banner, Native/MREC — so those ads never become ready:
// Zedge then takes its normal "no ad" path (it makes no ad request and shows no
// ad), which avoids the show-callback stalls that no-op'ing show() would cause.
//
// Rewarded is a separate class and is NOT touched. Zedge's rewarded ads grant
// paid things — AI-generator prompts, an ad-free preview of a premium item,
// parallax unlocks, and credits — so removing or short-circuiting them would
// unlock paid content. They keep their real loaders and work exactly as before.
// The Zedge+ ad-free entitlement is likewise untouched: this removes the ads you
// are shown, it does not grant the paid tier.
// ─────────────────────────────────────────────────────────────────────────────

private val FORCED_FORMAT_CLASSES = setOf(
    "Lcom/etermax/xmediator/core/api/Interstitial;",
    "Lcom/etermax/xmediator/core/api/AppOpen;",
    "Lcom/etermax/xmediator/core/api/Banner;",
    "Lcom/etermax/xmediator/core/api/Native;",
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the app-open ad, the interstitials, and the banner and native ads. Keeps rewarded ads.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    // The app cannot run without the Pairip bypass, so ads can only be skipped
    // once that is in place.
    dependsOn(disablePairipVmCheckPatch)

    execute {
        val present = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type in FORCED_FORMAT_CLASSES) present += classDef.type
        }
        check(present.isNotEmpty()) { "No XMediator forced-format classes found" }
        present.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                // Both load() and load(CustomProperties) return void; neutralise
                // every load on the forced-format classes. Rewarded is excluded.
                if (method.name == "load" && method.returnType == "V") {
                    method.addInstructions(0, "return-void")
                }
            }
        }
    }
}
