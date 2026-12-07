/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches:
 * patches/src/main/kotlin/app/morphe/patches/pcapdroid/misc/premium/Fingerprints.kt
 */
package app.fyfix.patches.pcapdroid.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// Billing class — its <clinit> references the "pcapdroid_supporter" product id.
internal object BillingClassFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("pcapdroid_supporter"),
)

// Licence check in the billing class: boolean getter that calls String.isEmpty().
internal object HasValidLicenseFingerprint : Fingerprint(
    classFingerprint = BillingClassFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "isEmpty"),
    ),
)

// AboutActivity.onCreateMenu — inflates the about menu (paid features entry lives here).
internal object AboutMenuFingerprint : Fingerprint(
    definingClass = "Lcom/emanuelef/remote_capture/activities/AboutActivity;",
    name = "onCreateMenu",
    returnType = "V",
    parameters = listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/MenuInflater;",
            name = "inflate",
            parameters = listOf("I", "Landroid/view/Menu;"),
            returnType = "V",
        ),
    ),
)
