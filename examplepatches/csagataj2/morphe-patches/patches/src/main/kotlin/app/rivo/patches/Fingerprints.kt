package app.rivo.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the lifetime Pro getter:
 * `has_lifetime_pro || support_purchase_product == "tip_rocket"`.
 */
object RivoLifetimeProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("has_lifetime_pro", "tip_rocket")
)

/**
 * Matches the active Pro getter:
 * `has_active_monthly_sub || isLifetimePro()`.
 */
object RivoActiveProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("has_active_monthly_sub")
)

/**
 * Matches the ad-display gate:
 * `!(isPro() || hasProPass() || !enable_ads)`.
 *
 * The sibling `Pro features unlocked` getter has the same signature and also
 * references `enable_ads`, so distinguish it by the `if-eqz` that is followed
 * by a `return` (the ad gate returns true only in that branch).
 */
object RivoAdsGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("enable_ads"),
    custom = { method, _ ->
        method.implementation?.instructions
            ?.toList()
            ?.zipWithNext()
            ?.any { (current, next) ->
                current.opcode == Opcode.IF_EQZ && next.opcode == Opcode.RETURN
            } ?: false
    }
)

/**
 * Matches RivoApp.II, which initializes Aptabase and sends the `app_started` event.
 */
object RivoAptabaseInitFingerprint : Fingerprint(
    definingClass = "Lcom/grinch/rivo4/RivoApp;",
    name = "II",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lcom/grinch/rivo4/RivoApp;"),
    strings = listOf("A-US-4143667840", "app_started")
)
