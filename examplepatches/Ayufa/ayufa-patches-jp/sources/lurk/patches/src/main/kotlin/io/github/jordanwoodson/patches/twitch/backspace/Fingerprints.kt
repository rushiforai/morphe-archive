package io.github.jordanwoodson.patches.twitch.backspace

import app.morphe.patcher.Fingerprint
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
