package app.morphe.patches.vix.ads

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly

@Suppress("unused")
val hideUpNextUpsellPatch = patch(
    name = "Hide Up-Next upsell",
    description = "Hides the ViX Premium promotional Up-Next overlay card shown at the end of playback. " +
        "Does not unlock subscription-gated content.",
    default = false,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.vix())

    execute {
        UpNextUpsellShowFingerprint.method.returnEarly()
        TvUpNextUpsellShowFingerprint.method.returnEarly()
    }
}
