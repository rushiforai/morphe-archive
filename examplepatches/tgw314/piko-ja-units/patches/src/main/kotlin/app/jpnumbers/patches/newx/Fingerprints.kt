package app.jpnumbers.patches.newx

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The shared abbreviated-count formatter of the X app. Its body is the only method in the
 * app holding both of these format-name constants, so the fingerprint does not depend on
 * the R8-merged class or method name, which changes between app versions.
 */
object AbbreviatedNumberFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("J", "Ljava/lang/Integer;", "Z"),
    filters = listOf(
        string("abbreviated0DecimalFormat"),
        string("abbreviated1DecimalFormat"),
    ),
)
