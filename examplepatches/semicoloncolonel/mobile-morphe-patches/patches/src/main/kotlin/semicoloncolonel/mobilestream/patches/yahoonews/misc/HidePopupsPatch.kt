package semicoloncolonel.mobilestream.patches.yahoonews.misc

import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle
import semicoloncolonel.mobilestream.patches.shared.misc.disableExpoUpdatesPatch
import semicoloncolonel.mobilestream.patches.yahoonews.shared.videoOptOutPatch

// ─────────────────────────────────────────────────────────────────────────────
// Yahoo News 100.1.1 — Hide pop-ups.
//
//   eligibleNow               decides whether the "rate the app" screen opens,
//                             from the remote config and your read count. It
//                             now answers false, so the screen and the Play
//                             review sheet behind it never open.
//   NotificationUpsellBanner  the banners and cards that ask you to turn on
//   NotificationsUpsellCard   notifications.
//   AskScoutTooltip           the Ask Scout tooltip.
//   YouTabReleaseTooltip      the tooltip that introduces the You tab.
//
//   enqueue                   103.0.0 shows its announcements, such as "Don't
//                             Miss Breaking News", the Scout intro, and the
//                             update reminder, from one queue. Nothing is added
//                             to it now. Other functions share the name, so it
//                             is found by the field it reads.
//
// The banners, card, and tooltips render nothing.
// ─────────────────────────────────────────────────────────────────────────────

private const val QUEUE_FIELD = "skippedThisLaunch"

private val hidePopupsInBundlePatch = rawResourcePatch {
    execute {
        if (!isOptionOn(hidePromptsAndPopupsPatch, "popUps")) return@execute
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        bundle.returnAtStart("eligibleNow", HermesBundle.Value.FALSE)
        bundle.returnAtStart("NotificationUpsellBanner", HermesBundle.Value.NULL)
        bundle.returnAtStart("NotificationsUpsellCard", HermesBundle.Value.NULL)
        bundle.returnAtStart("AskScoutTooltip", HermesBundle.Value.NULL)
        bundle.returnAtStart("YouTabReleaseTooltip", HermesBundle.Value.NULL)
        if (bundle.hasString(QUEUE_FIELD)) {
            bundle.returnAtStart("enqueue", QUEUE_FIELD, HermesBundle.Value.UNDEFINED)
        }
        file.writeBytes(bundle.toByteArray())
    }
}

// Part of hidePromptsAndPopupsPatch: runs only when its "popUps" option is on.
internal val hidePopupsPatch = resourcePatch {
    dependsOn(hidePopupsInBundlePatch, disableExpoUpdatesPatch, videoOptOutPatch)
}
