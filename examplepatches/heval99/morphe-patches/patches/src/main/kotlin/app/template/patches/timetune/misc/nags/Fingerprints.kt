package app.template.patches.timetune.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val SUPPORT_FLAG = "PREF_SHOW_SUPPORT_ANNOUNCEMENT"
private const val PREFS = "Landroid/content/SharedPreferences;"
private const val EDITOR = "Landroid/content/SharedPreferences\$Editor;"

// TimeTune's "support the developer" nag hangs on one boolean pref, PREF_SHOW_SUPPORT_ANNOUNCEMENT.
// In 5.6.3 four methods touch it: the schedule screen's writer, the schedule menu reader, the
// settings screen reader and the announcement dialog's dismiss (which writes it back to false).
// The classes and methods are R8-renamed, so the anchors are the pref keys plus method shape.

// The writer (ScheduleFragment.N4() in 5.6.3): unless PREF_SUPPORT_ANNOUNCEMENT_SHOWN or PREF_RATE_APP
// is already set, it sets the flag to true once the app was installed at least 3 days ago. The
// dialog's dismiss method also writes the flag but never reads PREF_RATE_APP.
internal object SupportAnnouncementWriterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("PREF_SUPPORT_ANNOUNCEMENT_SHOWN", "PREF_RATE_APP"),
    filters = listOf(
        string(SUPPORT_FLAG),
        methodCall(definingClass = EDITOR, name = "putBoolean", location = MatchAfterWithin(3)),
    ),
)

// The schedule menu setup (ScheduleFragment.M4(Menu) in 5.6.3): when the flag is true it swaps the
// toolbar overflow icon for a heart and appends a heart to the Settings item's title.
internal object SupportHeartMenuFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/Menu;"),
    filters = listOf(
        string(SUPPORT_FLAG),
        methodCall(definingClass = PREFS, name = "getBoolean", location = MatchAfterWithin(3)),
    ),
)

// The settings screen (SettingsFragment.A3() in 5.6.3): when the flag is true it opens the support
// announcement dialog.
internal object SupportDialogFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string(SUPPORT_FLAG),
        methodCall(definingClass = PREFS, name = "getBoolean", location = MatchAfterWithin(3)),
    ),
)
