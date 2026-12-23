package io.github.jordanwoodson.patches.kick.signin

import app.morphe.patcher.Fingerprint

// Play services' library and React Native Google Sign-In keep their class names in Kick.

/** Opens Google's account screen from the library's own activity. */
internal object SignInScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/auth/api/signin/internal/SignInHubActivity;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("com.google.android.gms.auth.GOOGLE_SIGN_IN"),
)

/** Asks for the access token that Kick sends to its server beside the ID token. */
internal object AccessTokenFingerprint : Fingerprint(
    definingClass = "Lcom/reactnativegooglesignin/RNGoogleSigninModule\$AccessTokenRetrievalTask;",
    name = "insertAccessTokenIntoUserProperties",
    returnType = "V",
)
