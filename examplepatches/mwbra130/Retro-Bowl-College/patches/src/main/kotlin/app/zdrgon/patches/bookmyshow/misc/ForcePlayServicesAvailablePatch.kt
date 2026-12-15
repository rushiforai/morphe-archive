package app.zdrgon.patches.bookmyshow.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.bookmyshow.shared.Constants.COMPATIBILITY_BOOK_MY_SHOW
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_FIX2_AVAILABILITY_ANCHOR
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_FIX2_FORCED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_FIX2_PATCH_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_FIX2_SHAPE_MISMATCH
import com.android.tools.smali.dexlib2.Opcode
import java.util.logging.Logger

private object PlayServicesAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(MICROG_FIX2_AVAILABILITY_ANCHOR),
)

private const val EXPECTED_INSTRUCTIONS = 144

@Suppress("unused")
val forcePlayServicesAvailablePatch = bytecodePatch(
    description = MICROG_FIX2_PATCH_DESCRIPTION,
) {
    compatibleWith(COMPATIBILITY_BOOK_MY_SHOW)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        PlayServicesAvailabilityFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            if (instructions.size != EXPECTED_INSTRUCTIONS || instructions[0].opcode != Opcode.INVOKE_VIRTUAL) {
                throw PatchException(MICROG_FIX2_SHAPE_MISMATCH)
            }
            replaceInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
        logger.info(MICROG_FIX2_FORCED)
    }
}
