package app.asr

import app.asr.patches.premium.asrProAndPrivacyPatch
import app.asr.patches.shared.Constants.PACKAGE_NAME
import app.shared.LocalPatchRunner
import app.shared.LocalPatchSpec

/**
 * Local standalone patch runner for **ASR Voice Recorder** (`com.nll.asr`).
 *
 * Run via:
 *   ./gradlew :patches:runAsrPatchRunner
 * or the all-in-one script:
 *   ./scripts/patch-app.sh asr --install
 */
fun main(args: Array<String>) {
    LocalPatchRunner.run(
        spec = LocalPatchSpec(
            appKey = "asr",
            displayName = "ASR Voice Recorder",
            packageName = PACKAGE_NAME,
            patches = setOf(asrProAndPrivacyPatch),
        ),
        args = args,
    )
}
