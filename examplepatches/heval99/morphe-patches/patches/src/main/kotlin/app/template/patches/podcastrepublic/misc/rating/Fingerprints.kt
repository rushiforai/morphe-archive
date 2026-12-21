package app.template.patches.podcastrepublic.misc.rating

import app.morphe.patcher.Fingerprint

// The "share this podcast" prompt. After the user favourites an episode (player and episode
// drawer) or plays 90% of one, the app counts "share_view_showed_times" against
// "show_share_dialog_first_time" (R8-renamed helper, 9.17: C5/f, and an inlined copy in the
// player's progress observer) and opens either the share dialog or the share pop-up. These four
// private methods (kept names) have no other callers.
private const val PLAYER = "Lfm/castbox/ui/podcast/player/AudioSubPlayerActivity;"
private const val DRAWER = "Lfm/castbox/ui/views/SlidingDrawer/FeedItemDetailSlidingDrawer;"

internal object PlayerShareDialogFingerprint : Fingerprint(
    definingClass = PLAYER,
    name = "showShareDialog",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object PlayerSharePopupFingerprint : Fingerprint(
    definingClass = PLAYER,
    name = "showSharePopupWindow",
    returnType = "V",
    parameters = listOf(),
)

internal object DrawerShareDialogFingerprint : Fingerprint(
    definingClass = DRAWER,
    name = "showShareDialog",
    returnType = "V",
    parameters = listOf(),
)

internal object DrawerSharePopupFingerprint : Fingerprint(
    definingClass = DRAWER,
    name = "showSharePopupWindow",
    returnType = "V",
    parameters = listOf(),
)
