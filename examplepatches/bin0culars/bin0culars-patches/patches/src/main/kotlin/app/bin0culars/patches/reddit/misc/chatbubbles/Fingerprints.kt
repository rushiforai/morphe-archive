package app.bin0culars.patches.reddit.misc.chatbubbles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object ChatQuickActionsSheetInitFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/feature/chats/sheets/quickactions/ChatQuickActionsBottomSheetScreen;",
    name = "<init>",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("arg_actions"),
    ),
)

internal object ChatQuickActionLabelFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Lcom/reddit/matrix/feature/chats/actions/QuickActionType;",
        "L",
    ),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "matrix_chats_mute"),
        resourceLiteral(ResourceType.STRING, "matrix_chats_pin"),
    ),
)

internal object ChatsScreenQuickActionFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/feature/chats/ChatsScreen;",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/reddit/matrix/feature/chats/actions/QuickActionType;",
    ),
)

internal object UnreadChatsScreenQuickActionFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/feature/chats/unread/UnreadChatsScreen;",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/reddit/matrix/feature/chats/actions/QuickActionType;",
    ),
)
