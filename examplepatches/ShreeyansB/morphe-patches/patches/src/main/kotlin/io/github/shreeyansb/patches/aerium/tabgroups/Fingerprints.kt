package io.github.shreeyansb.patches.aerium.tabgroups

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchBeforeImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

private const val INCOGNITO_UTILS = "Lorg/chromium/chrome/browser/incognito/IncognitoUtils;"
private const val PROFILE = "Lorg/chromium/chrome/browser/profiles/Profile;"

/**
 * Index of the "Open in new tab in group" item in the items of the link context menu.
 */
private const val OPEN_IN_NEW_TAB_IN_GROUP_ITEM = 4

/**
 * Builds the items of the link context menu (ChromeContextMenuPopulator.buildContextMenu).
 * Aerium creates the "Open in new tab in group" item, but does not add it to the menu.
 */
internal object LinkContextMenuItemsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    strings = listOf("ContextMenuAndroid.Shown", "LinkWithInterestFor"),
    filters = listOf(
        methodCall(definingClass = INCOGNITO_UTILS, parameters = listOf(PROFILE), returnType = "Z"),
        // Creates "Open in new tab".
        methodCall(parameters = listOf("I", "Z"), location = MatchAfterWithin(5)),
        literal(OPEN_IN_NEW_TAB_IN_GROUP_ITEM, location = MatchAfterWithin(4)),
        // Creates "Open in new tab in group", the result is not used.
        methodCall(parameters = listOf("I", "Z"), location = MatchAfterImmediately()),
        // Adds "Open in new tab" to the menu.
        methodCall(
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Builds the items of the menu shown when long-pressing a tab in the grid tab switcher
 * (TabGridContextMenuCoordinator.buildMenuActionItems). Aerium checks if other tab groups exist,
 * but does not add the "Add tab to new group" or "Add tab to group" item.
 * The "Add to bookmarks" item is used as a template for the item.
 */
internal object TabGridContextMenuItemsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/chrome/browser/tab/Tab;",
            name = "getTabGroupId"
        ),
        // GroupWindowChecker.hasOtherGroups(Token), the result is not used.
        methodCall(
            parameters = listOf("Lorg/chromium/base/Token;"),
            returnType = "Z",
            location = MatchAfterWithin(8)
        ),
        // ListItemBuilder of "Edit bookmark".
        opcode(Opcode.NEW_INSTANCE, location = MatchAfterWithin(25)),
        methodCall(name = "<init>", location = MatchAfterImmediately()),
        // Title.
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchAfterWithin(2)),
        resourceLiteral(ResourceType.ID, "edit_bookmark", location = MatchAfterImmediately()),
        // Menu id.
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchAfterImmediately()),
        // Start icon.
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchAfterWithin(2)),
        // Incognito.
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, type = "Z", location = MatchAfterImmediately()),
        methodCall(name = "build", location = MatchAfterImmediately()),
        // Adds the item to the menu.
        methodCall(
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterWithin(2)
        ),
        resourceLiteral(ResourceType.ID, "add_to_bookmarks")
    )
)

/**
 * Creates the items of the menu shown when long-pressing the tab switcher button
 * (TabSwitcherActionMenuCoordinator). Its "Add tab to new group", "Add tab to group" and
 * "Move tab to group" items have the titles and the icon of the items of the tab grid menu,
 * which have obfuscated resource names.
 */
internal object TabSwitcherActionMenuItemFingerprint : Fingerprint(
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = INCOGNITO_UTILS, parameters = listOf(PROFILE), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.CONST, location = MatchAfterImmediately()),
        // Icon of the tab group items.
        opcode(Opcode.CONST, location = MatchAfterImmediately()),

        resourceLiteral(ResourceType.ID, "add_tab_to_new_group_menu_id"),
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchBeforeImmediately()),
        // "Add tab to new group".
        opcode(Opcode.CONST, location = MatchBeforeImmediately()),

        resourceLiteral(ResourceType.ID, "add_tab_to_group_menu_id"),
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchBeforeImmediately()),
        // "Add tab to group", when the tab is not in a group.
        opcode(Opcode.CONST, location = MatchBeforeImmediately()),
        opcode(Opcode.GOTO, location = MatchBeforeImmediately()),
        // "Move tab to group", when the tab is in a group.
        opcode(Opcode.CONST, location = MatchBeforeImmediately())
    )
)

private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"

/**
 * Drawing of a dragged card of the grid tab switcher (TabGridItemTouchHelperCallback.onChildDraw).
 * Chromium sets the card the dragged card is over as the hovered card, so that dropping it there
 * merges the cards into a tab group. Aerium finds the card, but always clears the hovered card.
 */
internal object TabGridDragChildDrawFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/graphics/Canvas;",
        RECYCLER_VIEW,
        "L",
        "F",
        "F",
        "I",
        "Z"
    ),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/chromium/chrome/browser/tasks/tab_management/TabListRecyclerView;",
            opcode = Opcode.SGET_BOOLEAN
        ),
        // TabListRecyclerView.getHoveredCardIndex(), inlined.
        methodCall(definingClass = "Landroid/graphics/Rect;", name = "setIntersect"),
        // Hovered card index.
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchAfterWithin(25)),
        // RecyclerView.findViewHolderForAdapterPosition().
        methodCall(
            definingClass = RECYCLER_VIEW,
            parameters = listOf("I"),
            location = MatchAfterImmediately()
        ),
        fieldAccess(opcode = Opcode.IGET, type = "I", location = MatchAfterImmediately()),
        methodCall(
            definingClass = RECYCLER_VIEW,
            parameters = listOf("I"),
            location = MatchAfterImmediately()
        ),
        // Selected card index.
        fieldAccess(opcode = Opcode.IGET, type = "I", location = MatchAfterWithin(3)),

        // Clears the hovered card index.
        literal(-1),
        fieldAccess(opcode = Opcode.IPUT, type = "I", location = MatchAfterImmediately()),
        // Clears the hover of the previous hovered card.
        opcode(Opcode.IF_EQ, location = MatchAfterImmediately()),
        // TabListModel.updateHoveredCardForHover(int, boolean).
        methodCall(
            parameters = listOf("I", "Z"),
            returnType = "V",
            location = MatchAfterWithin(2)
        )
    )
)

/**
 * Selection change of a card of the grid tab switcher, which merges the dragged card into the
 * hovered card when the drag ends (TabGridItemTouchHelperCallback.onSelectedChanged).
 * Used for the static helper methods of the callback, which have obfuscated names.
 */
internal object TabGridDragSelectedChangedFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("TabGrid.Drag.Start.", "TabGroup.Created.DropToMergeV2"),
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        // hasTabPropertiesModel(hoveredViewHolder).
        methodCall(
            returnType = "Z",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(2)
        ),
        // Layout type of the tab list.
        fieldAccess(opcode = Opcode.IGET_BYTE, type = "B"),
        // hasCollaboration(viewHolder).
        methodCall(
            returnType = "Z",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(3)
        ),
        // isPinnedRegularTab(viewHolder).
        methodCall(
            returnType = "Z",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(3)
        )
    )
)
