package app.template.patches.nagarik.screenshot

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * screen_protector's method channel handler, Lrb/a;->onMethodCall(...).
 * The class name is R8-obfuscated, so the fingerprint anchors on the
 * FLAG_SECURE constant (0x2000) and the channel method names around it.
 */
object ScreenProtectorFlagsFingerprint : Fingerprint(
    name = "onMethodCall",
    returnType = "V",
    parameters = listOf(
        "Lio/flutter/plugin/common/MethodCall;",
        "Lio/flutter/plugin/common/MethodChannel\$Result;",
    ),
    filters = listOf(
        literal(0x2000),
        string("preventScreenshotOff"),
        string("protectDataLeakageOn"),
        methodCall(definingClass = "Landroid/view/Window;", name = "setFlags"),
    ),
)
