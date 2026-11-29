package semicoloncolonel.mobilestream.patches.straitstimes.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.straitstimes.shared.Constants

// The Straits Times 11.11.0 is a Flutter app. On launch it loads a Google Ad
// Manager interstitial through its publisher's plugin, com.sph.flutter_sph_ads,
// and shows it full screen with a close button. The load callback reports
// success to Flutter whether the ad shows (onAdLoaded) or fails (onAdFailedTo
// Load), so the app continues either way. Removing the InterstitialAd.show call
// leaves the ad loaded but never displayed, and the launch proceeds as if no ad
// filled.

private const val INTERSTITIAL = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;"
private const val SPH_ADS = "Lcom/sph/flutter_sph_ads/"

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the full-screen ad The Straits Times shows on launch.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        var removed = 0
        forEachMatchingMethod(
            { it.type.startsWith(SPH_ADS) },
            { method ->
                method.implementation?.instructions?.any {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass == INTERSTITIAL && reference.name == "show"
                } == true
            },
        ) { method ->
            val indices = method.implementation!!.instructions.withIndex().filter {
                val reference = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == INTERSTITIAL && reference.name == "show"
            }.map { it.index }
            // Remove back to front so earlier indices stay valid.
            indices.sortedDescending().forEach { method.removeInstruction(it) }
            removed += indices.size
        }
        if (removed == 0) throw PatchException("The Straits Times interstitial show() call not found")
    }
}
