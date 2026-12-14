package app.stabmag

import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec
import app.stabmag.patches.premium.stabMagPremiumPatch
import app.stabmag.patches.shared.Constants.PACKAGE_NAME

/**
 * Local standalone patch runner for **Stab Premium / StabMag** (`com.maz.combo3891`).
 *
 * Run via:
 *   ./gradlew :patches:runStabMagPatchRunner
 * or the all-in-one script:
 *   ./scripts/patch-app.sh stabmag --install
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "stabmag",
            displayName = "Stab Premium",
            packageName = PACKAGE_NAME,
            patches = setOf(stabMagPremiumPatch),
        ),
        args = args,
    )
}
