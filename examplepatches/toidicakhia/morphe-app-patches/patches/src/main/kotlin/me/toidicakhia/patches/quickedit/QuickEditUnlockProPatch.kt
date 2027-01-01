package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY

/**
 * QuickEdit is split into the free app and a separate paid "QuickEdit Pro"
 * package (com.rhmsoft.edit.pro); qf0.l(Context) is the free-build check
 * every screen uses. Reporting "not free" makes the app follow its Pro paths:
 * the drawer/About header reads QuickEdit Pro, Remove Ads entries vanish from
 * the drawer and Settings, and the free-build ad paths are skipped.
 */
@Suppress("unused")
val quickEditUnlockProPatch = patch(name = "Unlock Pro",
    description = "Shows QuickEdit as the Pro build: uses the QuickEdit Pro title and hides the Remove Ads menu item and Settings upsell.",
    default = true) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        QuickEditProCheckFingerprint.matchSingle().method.returnEarly(false)
    }
}
