package io.github.jordanwoodson.patches.twitch.chatbars

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags

// Native live chat's view delegate (layout chat_view_delegate): its constructor takes the activity and the
// inflated chat, and looks the chat's containers up in this order, the message input's and the header's among them.
internal object ChatViewDelegateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V", parameters = listOf("L", "Landroid/view/View;", "Z", "L", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "chat_message_input_view_container"),
        resourceLiteral(ResourceType.ID, "chat_header_container"),
        resourceLiteral(ResourceType.ID, "chat_main_content"),
    ),
)

// VOD chat inflates chomments_view instead of the live delegate. It looks up the title inside
// the padded header, then the popups that sit over the messages.
internal object ChatReplayDelegateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V", parameters = listOf("L", "L", "Landroid/view/ViewGroup;", "L", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "uploads_not_supported_view"),
        resourceLiteral(ResourceType.ID, "chomments_header_title"),
        resourceLiteral(ResourceType.ID, "chomments_list_popups"),
    ),
)
