package app.tweakbox.patches.reddit.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal const val UPDATE_STATUS = "Lcom/reddit/appupdate/ImmediateAppUpdateStatus;"

/**
 * Turns Google Play's update answer into Reddit's update status. Every forced and nudged update prompt reads it,
 * and only `READY_TO_SHOW` or `NEEDS_CONTINUE` open Play's full-screen update page.
 */
internal object ImmediateUpdateStatusFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = UPDATE_STATUS,
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = UPDATE_STATUS, name = "READY_TO_SHOW"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = UPDATE_STATUS, name = "NEEDS_CONTINUE"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = UPDATE_STATUS, name = "NOT_AVAILABLE"),
    ),
)
