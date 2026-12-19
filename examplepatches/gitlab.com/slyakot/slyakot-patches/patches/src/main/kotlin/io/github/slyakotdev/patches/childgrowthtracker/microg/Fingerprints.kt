package io.github.slyakotdev.patches.childgrowthtracker.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The Credential Manager Google ID request builder in this app
 * (`d71.onGetCredential(...)` in A.2026.11.12).
 *
 * It requests a Google ID token with `setIsSystemProviderRequired(true)`, which restricts
 * the request to pre-installed system credential providers. MicroG RE's Google ID provider
 * is user-installed, so the flag must be cleared for MicroG to be offered.
 */
object CredentialManagerGoogleIdFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "L",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "L",
    ),
    filters = listOf(
        string("com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"),
        methodCall(name = "setIsSystemProviderRequired"),
    ),
)
