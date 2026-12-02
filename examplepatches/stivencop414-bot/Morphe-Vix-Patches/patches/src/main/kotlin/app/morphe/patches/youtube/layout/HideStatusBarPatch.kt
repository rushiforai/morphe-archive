package app.morphe.patches.youtube.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.keepViewHidden
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SLIM_STATUS_BAR_DESCRIPTOR = "Lcom/google/android/libraries/youtube/slimstatusbar/SlimStatusBar;"

/**
 * `SlimStatusBar` is the in-app status bar header rendered above the watch/feed UI.
 *
 * Observed in 21.46.523 and 21.46.524: a `LinearLayout` subclass with four constructors and
 * `a(I)` / `b(CharSequence)` setters plus `onFinishInflate()`. The fingerprint only locates
 * the class.
 *
 * Hiding is done by keeping the view `GONE` rather than removing the class,
 * because other UI code holds a reference to it.
 */
internal object SlimStatusBarInflateFingerprint : Fingerprint(
    definingClass = SLIM_STATUS_BAR_DESCRIPTOR,
    name = "onFinishInflate",
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val hideStatusBarPatch = patch(
    name = "Hide in-app status bar",
    description = "Collapses the `SlimStatusBar` header so the in-app status bar takes no vertical space.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // `View.GONE` on the component itself, also when the app shows it again later. The view
        // stays attached, so callers that hold a reference keep working.
        SlimStatusBarInflateFingerprint.classDef.keepViewHidden()
    }
}