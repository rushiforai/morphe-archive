package app.surfforecast

import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec
import app.surfforecast.patches.premium.surfForecastPremiumPatch
import app.surfforecast.patches.shared.Constants.PACKAGE_NAME

/**
 * Local standalone patch runner for **Surf-Forecast** (`com.snowfore.surfforecast.com`).
 *
 * Run via:
 *   ./gradlew :patches:runSurfForecastPatchRunner
 * or the all-in-one script:
 *   ./scripts/patch-app.sh surfforecast --install
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "surfforecast",
            displayName = "Surf-Forecast",
            packageName = PACKAGE_NAME,
            patches = setOf(surfForecastPremiumPatch),
        ),
        args = args,
    )
}
