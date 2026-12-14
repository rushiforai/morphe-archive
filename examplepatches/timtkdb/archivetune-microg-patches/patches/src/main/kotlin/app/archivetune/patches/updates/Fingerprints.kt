package app.archivetune.patches.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

/**
 * The constructor of updates/AppUpdateUseCase.kt's `data class AppUpdateRelease(..., isMandatory: Boolean, ...)`.
 *
 * The app sets `isMandatory = Updater.newerStableReleaseCount(...) >= 2`, and every forced-update path reads that
 * flag: MainActivity's startup check, AppUpdateScreen, and AppUpdateViewModel, which only stores its sticky
 * "requiredInstalledVersion" lock after seeing the flag true.
 *
 * In the real 16.1.0 APKs (FOSS, GMS and TV) the comparison itself is inlined into a method R8 moved to an
 * unrelated class, but this constructor survives with its name and is the only place that writes the field
 * (`iput-boolean pX, p0, isMandatory`). The parameter list is not matched on purpose: R8 already dropped
 * `canInstallInApp` (a per-build constant) from it, so it can change again.
 */
internal object AppUpdateReleaseConstructorFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/updates/AppUpdateRelease;",
    name = "<init>",
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = "this",
            name = "isMandatory",
            type = "Z",
        ),
    ),
)
