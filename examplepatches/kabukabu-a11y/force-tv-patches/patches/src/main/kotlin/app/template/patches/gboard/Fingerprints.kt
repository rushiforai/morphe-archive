package app.template.patches.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * The signing-certificate check inside TVLatinApp's initializer in
 * the leanback (Android TV) build of Gboard.
 *
 * TVLatinApp is not obfuscated, and the check is the only place in
 * the app that compares certificate bytes with Arrays.equals() and
 * then throws "APK is signed by unrecognized certificates: ...".
 * The equals() call comes first in the method; the message string
 * sits in the throw path after the comparison loop, so the filters
 * are listed in that order.
 *
 * This class only exists in the leanback build. The phone build of
 * Gboard has no TVLatinApp (and no TV keyboard UI), so applying the
 * patch to the phone build fails here instead of silently doing
 * nothing.
 */
object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/inputmethod/tv/TVLatinApp;",
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/Arrays;",
            name = "equals"
        ),
        string("APK is signed by unrecognized certificates: ")
    )
)
