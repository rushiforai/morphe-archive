package app.template.patches.fotmob.misc.refresh

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val MATCH_ACTIVITY = "Lcom/fotmob/android/feature/match/ui/MatchActivity;"

/**
 * The match page's one-second ticker: a case of an R8 switch-merged Runnable (240: pz.run, 243:
 * rz.run) that reads MatchActivity's int tick counter, compares it with the limit 15 (`if-lt`) and,
 * when it is reached, logs "Refreshing match facts!". MatchActivity is a manifest activity (name
 * kept); the counter field's name is not used. The limit's `const/16 15` sits anywhere before the
 * compare (243 hoists it to the start of the method), so it is not part of the filters: the patch
 * finds it from the `if-lt`'s register. 245 hoists the log string to the method start too, so the
 * string filter searches anywhere in the method; the counter/`if-lt` pair still selects the ticker
 * case, not the 30 s copy.
 */
internal object MatchFactsRefreshFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = MATCH_ACTIVITY, type = "I", opcode = Opcode.IGET),
        opcode(Opcode.IF_LT, location = MatchAfterImmediately()),
        string("Refreshing match facts!", location = MatchBeforeAnywhere()),
    ),
)
