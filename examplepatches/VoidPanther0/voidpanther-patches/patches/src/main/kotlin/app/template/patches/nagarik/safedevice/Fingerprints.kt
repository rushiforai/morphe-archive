package app.template.patches.nagarik.safedevice

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * safe_device's isJailBroken aggregate, Lie/b;->S(Landroid/content/Context;)Z.
 * The class name is R8-obfuscated, so the fingerprint uses the Build.BRAND
 * branch and the vendor strings it compares against.
 */
object SafeDeviceJailBrokenFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Landroid/os/Build;",
            name = "BRAND",
            type = "Ljava/lang/String;",
            opcode = Opcode.SGET_OBJECT,
        ),
        string("redmi"),
        string("poco"),
        string("samsung"),
        string("vivo"),
    ),
)
