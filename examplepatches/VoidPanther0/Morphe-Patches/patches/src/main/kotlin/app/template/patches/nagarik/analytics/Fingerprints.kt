package app.template.patches.nagarik.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/*
 * Public Firebase Analytics event sink. The defining class, name and
 * parameters match exactly one method in the merged dex; the filters pin the
 * SDK body so a moved or overloaded method is not hooked by accident.
 */
object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        newInstance(type = "L"),
        opcode(Opcode.RETURN_VOID, InstructionLocation.MatchAfterLast()),
    ),
)
