package app.template.patches.fotmob.misc.live

import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.remoteconfig.remoteConfigOverridesPatch
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

internal val DISABLE_LIVE_MATCH_NOTIFICATION = HevalFeature(
    id = "fotmob.disable_live_match_notification",
    name = "Disable live match notification",
    description = "Turns off the ongoing live match notification.",
    category = FotMobControlsCategory.NOTIFICATIONS,
    default = false,
)

// A Patch settings feature (2026-11-29, 242): off in Manager and in Patch settings until chosen. FotMob
// gates the live-update notification on the Remote Config boolean
// "android_enable_live_update_notifications" (5 readers; at cai.f(Context)Z a false value jumps to
// the "return false" exit before the notification manager is touched). While the switch is on the
// shared Remote Config hook answers false for that key; the patch itself has no hook site, the
// registered switch is what turns the override on.
@Suppress("unused")
val disableLiveMatchNotificationPatch = fotMobControls.featurePatch(
    DISABLE_LIVE_MATCH_NOTIFICATION,
    default = false,
    dependencies = setOf(remoteConfigOverridesPatch),
) {
    // Loud failure when the extension's rule table lost the key.
    classDefBy("Lapp/template/extension/fotmob/RemoteConfigRules;")
}
