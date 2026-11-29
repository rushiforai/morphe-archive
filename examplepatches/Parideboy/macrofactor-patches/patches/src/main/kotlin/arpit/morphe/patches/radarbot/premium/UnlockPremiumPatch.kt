package arpit.morphe.patches.radarbot.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.fix.changepackageinstaller.changePackageInstallerPatch
import arpit.morphe.patches.radarbot.shared.Constants.COMPATIBILITY_RADARBOT

/**
 * Early return for the premium getter: `true`, unconditionally.
 *
 * Injected at index 0, so the `r[1] || r[2]` licence test behind it is dead code. The
 * method is a static with no parameters and `.locals 4`, so `v0` is free to clobber.
 */
private const val PREMIUM_TRUE_BLOCK = """
    const/4 v0, 0x1
    return v0
"""

/**
 * Unlocks Radarbot premium on 9.35.9.
 *
 * Every premium gate in the app funnels through this one getter (map layers, offline maps,
 * ad removal, speed-camera extras), so forcing it also drops the paywall banners.
 *
 * No root needed: 9.35.9 ships no PairIP/attestation layer, so a re-signed build runs as
 * installed. The installer spoof is kept only so the build still reports itself as a Play
 * Store install, which the licence banner reads.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all premium features.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RADARBOT)

    dependsOn(changePackageInstallerPatch())

    execute {
        val premiumGetter = PremiumGetterFingerprint.matchOrNull()?.method
            ?: throw PatchException(
                "Premium getter not found — unsupported Radarbot build. Only 9.35.9 " +
                    "is supported; 9.35.29 is PairIP-shielded and cannot be patched."
            )

        premiumGetter.addInstructions(0, PREMIUM_TRUE_BLOCK)
    }
}
