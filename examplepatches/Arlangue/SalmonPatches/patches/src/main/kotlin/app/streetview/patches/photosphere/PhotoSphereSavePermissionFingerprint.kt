package app.streetview.patches.photosphere

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the final save step of a stitched Photo Sphere in `gud.run()`:
 *
 *     if (fyb.d >= 100 && ref.f("android.permission.WRITE_EXTERNAL_STORAGE")) {
 *         // copy the stitched file into the public Pictures/panoramas folder
 *     }
 *
 * On Android 11+ the app targets API 33, so WRITE_EXTERNAL_STORAGE no longer gives any
 * access and is denied. The copy is skipped and the destination stays a 0-byte file.
 */
object PhotoSphereSavePermissionFingerprint : Fingerprint(
    definingClass = "Lgud;",
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("android.permission.WRITE_EXTERNAL_STORAGE"),
        methodCall(
            definingClass = "Lref;",
            name = "f",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Z"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately())
    )
)
