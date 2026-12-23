package io.github.jordanwoodson.patches.twitch.signin

import app.morphe.patcher.Fingerprint

private const val STRING = "Ljava/lang/String;"

/** The constructor of Credential Manager's "sign in with Google" option (nonce, authorized accounts only, auto select). */
internal object GoogleOptionFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(STRING, "Z", "Z"),
    strings = listOf("com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"),
)

/**
 * Credential Manager's choice of who answers a request: Android's own service from Android 14, or Play services'
 * library before that and for restored credentials.
 */
internal object CredentialProviderFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L", "Ljava/lang/Object;"),
    strings = listOf("androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL"),
)
