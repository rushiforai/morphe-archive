/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.acalendar.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// aCalendar's "is Plus" check — compares the stored account type with "plus".
internal object IsPlusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(parameters = emptyList(), returnType = "Z"),
        string("plus"),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "Z"),
    ),
)
