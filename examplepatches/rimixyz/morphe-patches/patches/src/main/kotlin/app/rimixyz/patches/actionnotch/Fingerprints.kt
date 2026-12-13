package app.rimixyz.patches.actionnotch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * The central premium getter of the preferences wrapper.
 *
 * It returns true when either of two obfuscated boolean preference keys is set: one written by
 * the one-time product flow and one by the subscription flow. Every premium check in the app
 * (locked gestures and actions, the upgrade screens, and the ad manager gate) funnels through
 * this getter, so it is the single stable anchor for the entitlement. The two preference keys
 * are matched as literals so the fingerprint survives further obfuscation of class and member
 * names.
 */
internal object PremiumGetterFingerprint : Fingerprint(
    definingClass = "Lg63;",
    name = "E",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lg63;", name = "a", opcode = Opcode.SGET_OBJECT),
        string("jl345j34lk5j34lk5j43lk5j34lk5j43"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),
        string("lk32j4l23kj423lk4jlk2j4l23"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

/**
 * The manifest names the PairIP wrapper as the application class. Its attachBaseContext starts a
 * license check before delegating to the real application, and a failed check opens an activity
 * that closes the app. The check call is the only startup trigger of the check.
 */
internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "checkLicense",
            returnType = "V",
        ),
    ),
)
