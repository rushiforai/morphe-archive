package app.template.patches.felicity.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_FELICITY
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.morphe.patcher.util.findFreeRegister
import com.android.tools.smali.dexlib2.AccessFlags

internal const val FULL_VERSION_KEY = "is_full_version_"

// The encrypted SharedPreferences library (dev.spght.encryptedprefs, names kept). Felicity reads its full-version flag
// only through getBoolean("is_full_version_", false) (the home screen's trial check, the TrialExpired screen, the
// purchase screen's status, the preferences view model), and getBoolean starts with getDecryptedObject(key).
// getBoolean itself has no spare register (.registers 3), so the hook sits in getDecryptedObject.
internal object EncryptedPrefsGetDecryptedObjectFingerprint : Fingerprint(
    definingClass = "Ldev/spght/encryptedprefs/EncryptedSharedPreferences;",
    name = "getDecryptedObject",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;"),
)

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the full version.",
) {
    compatibleWith(COMPATIBILITY_FELICITY)

    execute {
        // getDecryptedObject(key): Boolean.TRUE for the full-version key, every other key decrypts as stock. p1 is the
        // key; the scratch register must be a local that is free at index 0 (never p0/p1).
        val read = EncryptedPrefsGetDecryptedObjectFingerprint.method
        val registers = read.implementation!!.registerCount
        val p0 = registers - 2
        val tmp = read.findFreeRegister(0, p0, registers - 1)
        if (tmp >= p0 || tmp > 15) throw PatchException("getDecryptedObject: no 4-bit local scratch register (got v$tmp)")
        read.addInstructionsWithLabelsChecked(
            0,
            """
                const-string v$tmp, "$FULL_VERSION_KEY"
                invoke-virtual { v$tmp, p1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$tmp
                if-eqz v$tmp, :stock
                sget-object v$tmp, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v$tmp
            """,
            ExternalLabel("stock", read.getInstruction(0)),
        )
    }
}
