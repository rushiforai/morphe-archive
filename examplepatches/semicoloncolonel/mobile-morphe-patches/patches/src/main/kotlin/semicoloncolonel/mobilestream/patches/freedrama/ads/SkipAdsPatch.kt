package semicoloncolonel.mobilestream.patches.freedrama.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.freedrama.pairip.disablePairipVmPatch
import semicoloncolonel.mobilestream.patches.freedrama.shared.Constants

// Removes the forced ads in FreeDrama: the app-open ad on launch, the
// interstitials between episodes (plain and swipeable), and the native ads in
// the feeds. Ads are mediated by Google AdMob, but the app never requests one
// until its orchestrator has read the matching ad-unit id. Each forced-format
// id getter now returns null, the orchestrator's own "no ad unit" path, so no
// ad is requested and nothing is left in its place. The opt-in "watch to earn
// coins" rewarded ads keep their real ids, so that way to earn coins still
// works and no paid content is unlocked.
@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the app-open ad, the ads between episodes, and the ads in the feeds.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    // The app cannot run without the Pairip bypass, so ads can only be skipped
    // once that is in place.
    dependsOn(disablePairipVmPatch)

    execute {
        val returnNull = "const/4 v0, 0x0\nreturn-object v0"
        listOf(
            AdUnitsInterstitial, AdUnitsSwipeableInterstitial, AdUnitsNative, AdUnitsAppOpen,
            AdUnitIdsInterstitial, AdUnitIdsSwipeableInterstitial, AdUnitIdsNative,
            AdUnitIdsHorizontalInterstitial,
        ).forEach { it.method.addInstructions(0, returnNull) }
    }
}
