package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Météo-France 8.8.0 routes the second half of DataTransport's public CCT
 * default API-key constant through tyZdN.nNJG. At runtime this field is null,
 * causing StringMerger.mergeStrings() to dereference a null argument during
 * CCTDestination class initialization.
 *
 * Restore the known second fragment at this call site. Interleaving it with
 * the adjacent literal "AzSCki82AwsLzKd5O8zo" recreates the standard CCT key.
 */
private object CctDestinationDefaultApiKeyFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/datatransport/cct/CCTDestination;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/google/android/gms/common/util/concurrent/uLA/tyZdN;",
            name = "nNJG",
            type = "Ljava/lang/String;",
        ),
    ),
)

@Suppress("unused")
val fixMeteoFranceCctDestinationApiKeyPatch = patch(
    name = "Fix Météo-France CCT destination initialization",
    description = "Restores the missing DataTransport CCT API-key fragment in Météo-France 8.8.0.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        restoreStringReads(CctDestinationDefaultApiKeyFingerprint, "IayckHiZRO1EFl1aGoK")
    }
}
