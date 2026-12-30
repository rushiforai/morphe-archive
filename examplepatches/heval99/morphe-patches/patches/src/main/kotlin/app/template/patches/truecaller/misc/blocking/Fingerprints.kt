package app.template.patches.truecaller.misc.blocking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal const val BLOCKING_MODEL = "Lcom/truecaller/blocking/api/model"

// The blocking engine's number series step (limit, number, other number, rules): ArrayList<FilterMatch>. It answers a
// BLACKLISTED_WILDCARD match for the first `limit` "starts with / contains / ends with" rules that match the caller.
// The engine asks it only after its hidden number, exact rule, contact, top spammer and country checks.
internal object NumberSeriesFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "$BLOCKING_MODEL/ActionSource;", name = "BLACKLISTED_WILDCARD"),
    ),
)
