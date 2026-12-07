/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.vpnify.review

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object RequestReviewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("last_review_request"),
)
