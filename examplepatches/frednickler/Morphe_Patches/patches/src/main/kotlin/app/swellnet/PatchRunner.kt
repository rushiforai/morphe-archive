package app.swellnet

import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec
import app.swellnet.patches.premium.swellnetPremiumPatch
import app.swellnet.patches.shared.Constants.PACKAGE_NAME

/**
 * Zero-hardcode local patch runner for **Swellnet** (`com.app.swellnet`).
 *
 * Usage:
 *   `./gradlew :patches:runSwellnetPatchRunner`
 *   `./gradlew :patches:runSwellnetPatchRunner -Pinput=/path/to/swellnet.xapk`
 *   `./scripts/patch-app.sh swellnet [--install]`
 *
 * Defaults to reading the original XAPK (or base APK) from `apps/swellnet/apks/` and writing
 * unsigned patched splits to `apps/swellnet/output/unsigned/`.
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "swellnet",
            displayName = "Swellnet",
            packageName = PACKAGE_NAME,
            patches = setOf(swellnetPremiumPatch),
        ),
        args = args,
    )
}
