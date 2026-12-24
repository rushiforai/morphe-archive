package semicoloncolonel.mobilestream.patches.groupon.misc

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.groupon.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle
import semicoloncolonel.mobilestream.patches.shared.misc.disableExpoUpdatesPatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn

// ─────────────────────────────────────────────────────────────────────────────
// Hide pop-ups.
//
// Groupon draws its in-app rate-us card as a Hermes component. The "popUps"
// option makes it render nothing:
//
//   InAppReviewSection   the "Enjoying Groupon?" card that opens Google Play's
//                        in-app review sheet.
//
// Expo updates are turned off so that the patched bundle stays in use
// (DisableExpoUpdatesPatch).
// ─────────────────────────────────────────────────────────────────────────────

private val hidePopupsInBundlePatch = rawResourcePatch {
    execute {
        if (!isOptionOn(hidePromptsAndPopupsPatch, "popUps")) return@execute
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        bundle.returnAtStart("InAppReviewSection", HermesBundle.Value.NULL)
        file.writeBytes(bundle.toByteArray())
    }
}

// Part of hidePromptsAndPopupsPatch: runs only when its "popUps" option is on.
internal val hidePopupsPatch = resourcePatch {
    dependsOn(hidePopupsInBundlePatch, requireNativeLibsPatch, disableExpoUpdatesPatch)
}
