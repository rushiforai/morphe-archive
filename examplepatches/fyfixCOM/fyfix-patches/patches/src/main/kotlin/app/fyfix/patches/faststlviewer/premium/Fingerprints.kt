/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.faststlviewer.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// Product button label, e.g. "Fast STL Viewer (Pro)" while the paid flag is false.
internal object ProductButtonTextFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(" (Pro)"),
    filters = listOf(fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN)),
)

// Play Billing "purchases updated" handler that stores the pro flag.
internal object PurchasesUpdatedFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("pro_purchase_completed"),
    filters = listOf(fieldAccess(type = "Z", opcode = Opcode.IPUT_BOOLEAN)),
)

// Ad consent request — skipped so no ad SDK initialisation happens.
internal object RequestAdConsentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(" Instrumentation test detected, skipping consent."),
)

internal fun booleanFieldReadFingerprint(field: FieldReference) = Fingerprint(
    filters = listOf(fieldAccess(field, Opcode.IGET_BOOLEAN)),
)
