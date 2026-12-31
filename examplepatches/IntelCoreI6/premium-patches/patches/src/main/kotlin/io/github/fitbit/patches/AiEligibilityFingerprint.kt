package io.github.fitbit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

/**
 * Health combines six server capabilities into the AI Coach eligibility state.
 * This fingerprint selects the fallback that represents the account/country/
 * app-access gate, without matching the separate consent or location branches.
 */
object AiEligibilityFingerprint : Fingerprint(
    definingClass = "Lvgd;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lvgb;",
            type = "Lvgb;",
        ),
    ),
)
