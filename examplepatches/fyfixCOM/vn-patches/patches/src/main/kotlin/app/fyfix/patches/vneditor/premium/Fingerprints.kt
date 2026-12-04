package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Fingerprints for VN Video Editor (com.frontrow.vlog).
 *
 * Adapted from Paresh-Maheshwari/paresh-patches (GPLv3), originally
 * developed against VN 2.12.0. The defining classes are stable,
 * non-obfuscated API so the fingerprints are expected to survive updates.
 */
object IsPremiumFingerprint : Fingerprint(
    name = "isPremium",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lcom/frontrow/credit/ui/premium/PremiumManage;")
    )
)

object SetShowProItemFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/ui/widget/MainFragmentBottomNavigatorLayout;",
    name = "setShowProItem",
    returnType = "V",
    parameters = listOf("Z"),
)
