package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

// AndroidX checks both the reference and current ART profiles.
private fun profileNameRead() = fieldAccess(
    opcode = Opcode.SGET_OBJECT,
    definingClass = "Lio/didomi/iabtcf/encoder/exceptions/efTY/StrEcdknMHLY;",
    name = "vZGb",
    type = "Ljava/lang/String;",
)

private object ProfileNameFingerprint : Fingerprint(
    definingClass = "Lat4;",
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(profileNameRead(), profileNameRead()),
)

@Suppress("unused")
val fixMeteoFranceProfileNamePatch = patch(
    name = "Fix Météo-France ART profile filenames",
    description = "Restores the filename used by AndroidX to check the reference and current profiles.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        restoreStringReads(ProfileNameFingerprint, "primary.prof", expectedReads = 2)
    }
}
