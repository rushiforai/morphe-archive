/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported by hxreborn from MorpheApp/morphe-patches:
 * https://github.com/MorpheApp/morphe-patches/commit/31a66d95932f6ccf4e39a5804c750af72a606d15
 *
 * Based on Fingerprints.kt (commit 4d9f274); modified for StepsApp on 2026-12-28.
 */
package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ServicesVersionFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("com.google.android.gms"), string("GooglePlayServicesUtil")),
)

internal object ServicesAvailabilityFingerprint : Fingerprint(
    classFingerprint = ServicesVersionFingerprint,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(string("Google Play services out of date for ")),
)

internal object FrameworkCredentialsFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(fieldAccess(type = "Landroid/credentials/CredentialManager;")),
)

internal object MapPlaceholderFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf("Landroid/widget/FrameLayout;"),
    returnType = "V",
    filters = listOf(
        methodCall(smali = "Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V"),
        methodCall(smali = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"),
        methodCall(smali = "Landroid/widget/Button;-><init>(Landroid/content/Context;)V"),
        literal(0x1020019), // android.R.id.button1
    ),
)

/** Asks whether Play services are recent enough for the identity credentials service. */
internal object CredentialRoutingFingerprint : Fingerprint(
    name = "onGetCredential",
    returnType = "V",
    filters = listOf(
        literal(252400000),
        methodCall(name = "isAvailableOnDevice", parameters = listOf("I"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

/** Builds every request for Google Fit data. */
internal object FitReadRequestFingerprint : Fingerprint(
    parameters = listOf("Ljava/util/concurrent/TimeUnit;", "J", "J"),
    filters = listOf(string("Must add at least one data source (aggregated or detailed)")),
)
