package app.zdrgon.patches.bookmyshow.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.bookmyshow.shared.Constants.COMPATIBILITY_BOOK_MY_SHOW
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_ADS_ADTECH_GATE_NOT_FOUND
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_ADS_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_ADS_FINGERPRINT_NOT_MATCHED
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_ADS_NAME
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_ADS_RAZORPAY_GATE_NOT_FOUND
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

private object AdTechEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/bms/adtech/providers/AdtechConfigProvider;",
    name = "e",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private object RazorpayAdsFingerprint : Fingerprint(
    definingClass = "Lcom/bms/adtech/razorpay/RazorpaySDKInitializer;",
    name = "f",
    returnType = "Z",
    parameters = listOf("Lcom/bms/config/configuration/RemoteConfigWrapper;"),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
)

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = REMOVE_ADS_NAME,
    description = REMOVE_ADS_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_BOOK_MY_SHOW)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        try {
            AdTechEnabledFingerprint.method.apply {
                addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                )
            }
        } catch (e: Exception) {
            logger.warning(REMOVE_ADS_FINGERPRINT_NOT_MATCHED)
            throw PatchException(REMOVE_ADS_ADTECH_GATE_NOT_FOUND, e)
        }

        try {
            RazorpayAdsFingerprint.method.apply {
                addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                )
            }
        } catch (e: Exception) {
            logger.warning(REMOVE_ADS_FINGERPRINT_NOT_MATCHED)
            throw PatchException(REMOVE_ADS_RAZORPAY_GATE_NOT_FOUND, e)
        }
    }
}
