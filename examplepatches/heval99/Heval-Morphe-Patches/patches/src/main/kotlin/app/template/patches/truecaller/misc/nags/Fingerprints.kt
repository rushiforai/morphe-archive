package app.template.patches.truecaller.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val BANNER_TYPE = "Lcom/truecaller/settings/impl/ui/categories/banner/BannerType;"

internal const val WHATSAPP_PROMO_KEY = "key_whats_app_in_call_log_notif_promo_last_time"

// The call-log "Identify WhatsApp Calls" promo check (sja0.a in 26.46.7, hma0.a in 26.45.5): a ()Z
// that reads the dismissal time (getLong on the settings) under a stable key and returns true when the
// card should show. Both call-log promo pickers ask it. (The second card with the same title is gated
// by a method returning Object and is not touched.)
internal object WhatsAppCallsPromoFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf(WHATSAPP_PROMO_KEY),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getLong",
            parameters = listOf("Ljava/lang/String;", "J"),
            returnType = "J",
        ),
    ),
)

// The Settings banner picker (qj30.a in 26.45.5): the only method returning the kept BannerType enum.
// It asks a ()Z check (Android 11+, CALL_SCREENING role available and not held; the check is the
// first call, right before the CALLER_ID constant) for the "Set Truecaller as your default caller ID
// app" banner, then falls through to the default dialer, draw over other apps and battery banners.
internal object CallerIdBannerPickerFingerprint : Fingerprint(
    returnType = BANNER_TYPE,
    parameters = listOf(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "Z"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = BANNER_TYPE, name = "CALLER_ID"),
    ),
)
