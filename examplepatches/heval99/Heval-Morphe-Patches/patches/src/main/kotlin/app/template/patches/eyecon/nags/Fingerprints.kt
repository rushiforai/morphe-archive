package app.template.patches.eyecon.nags

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SMS_PROMO_CARD_KEY = "default_sms_promo_card_enabled"
internal const val SMS_PROMO_FULLSCREEN_KEY = "default_sms_promo_fullscreen_enabled"

/** Pref key of the rate-us state that the popup entry's first static check reads. */
internal const val RATE_DONE_KEY = "eia_done"

// The "rate us" dialog builder: a static ()Z that logs "showRateUs" and shows the dialog.
internal object RateUsDialogFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("showRateUs"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

// The push-triggered popup entry: its first call is the static isRateUsDone() preference check
// ("eia_done"), which logs "showPopup canceled, isRateUsDone true, for " and returns when set.
internal object RatePopupEntryFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("[Ljava/lang/String;"),
    strings = listOf("showPopup canceled, isRateUsDone true, for "),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

// The Google in-app review request listener: on success it launches ReviewManager.launchReviewFlow.
internal object GoogleReviewCompleteFingerprint : Fingerprint(
    name = "onComplete",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/tasks/Task;"),
    strings = listOf("loadGoogleReviewPopup, success"),
)

// SmsMainFragment's promo refresh: reads the default-SMS promo flags from remote config. The remote
// config defaults map also holds the key but returns a HashMap, so the V return type excludes it.
internal object SmsPromoRefreshFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf(SMS_PROMO_CARD_KEY),
)
