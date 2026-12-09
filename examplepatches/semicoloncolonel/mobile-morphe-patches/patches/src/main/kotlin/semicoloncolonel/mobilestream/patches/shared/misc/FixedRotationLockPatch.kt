package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

// ─────────────────────────────────────────────────────────────────────────────
// Respect rotation lock for Fandango at Home and Fox One. Every
// Activity.setRequestedOrientation and getRequestedOrientation call in the app
// goes through the FixedRotationLock extension (routeOrientationCalls in
// RotationLockCalls.kt), which swaps SENSOR_LANDSCAPE for USER_LANDSCAPE (and
// the portrait equivalent). While auto-rotate is off, SENSOR requests become the
// fixed orientation the screen is in, also when auto-rotate is turned off later.
//
// The other "Respect rotation lock" patches (Netflix, HBO Max, Peacock, and the
// shared Starz, MGM+, Sundance Now, and Fawesome patch) use RotationLock
// instead, which maps SENSOR to USER.
// ─────────────────────────────────────────────────────────────────────────────

private const val FIXED_ROTATION_LOCK = "Lsemicoloncolonel/mobilestream/extension/shared/misc/FixedRotationLock;"

/** The "Respect rotation lock" patch for Fandango at Home or Fox One, using FixedRotationLock. */
internal fun fixedRotationLockPatch(
    compatibility: Compatibility,
    description: String,
) = bytecodePatch(
    name = "Respect rotation lock (experimental)",
    description = description,
    default = false,
) {
    compatibleWith(compatibility)
    category("Playback")
    extendWith("extensions/extension.mpe")
    execute { routeOrientationCalls(helperClass = FIXED_ROTATION_LOCK) }
}
