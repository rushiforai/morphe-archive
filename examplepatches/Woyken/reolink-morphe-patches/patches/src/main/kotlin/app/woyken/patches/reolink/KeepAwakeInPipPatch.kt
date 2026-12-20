package app.woyken.patches.reolink

import app.morphe.patcher.patch.resourcePatch

private const val PIP_LAYOUT = "res/layout/player_picture_in_picture_activity_layout.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * The PiP activity is a dedicated Activity with its own tiny layout. Marking
 * the root view keepScreenOn makes Android hold FLAG_KEEP_SCREEN_ON for as
 * long as the floating window is attached, so the phone no longer times out
 * and locks while the PiP window is open.
 */
@Suppress("unused")
val keepAwakeInPip = resourcePatch(
    name = "Keep awake in PiP",
    description = "Prevents the screen from timing out while the picture-in-picture window exists.",
    default = true,
) {
    compatibleWith(REOLINK)

    execute {
        document(PIP_LAYOUT).use { document ->
            val root = document.documentElement
            root.setAttributeNS(ANDROID_NS, "android:keepScreenOn", "true")
        }
    }
}
