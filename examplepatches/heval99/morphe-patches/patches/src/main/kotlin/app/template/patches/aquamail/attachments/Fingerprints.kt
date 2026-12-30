package app.template.patches.aquamail.attachments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess

// The compose screen's send method (2.8.4: ui.ba.X1, R8-renamed): both Send and Send later end here, first with the
// checks for recipients and missing files. It is the only reader of this kept R field.
internal object SendMessageFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/kman/AquaMail/common/R\$string;", name = "new_message_no_recepients"),
    ),
)
