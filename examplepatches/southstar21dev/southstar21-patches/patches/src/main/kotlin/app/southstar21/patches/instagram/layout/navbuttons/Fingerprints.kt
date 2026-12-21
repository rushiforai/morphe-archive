@file:Suppress("ktlint:standard:filename")

package app.southstar21.patches.instagram.layout.navbuttons

import app.morphe.patcher.Fingerprint

/**
 * The home page's action bar binds its heart button (a ToastingBadge) here: sets its icon and
 * click listener, then stores it as the view getActivityFeedView() returns.
 */
internal object BindActivityButtonFingerprint : Fingerprint(
    definingClass = "Linstagram/features/feed/mainfeed/actionbar/MainFeedActionBar;",
    returnType = "V",
    parameters = listOf("Lcom/instagram/notifications/badging/ui/component/ToastingBadge;", "L"),
)
