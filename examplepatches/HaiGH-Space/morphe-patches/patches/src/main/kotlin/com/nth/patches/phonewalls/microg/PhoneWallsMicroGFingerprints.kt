package com.nth.patches.phonewalls.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object PhoneWallsGoogleSignInFallbackFingerprint : Fingerprint(
    strings = listOf(
        "GoogleAuthUiHelper",
        "Primary credential request failed. Falling back to SignInWithGoogle.\n",
        "credential_primary",
    ),
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        string("credential", location = MatchAfterWithin(3)),
    ),
)

internal object CustomCredentialCtorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    strings = listOf("type should not be empty"),
)

internal object GetCredentialResponseConverterFingerprint : Fingerprint(
    strings = listOf(
        "GetSignInIntent",
        "Credential returned but no google Id found",
    ),
)

internal object GetCredentialCancelExceptionFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Ljava/lang/CharSequence;"),
    strings = listOf("android.credentials.GetCredentialException.TYPE_USER_CANCELED"),
)

private const val PRE_U_MIN_GMS_APK_VERSION = 252400000

internal object PlayServicesOnGetCredentialFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onGetCredential",
    returnType = "V",
    filters = listOf(literal(PRE_U_MIN_GMS_APK_VERSION)),
    custom = { method, _ ->
        method.parameterTypes.size == 5 &&
            method.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            method.parameterTypes[2].toString() == "Landroid/os/CancellationSignal;" &&
            method.parameterTypes[3].toString() == "Ljava/util/concurrent/Executor;"
    },
)
