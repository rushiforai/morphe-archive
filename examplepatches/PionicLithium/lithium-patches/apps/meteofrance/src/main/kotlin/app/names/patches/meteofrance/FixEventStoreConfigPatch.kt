package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Météo-France 8.8.0 replaces AutoValue's empty missing-property sentinel
 * with a read of AAHQXFK.jPzuEf. That static field is null at the point
 * EventStoreConfig is initialized, causing String.isEmpty() to crash.
 *
 * Restore the original AutoValue behavior at this use site: initialize the
 * accumulator with the empty string. This avoids depending on that app field.
 */
private object EventStoreConfigBuilderBuildFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/persistence/AutoValue_EventStoreConfig\$Builder;",
    name = "build",
    returnType = "Lcom/google/android/datatransport/runtime/scheduling/persistence/EventStoreConfig;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lfr/meteo/usecase/tide/ggzR/AAHQXFK;",
            name = "jPzuEf",
            type = "Ljava/lang/String;",
        ),
    ),
)

@Suppress("unused")
val fixMeteoFranceEventStoreConfigPatch = patch(
    name = "Fix Météo-France Firebase startup",
    description = "Restores the empty-string sentinel used by DataTransport EventStoreConfig in Météo-France 8.8.0.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        restoreStringReads(EventStoreConfigBuilderBuildFingerprint, "")
    }
}
