package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.InstructionLocation.MatchBeforeImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val HOME_ACTIVITY_TYPE = "Lbitpit/launcher/ui/HomeActivity;"
internal const val NO_WEATHER_DATA_TYPE = "Lbitpit/launcher/weather/NoWeatherDataException;"
internal const val ICON_VIEW_TYPE = "Lbitpit/launcher/ui/CloseAppAnimationView;"
private const val LIST_TYPE = "Lbitpit/launcher/ui/RubberBandLayout;"
private const val LOCK_SCREEN_SERVICE_TYPE = "Lbitpit/launcher/lock_screen/LockScreenService;"

internal object HomeNewIntentFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY_TYPE,
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

internal object HomeFocusChangedFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY_TYPE,
    name = "onWindowFocusChanged",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object HomePauseFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY_TYPE,
    name = "onPause",
    returnType = "V",
    parameters = listOf(),
)

internal object ServiceConnectedFingerprint : Fingerprint(
    definingClass = LOCK_SCREEN_SERVICE_TYPE,
    name = "onServiceConnected",
    returnType = "V",
    parameters = listOf(),
)

internal object ServiceUnbindFingerprint : Fingerprint(
    definingClass = LOCK_SCREEN_SERVICE_TYPE,
    name = "onUnbind",
    returnType = "Z",
    parameters = listOf("Landroid/content/Intent;"),
)

private object AccountFlagsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    // A class with four flags starts the same way but ends differently.
    filters = listOf(string("E(1="), string(", 2="), string(")")),
)

/** The account state: Pro, account access and trial. */
internal object AccountFlagsConstructorFingerprint : Fingerprint(
    classFingerprint = AccountFlagsToStringFingerprint,
    name = "<init>",
    parameters = listOf("Z", "Z", "Z"),
)

/** Compares the Pro flag with the stored account token when an app entry is updated. The strings are `pro":true` in base64. */
internal object ProTokenCheckFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = { AccountFlagsConstructorFingerprint.originalClassDef.type },
            type = "Z",
        ),
        string("byI6dHJ1"),
        string("cm8iOnRy"),
        string("cHJvIjp0"),
    ),
)

/** `DynamicAnimation.cancel()` from AndroidX. */
internal object CancelSpringFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Animations may only be canceled from the same thread as the animation handler")),
)

/** Slides the list in on the way home. The list has a second spring, which this activity does not use. */
internal object ReturnHomeFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY_TYPE,
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = LIST_TYPE,
            type = { CancelSpringFingerprint.originalClassDef },
        ),
    ),
)

/** Only drags use this overload. The springs set the offset through the one that takes a float. */
internal object DragListFingerprint : Fingerprint(
    definingClass = LIST_TYPE,
    name = "setOverscroll",
    returnType = "V",
    parameters = listOf("I"),
)

/** The coroutine that asks Niagara's server for the forecast, one of several merged into the same method. */
internal object FetchWeatherFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("weather2"),
        // Back to the start of the coroutine: its language, location, step and repository.
        checkCast("Ljava/lang/String;", MatchBeforeWithin(8)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", location = MatchBeforeImmediately()),
        checkCast("L", MatchBeforeImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", location = MatchBeforeImmediately()),
        fieldAccess(opcode = Opcode.IGET, definingClass = "this", type = "I", location = MatchBeforeAnywhere()),
        checkCast("L", MatchBeforeWithin(4)),
        // The coordinates in the request.
        fieldAccess(opcode = Opcode.IGET, type = "F"),
        string("lat"),
        fieldAccess(opcode = Opcode.IGET, type = "F"),
        string("long"),
        // The server's answer, just before it is stored.
        checkCast("Ljava/lang/String;"),
        methodCall(smali = "Ljava/lang/System;->currentTimeMillis()J", location = MatchAfterImmediately()),
        // The error without an account.
        newInstance(NO_WEATHER_DATA_TYPE),
        string("st missing", MatchAfterImmediately()),
        literal(6, location = MatchAfterImmediately()),
        methodCall(definingClass = NO_WEATHER_DATA_TYPE, name = "<init>", location = MatchAfterImmediately()),
        opcode(Opcode.THROW, MatchAfterImmediately()),
    ),
)

internal object LongPressWeatherFingerprint : Fingerprint(
    filters = listOf(
        string("uk.co.openweather.MainActivity"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "setClassName", location = MatchAfterWithin(8)),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Intent;", "Landroid/content/Context;", "Landroid/view/View;"),
            location = MatchAfterWithin(8),
        ),
    ),
)

/** What the icon search looks for: an app and the message that answers the search. */
internal object ClosingAppConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("L", "Landroid/os/Message;"),
)

internal object ClosingAppKeyConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/ComponentName;", "Landroid/os/UserHandle;"),
)

/** Sends the position of the found icon to the system's launcher. */
internal object SendIconPositionFingerprint : Fingerprint(
    definingClass = ICON_VIEW_TYPE,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = "Landroid/graphics/RectF;"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = { ClosingAppConstructorFingerprint.originalClassDef },
        ),
        string("gesture_nav_contract_icon_position"),
    ),
)

private const val SHOW_KEYBOARD =
    "Landroid/view/inputmethod/InputMethodManager;->showSoftInput(Landroid/view/View;I)Z"

/** Asks for the keyboard when the search page opens, but only if the search field does not have the focus yet. */
internal object OpenSearchKeyboardFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(smali = "Landroid/view/View;->setEnabled(Z)V"),
        methodCall(smali = "Landroid/view/View;->hasFocus()Z", location = MatchAfterWithin(4)),
        methodCall(smali = "Landroid/view/View;->requestFocus()Z", location = MatchAfterWithin(4)),
        methodCall(smali = SHOW_KEYBOARD, location = MatchAfterWithin(8)),
    ),
)

/** Asks for the keyboard when Niagara's search page is already open. One of several events in the same method. */
internal object ShowSearchKeyboardFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        // The search page and its field.
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = HOME_ACTIVITY_TYPE),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(5)),
        methodCall(smali = "Landroid/view/View;->requestFocus()Z", location = MatchAfterImmediately()),
        methodCall(smali = SHOW_KEYBOARD, location = MatchAfterWithin(8)),
    ),
)
