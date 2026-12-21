package app.template.patches.viaplay.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// VPPlayerActivity keeps its name (it is in the manifest). onCreate ends with
// isTablet ? setRequestedOrientation(UNSPECIFIED) : setRequestedOrientation(SENSOR_LANDSCAPE).
internal object PlayerActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/viaplay/android/vc2/activity/player/VPPlayerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("VPPlayerActivity.onCreate()"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "setRequestedOrientation"),
    ),
)

// The player's "VPTveCellFragment" (obfuscated class) asks its activity for the same orientation
// again in Fragment.onCreate, after reading the "bundle.pop.fragment" argument.
internal object TveCellFragmentCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("bundle.pop.fragment"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "setRequestedOrientation"),
    ),
)
