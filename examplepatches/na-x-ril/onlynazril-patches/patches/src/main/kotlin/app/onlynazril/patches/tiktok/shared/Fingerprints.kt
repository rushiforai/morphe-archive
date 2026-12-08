package app.onlynazril.patches.tiktok.shared

import app.morphe.patcher.Fingerprint

/**
 * Anchors more than one feature needs, written once.
 *
 * A shape two patches carry separately drifts: one picks up a filter, the other keeps matching the
 * old shape, and the build where that matters is the one nobody re-checked.
 */

/**
 * The feed cell's root touch dispatch.
 *
 * It owns the long-press speed-up gesture, so a touch that started on a name has to be taken around
 * it rather than merely consumed by the child. The cell root and the framework method are both
 * real-named, and `dispatchTouchEvent` is the framework's own, so neither half moves.
 */
internal val FeedCellTouchDispatchFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/VideoViewCellRootView;",
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

/**
 * Where an activity result comes back: the foundation activity delivers every one through its own
 * `onActivityResult`, and the activities the Tweaks screen lives in inherit it.
 *
 * The name is a ByteDance foundation class, which keeps it across builds, and the signature is the
 * framework's own, so neither half of the anchor moves.
 */
internal val BaseActivityOnActivityResultFingerprint = Fingerprint(
    definingClass = "Lcom/bytedance/ies/foundation/activity/BaseActivity;",
    name = "onActivityResult",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    returnType = "V",
    custom = { method, _ -> method.implementation != null },
)

/**
 * The process's Application. Real-named (`AwemeHostApplication`) and read straight from the
 * manifest, so it is the earliest reliable place to install an extension hook.
 *
 * Shared by the handle patch, which stashes the Context, and the refresh-rate patch, which
 * registers its activity lifecycle callback.
 */
internal val ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/app/host/AwemeHostApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)
