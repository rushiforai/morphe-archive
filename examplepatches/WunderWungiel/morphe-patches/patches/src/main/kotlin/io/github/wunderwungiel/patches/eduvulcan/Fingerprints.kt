package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val WIDGET_CALLBACK_TYPE = "Lpl/edu/vulcan/component/WidgetsComponent\$getMessages\$1;"

internal object FlutterDisplayedFingerprint : Fingerprint(
    definingClass = "Lpl/edu/vulcan/MainActivity;",
    name = "onFlutterUiDisplayed",
    returnType = "V",
    parameters = listOf(),
)

internal object BuildCronetEngineFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/net/CronetEngine\$Builder;",
    name = "build",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "buildExperimental"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object WidgetReceiveFingerprint : Fingerprint(
    definingClass = "Lpl/edu/vulcan/widgets/MessagesWidgetProvider;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal object WidgetCallbackConstructorFingerprint : Fingerprint(
    definingClass = WIDGET_CALLBACK_TYPE,
    name = "<init>",
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal object WidgetCallbackErrorFingerprint : Fingerprint(
    definingClass = WIDGET_CALLBACK_TYPE,
    name = "error",
    returnType = "V",
)

internal object WidgetCallbackNotImplementedFingerprint : Fingerprint(
    definingClass = WIDGET_CALLBACK_TYPE,
    name = "notImplemented",
    returnType = "V",
)

internal object WidgetCallbackSuccessFingerprint : Fingerprint(
    definingClass = WIDGET_CALLBACK_TYPE,
    name = "success",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // The answer is null or not a string.
        opcode(Opcode.RETURN_VOID),
        string("messages"),
        methodCall(smali = "Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;)V"),
        // Loads the context for the broadcast into the register of `this`.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Landroid/content/Context;",
            location = MatchBeforeImmediately(),
        ),
        opcode(Opcode.RETURN_VOID),
    ),
)
