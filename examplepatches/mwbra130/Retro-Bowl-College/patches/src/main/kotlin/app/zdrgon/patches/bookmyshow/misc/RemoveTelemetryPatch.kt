package app.zdrgon.patches.bookmyshow.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.bookmyshow.shared.Constants.COMPATIBILITY_BOOK_MY_SHOW
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_TELEMETRY_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_TELEMETRY_FINGERPRINT_NOT_MATCHED
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_TELEMETRY_LOG_EVENT_NOT_FOUND
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_TELEMETRY_NAME
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_TELEMETRY_SET_USER_PROPERTY_NOT_FOUND
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

private object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "b",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object FirebaseSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

@Suppress("unused")
val removeTelemetryPatch = bytecodePatch(
    name = REMOVE_TELEMETRY_NAME,
    description = REMOVE_TELEMETRY_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_BOOK_MY_SHOW)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        try {
            FirebaseLogEventFingerprint.method.apply {
                addInstructions(0, "return-void")
            }
        } catch (e: Exception) {
            logger.warning(REMOVE_TELEMETRY_FINGERPRINT_NOT_MATCHED)
            throw PatchException(REMOVE_TELEMETRY_LOG_EVENT_NOT_FOUND, e)
        }

        try {
            FirebaseSetUserPropertyFingerprint.method.apply {
                addInstructions(0, "return-void")
            }
        } catch (e: Exception) {
            logger.warning(REMOVE_TELEMETRY_FINGERPRINT_NOT_MATCHED)
            throw PatchException(REMOVE_TELEMETRY_SET_USER_PROPERTY_NOT_FOUND, e)
        }
    }
}
