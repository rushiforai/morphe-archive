package app.brokenn.patches.chessis.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CHESSIS = Compatibility(
        name = "Chessis",
        packageName = "com.chessimprovement.chessis",
        appIconColor = 0x769656,
        targets = listOf(
            AppTarget(version = "22.3")
        )
    )

    const val PRO_KEY = "is_chessis_pro_member"
    const val SUBSCRIPTION_KEY = "is_subscription_member"

    const val NOTICE_KEY = "pro_ended_notice"

    const val NOTICE_ANALYTICS_TAG = "pro_ended"

    const val PAYWALL_FEATURE_ARG = "ARG_PRO_FEATURE"
    const val PAYWALL_EVENT = "pro_gate"
}
