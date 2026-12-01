package arpit.morphe.patches.radarbot.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.fix.changepackageinstaller.changePackageInstallerPatch
import arpit.morphe.patches.radarbot.shared.Constants.COMPATIBILITY_RADARBOT

/**
 * Early return for a premium getter: `true`, unconditionally.
 *
 * Injected at index 0, so the licence-array test behind it is dead code. Both getters are
 * static, take no parameters and have spare locals, so `v0` is free to clobber.
 */
private const val PREMIUM_TRUE_BLOCK = """
    const/4 v0, 0x1
    return v0
"""

/**
 * Unlocks Radarbot premium on 9.35.9.
 *
 * Both licence getters are forced, because the app gates different features on different
 * ones (`h()Z` = `r[1] || r[2]`, `j()Z` = "any flag in `r[]`"). Forcing only one produces a
 * build that launches and still shows the paywall.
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
        val getters = listOf(
            "h" to PremiumFlagsFingerprint,
            "j" to PremiumAnyFlagFingerprint,
        ).map { (name, fingerprint) ->
            fingerprint.matchOrNull()?.method ?: throw PatchException(
                "Premium getter $name() not found — unsupported Radarbot build. Only " +
                    "9.35.9 is supported; 9.35.29 is PairIP-shielded and cannot be patched."
            )
        }

        getters.forEach { it.addInstructions(0, PREMIUM_TRUE_BLOCK) }
    }
}
