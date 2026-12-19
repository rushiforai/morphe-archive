package app.template.patches.wenote.ads

import app.morphe.patcher.Fingerprint

// WeNote's single "should display ad" gate: a static ()Z that returns false for ad-free buyers, then
// asks Remote Config "ads_enabled_key_v3" and the launch count/first-launch duration thresholds
// ("ads_activity_launched_count_key", "ads_app_first_launched_duration_key"). The main screen's
// banner, native and interstitial paths all ask it first. The class is R8-renamed, so the
// Remote Config key is the anchor (the only method holding it).
internal object ShouldDisplayAdFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("ads_enabled_key_v3", "ads_activity_launched_count_key", "ads_app_first_launched_duration_key"),
)
