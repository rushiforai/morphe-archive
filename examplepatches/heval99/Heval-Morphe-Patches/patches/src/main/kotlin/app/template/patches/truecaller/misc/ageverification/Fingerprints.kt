package app.template.patches.truecaller.misc.ageverification

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// The class that wraps Google Play's age signals check (R8-renamed, q8x in 26.48.7). Its static
// initializer builds the code-to-name tables for the check's results and its error codes; these
// error names are Play's own (AgeSignalsErrorCode) and appear nowhere else in the app.
internal object AgeSignalsCheckerClassFingerprint : Fingerprint(
    strings = listOf(
        "PLAY_STORE_NOT_FOUND",
        "PLAY_STORE_VERSION_OUTDATED",
        "APP_NOT_OWNED",
        "SDK_VERSION_OUTDATED",
    ),
)

// The checker's error mapper: (errorCode) -> result. Only for a US or BR user it maps the error
// codes to "Age verification failed", "Something went wrong" or "Update required"; every other
// code and every other country get the shared pass object. Called only from the checker's two
// catch handlers (the age signals exception's getErrorCode(), and 0 for IllegalArgumentException).
internal object AgeSignalsErrorMapperFingerprint : Fingerprint(
    classFingerprint = AgeSignalsCheckerClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("I"),
    strings = listOf("US", "BR"),
)
