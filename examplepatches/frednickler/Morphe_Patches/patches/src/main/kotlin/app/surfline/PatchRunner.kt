package app.surfline

import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec
import app.surfline.patches.premium.surflinePremiumPatch
import app.surfline.patches.shared.Constants.PACKAGE_NAME

/**
 * Local standalone patch runner for **Surfline** (`com.surfline.android`).
 *
 * Run via:
 *   ./gradlew :patches:runSurflinePatchRunner
 * or the all-in-one script:
 *   ./scripts/patch-app.sh surfline --install
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "surfline",
            displayName = "Surfline",
            packageName = PACKAGE_NAME,
            patches = setOf(surflinePremiumPatch),
        ),
        args = args,
    )
}
