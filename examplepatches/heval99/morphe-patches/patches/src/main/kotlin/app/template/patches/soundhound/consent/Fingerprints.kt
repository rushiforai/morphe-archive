package app.template.patches.soundhound.consent

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val CONSENT_MANAGER = "Lcom/soundhound/android/adverts/ump/ConsentManager;"

// ConsentManager's answer to the consent check: it logs whether a form is available, then asks again to load that form.
internal object ConsentCheckedFingerprint : Fingerprint(
    definingClass = CONSENT_MANAGER,
    returnType = "V",
    filters = listOf(
        string("Consent update success. Status="),
        methodCall(name = "isConsentFormAvailable", returnType = "Z"),
        methodCall(name = "isConsentFormAvailable", returnType = "Z"),
        opcode(Opcode.IF_EQZ, location = MatchAfterWithin(2)),
    ),
)
