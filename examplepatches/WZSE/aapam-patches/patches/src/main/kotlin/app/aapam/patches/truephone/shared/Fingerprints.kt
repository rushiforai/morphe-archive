package app.aapam.patches.truephone.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches AppFree.b()Z (implements x5.c), the master switch checked by the ad controller
 * before loading banner, interstitial, or native ads.
 */
internal object AppFreeShouldShowAdsFingerprint : Fingerprint(
    definingClass = "Lcom/hb/dialer/free/AppFree;",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("ev.act.changed"),
    ),
)

/**
 * Matches AppFree.n()Z, which reports whether the app is on the unpurchased free tier
 * (this.J == Boolean.FALSE). Used by SettingsActivity, PromoCodeActivity, and the upgrade dialog.
 */
internal object AppFreeIsFreeTierFingerprint : Fingerprint(
    definingClass = "Lcom/hb/dialer/free/AppFree;",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        fieldAccess(
            definingClass = "Ljava/lang/Boolean;",
            name = "FALSE",
            type = "Ljava/lang/Boolean;",
            opcode = Opcode.SGET_OBJECT,
        ),
        opcode(Opcode.IF_NE),
    ),
)

/**
 * Resolves the obfuscated activation manager class generically via its request query strings.
 */
private object ActivationManagerClassFingerprint : Fingerprint(
    filters = listOf(
        string("action=req&key="),
        string("&devids[]="),
    ),
)

/**
 * Matches the static activation expiry check (t3.f()Z).
 * When true, AppFree.B() keeps the app marked as Activated instead of resetting AppFree.J to false.
 */
internal object IsActivationValidFingerprint : Fingerprint(
    classFingerprint = ActivationManagerClassFingerprint,
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis"),
    ),
)

/**
 * Matches the static CRC32 signing-certificate helper (z41.e(Context)I) used to XOR-decode
 * obfuscated @ri/@qy/@qi/@ig2 resource IDs at runtime.
 */
internal object SignatureCrcFingerprint : Fingerprint(
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/pm/Signature;", name = "toByteArray"),
        methodCall(definingClass = "Ljava/util/zip/CRC32;", name = "getValue"),
    ),
)
