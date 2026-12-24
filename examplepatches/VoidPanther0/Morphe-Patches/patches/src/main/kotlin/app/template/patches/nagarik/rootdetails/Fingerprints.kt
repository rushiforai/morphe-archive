package app.template.patches.nagarik.rootdetails

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * Detail checks behind safe_device's root report. Each is a static ()Z
 * method, and each is a distinct check, so each has its own fingerprint.
 * Class and method names are R8-obfuscated; the string sets anchor them.
 */

/** Lie/b;->N()Z: obvious root-management paths. */
object ObviousRootPathsFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("/data/local/tmp/supersu"),
        string("/system/priv-app/SuperSU/SuperSU.apk"),
        methodCall(definingClass = "Ljava/io/File;", name = "exists"),
    ),
)

/** Lie/b;->Q()Z: dangerous build properties. */
object DangerousBuildPropsFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("eng"),
        string("userdebug"),
        fieldAccess(
            definingClass = "Landroid/os/Build;",
            name = "TAGS",
            opcode = Opcode.SGET_OBJECT,
        ),
        string("dev-keys"),
        string("test-keys"),
    ),
)

/** Lie/b;->j()Z: emulator fingerprint and model strings. */
object EmulatorFingerprintStrings : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("generic"),
        string("google_sdk"),
        string("Genymotion"),
        string("goldfish"),
        string("ranchu"),
    ),
)

/** Lie/b;->k()Z: su binary paths. */
object SuBinaryPathsFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("/su/bin/su"),
        string("/system/sd/xbin/su"),
        methodCall(definingClass = "Ljava/io/File;", name = "exists"),
    ),
)

/*
 * Lg9/e0;->z()Z: a second su path scan. Its string list is nearly identical
 * to k(), so the fingerprint pins the ordered strings that only this scan has.
 */
object SecondarySuPathScanFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("/system/bin/failsafe/su"),
        string("/data/local/su"),
        string("/system/app/Superuser.apk"),
        string("/sbin/su"),
    ),
)
