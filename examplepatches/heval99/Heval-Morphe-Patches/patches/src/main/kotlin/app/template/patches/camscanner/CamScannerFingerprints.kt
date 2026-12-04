package app.template.patches.camscanner

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * CamScanner 7.29.6.2611250000 (versionCode 72961). The classes used below are not obfuscated;
 * the method names that are (the Chinese-looking ? names) are never used as anchors. Each
 * fingerprint is pinned by class, return type, parameter list and, where useful, a literal.
 *
 * The four ad interceptors expose the same Kotlin bridge method
 * (Context, Object, Object) -> boolean; every ad request in ItemRequestHolder / AbsPositionAdapter
 * goes through it, so returning true there aborts the request without touching the SDK classes.
 */

internal object AppInterceptorFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/advertisement/interfaces/interceptor/AppInterceptor;",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
)

internal object PositionInterceptorFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/advertisement/interfaces/interceptor/PositionInterceptor;",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
)

internal object ItemHolderInterceptorFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/advertisement/interfaces/interceptor/ItemHolderInterceptor;",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
)

internal object SourceInterceptorFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/advertisement/interfaces/interceptor/SourceInterceptor;",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
)

/** AccountPreference: local vip boolean, preference key "qp3sdjd30renew02sd". */
internal object IsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/comm/account_data/AccountPreference;",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    strings = listOf("qp3sdjd30renew02sd"),
)

/** AccountPreference: local vip status code, preference key "qp3sdjd79xhdas02sd". */
internal object VipStatusCodeFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/comm/account_data/AccountPreference;",
    returnType = "J",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    strings = listOf("qp3sdjd79xhdas02sd"),
)

/** AccountPreference: local vip expiry, preference key "tkreds3sdvv22ccsx3xd3". */
internal object VipExpiryFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/comm/account_data/AccountPreference;",
    returnType = "J",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    strings = listOf("tkreds3sdvv22ccsx3xd3"),
)

/** VipUtil: shared-preference vip lookup keyed by "5c65f9ecd002f4af". */
internal object VipUtilFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/camscanner/util/VipUtil;",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("5c65f9ecd002f4af"),
)

/** ShareRightsUtil: the single "is the Scanned with CamScanner watermark hidden" decision. */
internal object WatermarkHiddenFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/camscanner/share/rights/ShareRightsUtil;",
    returnType = "Z",
    parameters = listOf("Lkotlin/jvm/functions/Function0;"),
    strings = listOf("checkWatermarkHidden -> watermarkFreeSwitch = "),
)

/** PirateAppControl: the "not genuine" dialog. Returning true keeps the local fallback path. */
internal object PirateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/camscanner/business/PirateAppControl;",
    name = "O8",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/intsig/callback/DialogDismissListener;",
    ),
)

/**
 * SyncThread: private signing-certificate guard (R8-renamed, pinned by class, shape and its salt
 * "some_entrance_hide"). It returns true (= skip the document sync) when the md5 of the installed
 * signature plus the salt matches neither original-certificate hash.
 */
internal object SyncSignatureGuardFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/camscanner/tsapp/sync/SyncThread;",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("some_entrance_hide"),
)

/** PirateAppControl: the "not genuine" toast. */
internal object PirateToastFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/camscanner/business/PirateAppControl;",
    name = "Oo08",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
