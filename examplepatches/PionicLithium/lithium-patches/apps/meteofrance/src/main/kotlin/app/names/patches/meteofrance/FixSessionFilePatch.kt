package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

// Match the "aqs." prefix used by the session file reader in the same class.
private object SessionFilePrefixFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/common/CrashlyticsAppQualitySessionsStore;",
    name = "persist",
    returnType = "V",
    parameters = listOf(
        "Lcom/google/firebase/crashlytics/internal/persistence/FileStore;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lfr/meteo/usecase/tide/ggzR/AAHQXFK;",
            name = "dWA",
            type = "Ljava/lang/String;",
        ),
    ),
)

@Suppress("unused")
val fixMeteoFranceSessionFilePatch = patch(
    name = "Fix Météo-France Crashlytics session filename",
    description = "Restores the missing filename prefix when persisting an app quality session.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        restoreStringReads(SessionFilePrefixFingerprint, "aqs.")
    }
}
