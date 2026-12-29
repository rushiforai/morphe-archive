/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn (https://github.com/hxreborn/morphe-patches)
 * Copyright © 2026 HaiGH-Space (morphe-patches)
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Maps and CredentialManager fingerprints ported from hxreborn/morphe-patches (Fingerprints.kt).
 */
package com.nth.patches.shared.misc.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Target fingerprints for Google Play Services / MicroG availability checks.
 */

// 1. GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(Context, int) -> int
object ApiAvailabilityLightCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

// 2. GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(Context) -> int
object ApiAvailabilityLightContextCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;")
)

// 3. GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) -> int
object PlayServicesUtilLightCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

// 4. GooglePlayServicesUtilLight.ensurePlayServicesAvailable(Context, int) -> void
object PlayServicesUtilLightEnsureFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I")
)

// 5. Obfuscated GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) -> int
object ObfuscatedPlayServicesUtilCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("GooglePlayServicesUtil")
)

// 6. Obfuscated GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context) -> int
object ObfuscatedPlayServicesUtilContextCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("GooglePlayServicesUtil")
)

internal object MapsCreatorFingerprint : Fingerprint(
    strings = listOf("com.google.android.gms.maps.internal.CreatorImpl"),
)

private const val MAPS_MIN_GMS_APK_VERSION = 13400000

internal object MapsPlayServicesCheckFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    filters = listOf(
        literal(MAPS_MIN_GMS_APK_VERSION),
        methodCall(returnType = "I", opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;" },
)

private const val ANDROID_BUTTON1_ID = 0x1020019

internal object MapUnavailableMessageFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/LinearLayout;", name = "<init>"),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setText"),
        methodCall(definingClass = "Landroid/widget/Button;", name = "<init>"),
        literal(ANDROID_BUTTON1_ID),
    ),
)

internal const val KOTLIN_RESULT_CLASS = "Lkotlin/Result;"

internal object GetCredentialSuccessToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("GetCredentialSuccess(credential=")),
)

internal object GetCredentialFailureToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("GetCredentialFailure(type=")),
)

internal object ObfuscatedResultToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    filters = listOf(string("Success(")),
    custom = { _, classDef -> classDef.type != KOTLIN_RESULT_CLASS },
)

private const val NO_ACTIVITY_FAILURE_WINDOW = 2

internal object GetCredentialHandlerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "isEmpty"),
        opcode(Opcode.IF_NEZ),
        string("No activity available", location = MatchAfterWithin(NO_ACTIVITY_FAILURE_WINDOW)),
        string("CredentialManager requires a serverClientId."),
        opcode(Opcode.INVOKE_STATIC, location = MatchAfterWithin(1)),
    ),
)

private const val CLIENT_ID_ACTIVITY_WINDOW = 3

internal object InlinedGetCredentialHandlerFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("CredentialManager requires a serverClientId."),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "length",
            parameters = emptyList(),
            returnType = "I",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        fieldAccess(
            type = "Landroid/app/Activity;",
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterWithin(CLIENT_ID_ACTIVITY_WINDOW),
        ),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        string("No activity available", location = MatchAfterWithin(NO_ACTIVITY_FAILURE_WINDOW)),
        methodCall(
            name = "invoke",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            parameters = listOf(
                "Landroid/content/Context;",
                "L",
                "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;",
                "L",
            ),
            returnType = "V",
            opcode = Opcode.INVOKE_VIRTUAL_RANGE,
        ),
    ),
)

private const val PRE_U_MIN_GMS_APK_VERSION = 252400000

internal object PlayServicesGetCredentialRoutingFingerprint : Fingerprint(
    name = "onGetCredential",
    returnType = "V",
    filters = listOf(
        literal(PRE_U_MIN_GMS_APK_VERSION),
        methodCall(name = "isAvailableOnDevice", parameters = listOf("I"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object CredentialProviderFrameworkAvailabilityFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(fieldAccess(type = "Landroid/credentials/CredentialManager;")),
)
