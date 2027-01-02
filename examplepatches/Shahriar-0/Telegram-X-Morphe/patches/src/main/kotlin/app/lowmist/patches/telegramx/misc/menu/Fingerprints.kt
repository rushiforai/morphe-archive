package app.lowmist.patches.telegramx.misc.menu

import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal const val MENU_EXTENSION_CLASS = "$EXTENSION_PACKAGE/menu/MenuHook;"
internal const val MESSAGE_MENU_EXTENSION_CLASS = "$EXTENSION_PACKAGE/menu/MessageMenuHook;"

internal const val MESSAGE_CLASS = $$"Lorg/drinkless/tdlib/TdApi$Message;"

/**
 * Creates the menu in the top right corner of a chat. "Direct messages" is the last item, and after
 * it the ids and titles of the items are used to open the menu.
 */
internal object ShowChatMenuFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "btn_openDirectMessages"),
        resourceLiteral(ResourceType.STRING, "DirectMessages", location = MatchAfterWithin(3)),
        methodCall(
            returnType = "V",
            parameters = listOf("[I", "[Ljava/lang/String;"),
            location = MatchAfterWithin(10)
        )
    )
)

/**
 * Called when an item of the menu is pressed. The parameter is the id of the item.
 */
internal object ChatMenuItemPressedFingerprint : Fingerprint(
    classFingerprint = ShowChatMenuFingerprint,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "btn_showPinnedMessage")
    )
)

/**
 * Called when a button at the top of a profile is pressed. Creates the menu of a person, and "Open cloud chat" is the
 * last item.
 */
internal object ShowProfileMenuFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "more_btn_cloudChat"),
        resourceLiteral(ResourceType.STRING, "OpenCloudChat", location = MatchAfterWithin(3)),
        methodCall(
            returnType = "V",
            parameters = listOf("[I", "[Ljava/lang/String;"),
            location = MatchAfterWithin(10)
        )
    )
)

/**
 * Called when an item of the menu is pressed. The parameter is the id of the item.
 */
internal object ProfileMenuItemPressedFingerprint : Fingerprint(
    classFingerprint = ShowProfileMenuFingerprint,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "more_btn_cloudChat")
    )
)

internal object AddMenuItemsExtensionFingerprint : Fingerprint(
    definingClass = MENU_EXTENSION_CLASS,
    name = "addItems"
)

/**
 * Opens the menu of a message. The first parameter has the message in a field.
 */
internal object ShowMessageMenuFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L",
        "[I",
        "[Ljava/lang/String;",
        "[I",
        "Ljava/lang/Object;",
        $$"Lorg/drinkless/tdlib/TdApi$ChatMember;",
        "Z"
    ),
    filters = listOf(
        fieldAccess(type = MESSAGE_CLASS)
    )
)

/**
 * Called when an item of the menu of a message is pressed. The second parameter is the id of the item. R8 merged other
 * menus into the same method.
 */
internal object MessageMenuItemPressedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "I"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "btn_messageViewList"),
        resourceLiteral(ResourceType.ID, "btn_messageRestrictMember")
    )
)

internal object AddMessageMenuItemsExtensionFingerprint : Fingerprint(
    definingClass = MESSAGE_MENU_EXTENSION_CLASS,
    name = "addItems"
)
