package app.template.patches.nagarik.developerstatus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * safe_device's onMethodCall, Lzb/a;->onMethodCall(...), at the developer-mode
 * and USB-debugging branches. The class name is R8-obfuscated; the fingerprint
 * follows the two settings reads and the moves that turn their result true.
 */
object SafeDeviceDeveloperStatusFingerprint : Fingerprint(
    name = "onMethodCall",
    returnType = "V",
    parameters = listOf(
        "Lio/flutter/plugin/common/MethodCall;",
        "Lio/flutter/plugin/common/MethodChannel\$Result;",
    ),
    filters = listOf(
        string("isDevelopmentModeEnable"),
        string("development_settings_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
        ),
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.MOVE, InstructionLocation.MatchAfterImmediately()),
        string("usbDebuggingCheck"),
        string("adb_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
        ),
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.MOVE, InstructionLocation.MatchAfterImmediately()),
    ),
)
