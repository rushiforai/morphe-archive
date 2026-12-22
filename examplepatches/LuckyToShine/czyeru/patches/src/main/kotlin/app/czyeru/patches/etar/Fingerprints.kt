package app.czyeru.patches.etar

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Etar's release is not minified, so these fingerprints match by name. Checked against the v1.0.59 source
 * (Etar-Group/Etar-Calendar, tag v1.0.59), not yet against the APK.
 */

/** Day and week view: DayView.drawEventRect draws each timed and all-day event box. */
object DayViewDrawEventRectFingerprint : Fingerprint(
    definingClass = "Lcom/android/calendar/DayView;",
    name = "drawEventRect",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf(
        "Lcom/android/calendar/Event;",
        "Landroid/graphics/Canvas;",
        "Landroid/graphics/Paint;",
        "I",
        "I",
        "I",
        "I",
    ),
)

/** Month view: MonthWeekEventsView.FormattedEvent.drawEventRectangle draws each event box. */
object MonthDrawEventRectangleFingerprint : Fingerprint(
    definingClass = "Lcom/android/calendar/month/MonthWeekEventsView\$FormattedEvent;",
    name = "drawEventRectangle",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;", "I"),
)
