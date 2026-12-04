package app.template.patches.eyecon.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.neuterAdHooks
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GMA = "Lcom/google/android/gms/ads/"
private const val FB = "Lcom/facebook/ads/"

// GMA preloaders: start(...) reports false, so nothing is preloaded. pollAd is left alone because
// it returns null by itself when nothing was started.
private val GMA_PRELOADERS = listOf(
    "${GMA}interstitial/InterstitialAdPreloader;",
    "${GMA}appopen/AppOpenAdPreloader;",
    "${GMA}rewarded/RewardedAdPreloader;",
)

// Meta Audience Network loads (every concrete void of that name, so loadAd() and the config
// overloads are all covered; abstract declarations are skipped).
private val META_LOAD_HOOKS = mapOf(
    "${FB}AdView;" to setOf("loadAd"),
    "${FB}InterstitialAd;" to setOf("loadAd"),
    "${FB}RewardedVideoAd;" to setOf("loadAd"),
    "${FB}NativeAdBase;" to setOf("loadAd"),
)

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads.",
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // MobileAds.initialize stays untouched (AGENTS.md rule 9): the app calls other MobileAds
        // statics and the mediation adapters expect an initialised SDK, so only the loads are cut.

        // 1. The ad-free phase gate answers true. It guards the app-open, interstitial and rewarded
        // preloader starts and the banner and native builders.
        AdFreePhaseFingerprint.method.returnEarly(true)

        // 2. The popup and after-call ad gate answers true as well.
        PopupAfterCallAdFreeFingerprint.method.returnEarly(true)

        // 3. Google Mobile Ads: every banner, native and full-screen load does nothing.
        neuterAdHooks(GMA_LOAD_HOOKS)

        // 4. Google preloaders (app-open, interstitial, rewarded): start(...) returns false.
        for (owner in GMA_PRELOADERS) {
            val starts = mutableClassDefByOrNull(owner)?.methods
                ?.filter { it.name == "start" && it.returnType == "Z" && it.implementation != null }
                ?: throw PatchException("Disable ads: $owner not found")
            if (starts.isEmpty()) throw PatchException("Disable ads: no concrete $owner->start(...)Z")
            starts.forEach { it.returnEarly(false) }
        }

        // 5. Meta Audience Network loads.
        neuterAdHooks(META_LOAD_HOOKS)

        // 6. Instabridge ads: the loader init and the native load do nothing, and the in-call popup
        // ad entry returns before it builds the ad slot. Nothing waits on a callback from them: the
        // slot is filled only when a queued load completes.
        InstabridgeLoaderInitFingerprint.method.returnEarly()
        InstabridgeLoaderLoadFingerprint.method.returnEarly()
        InCallPopupAdFingerprint.method.returnEarly()

        // 7. Instabridge house ads: the full-screen house ad activity finishes right after
        // super.onCreate. This is safer than neutering its obfuscated launcher, because the
        // activity class is kept (declared in the manifest) and every launch path ends in it.
        val onCreate = mutableClassDefBy(HOUSE_AD_ACTIVITY).methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                it.implementation != null
        } ?: throw PatchException("$HOUSE_AD_ACTIVITY has no onCreate(Bundle)")
        val superCall = onCreate.implementation!!.instructions.indexOfFirst { instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            (instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                call?.name == "onCreate"
        }
        if (superCall < 0) throw PatchException("$HOUSE_AD_ACTIVITY.onCreate does not call super.onCreate")
        onCreate.addInstructionsChecked(
            superCall + 1,
            """
                invoke-virtual/range {p0 .. p0}, Landroid/app/Activity;->finish()V
                return-void
            """,
        )
    }
}
