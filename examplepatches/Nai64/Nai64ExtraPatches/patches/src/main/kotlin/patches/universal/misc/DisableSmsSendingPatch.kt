package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableSmsSendingPatch = bytecodePatch(
    name = "Disable SMS Sending",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/telephony/SmsManager;",
            setOf("sendTextMessage", "sendMultipartTextMessage", "sendDataMessage"),
        )
        if (patched > 0) logger.info("Disable SMS Sending: neutralized $patched call(s)")
        else logger.warning("Disable SMS Sending: no matching calls found. No changes applied.")
    }
}
