package io.github.jordanwoodson.patches.twitch.streaminfo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// The stream info bar under the native player (layout player_metadata_view_extended: avatar, channel name,
// title, category and the Follow/Subscribe button row): its view delegate's constructor takes the context and
// the inflated bar, and looks the bar's views up in this order.
internal object StreamInfoBarFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V", parameters = listOf("Landroid/content/Context;", "Landroid/view/View;", "L", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "metadata_buttons_container"),
        resourceLiteral(ResourceType.ID, "metadata_video_metadata"),
        resourceLiteral(ResourceType.ID, "collapsed_follow_sub_button_container"),
    ),
)

// The state of that bar's button row while it shows: the buttons, in order, and what a notification choice
// does. The row and the player's landscape controls are both drawn from it.
internal object StreamInfoButtonsFingerprint : Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    strings = listOf("Visible(buttons=", ", onNotificationSettingSelected="),
)

// The same for the buttons in chat's header, which shows Follow while the bar is folded away.
internal object ChatHeaderButtonsFingerprint : Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    strings = listOf("Visible(buttons=", ", isViewerFollowing="),
)

/**
 * A button of either row, which the extension tells apart by this name: each is an object whose toString
 * returns exactly [name].
 */
internal fun channelButtonFingerprint(name: String) = Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    custom = { method, _ ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        code.size == 2 && code[0].opcode == Opcode.CONST_STRING &&
            ((code[0] as ReferenceInstruction).reference as StringReference).string == name
    },
)
