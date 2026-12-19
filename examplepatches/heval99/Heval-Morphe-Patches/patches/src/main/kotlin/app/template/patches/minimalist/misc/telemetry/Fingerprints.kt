package app.template.patches.minimalist.misc.telemetry

import app.morphe.patcher.Fingerprint

// Mixpanel and Branch are R8-renamed in this app, so both are found by their library strings.

// Mixpanel PersistentIdentity.readOptOutFlag(token): loads "opt_out_<token>" from its preferences
// into the cached opt-out Boolean. MixpanelAPI.hasOptedOutTracking() is its only caller.
internal object MixpanelOptOutReaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Cannot read opt out flag from sharedPreferences.", "opt_out_"),
)

// Branch SDK constructor (Branch(Context)): loads the tracking-state flag from the public
// "bnc_tracking_state" preference key into the tracking-state object.
internal object BranchTrackingStateFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("bnc_tracking_state"),
    custom = { method, _ -> method.name == "<init>" && method.parameterTypes.size == 1 },
)
