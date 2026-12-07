package app.truesurf

import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec
import app.truesurf.patches.billing.TRUE_SURF_NATIVE_ANCHORS
import app.truesurf.patches.billing.TRUE_SURF_NATIVE_LIB
import app.truesurf.patches.billing.trueSurfFreeIapPatch
import app.truesurf.patches.shared.Constants.PACKAGE_NAME

/**
 * Zero-hardcode local patch runner for **True Surf** (`com.trueaxis.truesurf`).
 *
 * Usage:
 *   `./gradlew :patches:runTrueSurfPatchRunner`
 *   `./gradlew :patches:runTrueSurfPatchRunner -Pinput=/path/to/truesurf.apkm`
 *   `./scripts/patch-app.sh truesurf [--install]`
 *
 * Defaults to reading the original APKM (or split APK folder) from `apps/truesurf/apks/` and
 * writing unsigned patched splits to `apps/truesurf/output/unsigned/`.
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "truesurf",
            displayName = "True Surf",
            packageName = PACKAGE_NAME,
            patches = setOf(trueSurfFreeIapPatch),
            nativeLibPath = TRUE_SURF_NATIVE_LIB,
            nativeAnchors = TRUE_SURF_NATIVE_ANCHORS,
        ),
        args = args,
    )
}
