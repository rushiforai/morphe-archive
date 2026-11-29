package io.github.jordanwoodson.patches.twitch.streaminfo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags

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
