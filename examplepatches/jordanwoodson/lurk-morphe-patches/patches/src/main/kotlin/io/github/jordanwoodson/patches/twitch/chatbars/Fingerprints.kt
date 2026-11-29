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
