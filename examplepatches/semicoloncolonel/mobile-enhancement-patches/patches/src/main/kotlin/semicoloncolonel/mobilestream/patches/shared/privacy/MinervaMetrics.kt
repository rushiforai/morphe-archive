/*
 * The Minerva hook is from ajstrick81's Prime Video Android TV patch (GPL-3.0):
 * https://github.com/ajstrick81/morphe-androidtv-patches/tree/main/patches/src/main/kotlin/ajstrick81/morphe/patches/primevideo
 * ALL CREDIT FOR IT GOES TO ajstrick81. Changes: moved out of the Prime Video
 * patch so Amazon Alexa can share it.
 */

package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags

// Amazon's Minerva metrics client, used unchanged by Prime Video (phone and
// TV) and Amazon Alexa.
private object MetricsTransporterTransmitFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/minerva/client/thirdparty/transport/MetricsTransporter;",
    name = "transmit",
    parameters = listOf("Lcom/amazon/minerva/client/thirdparty/transport/SerializedBatch;"),
    returnType = "Lcom/amazon/minerva/client/thirdparty/transport/UploadResult;",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Reports every Minerva metrics batch as uploaded without sending it. Returns
 * false when the app does not bundle Minerva. transmit has at least three
 * registers in every known build (Prime Video .locals 10, Alexa 16).
 */
internal fun BytecodePatchContext.blockMinervaMetrics(): Boolean {
    val method = MetricsTransporterTransmitFingerprint.methodOrNull ?: return false
    method.addInstructions(
        0,
        """
            new-instance v0, Lcom/amazon/minerva/client/thirdparty/transport/UploadResult;
            const-string v1, "SUCCESS"
            const-string v2, "ok"
            invoke-direct {v0, v1, v2}, Lcom/amazon/minerva/client/thirdparty/transport/UploadResult;-><init>(Ljava/lang/String;Ljava/lang/String;)V
            return-object v0
        """.trimIndent(),
    )
    return true
}
