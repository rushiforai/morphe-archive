package app.intothedead2

import app.intothedead2.patches.ads.intoTheDead2AdsPatch
import app.intothedead2.patches.billing.intoTheDead2FreeIapPatch
import app.intothedead2.patches.il2cpp.INTO_THE_DEAD_2_NATIVE_ANCHORS
import app.intothedead2.patches.il2cpp.INTO_THE_DEAD_2_NATIVE_LIB
import app.intothedead2.patches.il2cpp.playCoreBypassPatch
import app.intothedead2.patches.shared.Constants.PACKAGE_NAME
import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec

/**
 * Zero-hardcode local patch runner for **Into the Dead 2** (`com.pikpok.dr2.play`).
 *
 * Usage:
 *   `./gradlew :patches:runIntoTheDead2PatchRunner`
 *   `./gradlew :patches:runIntoTheDead2PatchRunner -Pinput=/path/to/bundle.zip`
 *   `./scripts/patch-app.sh intothedead2 [--install]`
 *
 * Defaults to reading the original XAPK/ZIP from `apps/intothedead2/apks/` and writing
 * unsigned patched splits to `apps/intothedead2/output/unsigned/`.
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "intothedead2",
            displayName = "Into the Dead 2",
            packageName = PACKAGE_NAME,
            patches = setOf(
                intoTheDead2AdsPatch,
                intoTheDead2FreeIapPatch,
                playCoreBypassPatch,
            ),
            nativeLibPath = INTO_THE_DEAD_2_NATIVE_LIB,
            nativeAnchors = INTO_THE_DEAD_2_NATIVE_ANCHORS,
        ),
        args = args,
    )
}
