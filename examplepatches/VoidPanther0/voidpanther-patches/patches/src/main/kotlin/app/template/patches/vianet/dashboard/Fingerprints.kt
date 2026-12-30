package app.template.patches.vianet.dashboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/*
 * Dashboard recycler adapter bindData (`Ln6/a0;->bindData`) binds six server-driven
 * message fields to the dashboard notice view. The adapter class and method name are
 * R8-obfuscated risk, so the fingerprint anchors on the six response model getters
 * and the stable message-key literals in the same method.
 */
object DashboardMessageBindingFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "disabledMessage",
        "securityMessage",
        "expiredMessage",
        "kycMessage",
        "pendingBills",
        "rewardMessage",
        " Gbps",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/app/vianet/data/response/DashboardResponse\$Response;",
            name = "getRewardMessage",
        ),
        methodCall(
            definingClass = "Lcom/app/vianet/data/response/DashboardResponse\$Response;",
            name = "getPendingBills",
        ),
        methodCall(
            definingClass = "Lcom/app/vianet/data/response/DashboardResponse\$Response;",
            name = "getKycMessage",
        ),
        methodCall(
            definingClass = "Lcom/app/vianet/data/response/DashboardResponse\$Response;",
            name = "getExpiredMessage",
        ),
        methodCall(
            definingClass = "Lcom/app/vianet/data/response/DashboardResponse\$Response;",
            name = "getSecurityMessage",
        ),
        methodCall(
            definingClass = "Lcom/app/vianet/data/response/DashboardResponse\$Response;",
            name = "getDisabledMessage",
        ),
    ),
)

/*
 * Dashboard click listener (`Ln6/t;->onClick`) shows the router-restart "Attention"
 * dialog on the default packed-switch path. The listener class is R8-obfuscated, so
 * the fingerprint anchors on the dialog strings and the packed-switch dispatch.
 */
object DashboardAttentionDialogFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    strings = listOf("Attention", "Your router will restart automatically"),
    filters = listOf(
        opcode(Opcode.PACKED_SWITCH),
    ),
)
