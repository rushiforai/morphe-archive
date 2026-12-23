package io.github.jordanwoodson.patches.twitch.backspace

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags

// The emote picker's view delegate (layout emote_picker): its constructor takes the context and the inflated
// picker and looks up the bottom bar's buttons, the keyboard button first and the backspace button last.
internal object EmotePickerBarFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V", parameters = listOf("Landroid/content/Context;", "Landroid/view/View;", "L", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "show_keyboard_button"),
        resourceLiteral(ResourceType.ID, "delete_emote_button"),
    ),
)

// The picker's backspace arriving at a message field, in chat's and in whispers' presenter: Twitch sends the field
// a KeyEvent(ACTION_DOWN, KEYCODE_DEL).
internal object EmotePickerDeleteFingerprint : Fingerprint(
    name = "invoke", returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        literal(67),
        methodCall(smali = "Landroid/view/KeyEvent;-><init>(II)V", location = MatchAfterImmediately()),
        methodCall(smali = "Landroid/view/View;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z", location = MatchAfterWithin(1)),
    ),
)

// What a tap on one of the picker's emotes sends: the emote's code, its ID and whether it was a recent one.
internal object EmoteMessageInputFingerprint : Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    strings = listOf("EmoteMessageInput(code=", ", emoteId="),
)
