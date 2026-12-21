package app.template.patches.truecaller.misc.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.AccessFlags

internal const val HIDE_TYPING_STATUS = "truecaller.hide_typing_status"
internal const val PRIVATE_READ_RECEIPTS = "truecaller.private_read_receipts"

internal const val INPUT_USER_TYPING_KIND = "Lcom/truecaller/api/services/messenger/v1/models/input/InputUserTypingKind;"
internal const val INPUT_REPORT_TYPE = "Lcom/truecaller/api/services/messenger/v1/models/input/InputReportType;"
internal const val SEND_RESULT = "Lcom/truecaller/messaging/transport/im/SendResult;"

// The chat's typing sender (26.49.9: kvn.d(peer, hidePhoneNumber, kind, continuation)): every outgoing
// typing event (text composer, voice recording, media upload) builds its SendUserTyping request here.
// It answers null when there is no messenger stub, which its callers already handle.
internal object TypingSenderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "Z", INPUT_USER_TYPING_KIND, "L"),
)

// The chat's report sender (26.49.9: psn.t(type, messageId, sequence, peer)): the only caller of the
// SendReport RPC. Delivery (RECEIVED) and read-type reports (READ, READ_AFTER_MID_DISMISSED,
// MID_DISMISSED) all go through it; the report worker treats SUCCESS as done.
internal object ReportSenderFingerprint : Fingerprint(
    // An instance method: p0 is this, so p1 is the report type the gate compares.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = SEND_RESULT,
    parameters = listOf(INPUT_REPORT_TYPE, "Ljava/lang/String;", "Ljava/lang/Long;", "L"),
)

private fun MutableMethod.requireLocals(count: Int, what: String) {
    val parameters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } + 1
    val locals = (implementation?.registerCount ?: 0) - parameters
    if (locals < count) throw PatchException("$what: $definingClass->$name has $locals local registers, needs $count")
}

/**
 * While the switch is on, the typing sender returns null at once, the answer it gives when there is
 * no messenger stub, so no SendUserTyping request is built or sent. Messages and incoming typing
 * indicators are untouched.
 */
@Suppress("unused")
val hideTypingStatusPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = HIDE_TYPING_STATUS,
        name = "Hide typing status",
        description = "Stops chats showing others that you are typing.",
        category = TruecallerControlsCategory.PRIVACY,
        default = false,
    ),
    default = true,
) {
    TypingSenderFingerprint.method.addHevalGate(HIDE_TYPING_STATUS) { v ->
        """
            const/4 $v, 0x0
            return-object $v
        """
    }
}

/**
 * While the switch is on, the report sender answers SUCCESS without sending for every report type
 * except RECEIVED, so delivery ticks still reach the sender but read reports never leave the phone.
 * Truecaller's own "Read receipts" setting stays as the user left it: left on, incoming read reports
 * are still stored and shown (stock drops them when it is off). The stock setting also lets READ
 * through to some participants; this does not.
 */
@Suppress("unused")
val privateReadReceiptsPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = PRIVATE_READ_RECEIPTS,
        name = "Private read receipts",
        description = "Stops sending read receipts but still shows when others read yours.",
        category = TruecallerControlsCategory.PRIVACY,
        default = false,
    ),
    default = true,
) {
    val sender = ReportSenderFingerprint.method
    if (AccessFlags.STATIC.isSet(sender.accessFlags)) throw PatchException("Private read receipts: the report sender is static, so p1 is not the report type")
    // v0 is the gate's scratch register at index 0, v1 the second local; nothing is live at entry.
    sender.requireLocals(2, "Private read receipts")
    sender.addHevalGate(PRIVATE_READ_RECEIPTS) { v ->
        """
            move-object/from16 $v, p1
            sget-object v1, $INPUT_REPORT_TYPE->RECEIVED:$INPUT_REPORT_TYPE
            if-eq $v, v1, :heval_stock
            sget-object $v, $SEND_RESULT->SUCCESS:$SEND_RESULT
            return-object $v
        """
    }
}
