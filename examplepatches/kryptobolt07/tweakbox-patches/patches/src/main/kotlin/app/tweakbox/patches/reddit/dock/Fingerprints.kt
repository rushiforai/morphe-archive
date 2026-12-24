package app.tweakbox.patches.reddit.dock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Builds the bottom bar's tab list: reads the session mode to pick You or Incognito, gathers the tab models with
 * `Arrays.asList` and copies the non-null ones into an `ArrayList`.
 */
internal object BottomTabListFingerprint : Fingerprint(
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(type = "Lcom/reddit/session/mode/common/SessionMode;"),
        methodCall(definingClass = "Ljava/util/Arrays;", name = "asList"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
    ),
)

/** Handles bottom bar tab clicks, including Post creation and the logged-out profile bottom sheet. */
internal object BottomNavClickFingerprint : Fingerprint(
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = "Lcom/reddit/launch/bottomnav/BottomNavTab;", name = "Post"),
        fieldAccess(definingClass = "Lcom/reddit/common/editusername/presentation/CreatePostType;", name = "BOTTOM_BAR"),
        methodCall(definingClass = "Lcom/reddit/screens/loggedoutbottomsheet/LoggedOutBottomSheetScreen;", name = "<init>"),
    ),
)

/** Handles app shortcut launches on BottomNavScreen, including global Search via `typeaheadNavigator`. */
internal object BottomNavAppShortcutFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/launch/bottomnav/BottomNavScreen\$applyAppShortcut\$1;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("typeaheadNavigator"),
        fieldAccess(definingClass = "Lcom/reddit/domain/model/search/OriginElement;", name = "SEARCH_BAR"),
        methodCall(definingClass = "Lcom/reddit/domain/model/search/SearchCorrelation;", name = "<init>"),
    ),
)

/** The chat list names the bottom bar tab it belongs to, which Reddit answers with Notifications. */
internal object ChatListTabFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/screen/matrix/MatrixScreen;",
    parameters = emptyList(),
    returnType = BOTTOM_NAV_TAB,
    filters = listOf(fieldAccess(definingClass = BOTTOM_NAV_TAB, name = "UnifiedInbox")),
)

/** Discover chats, opened from the chat list, answers the same. */
internal object ChatDiscoverTabFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/feature/discovery/allchatscreen/DiscoverAllChatsScreen;",
    parameters = emptyList(),
    returnType = BOTTOM_NAV_TAB,
    filters = listOf(fieldAccess(definingClass = BOTTOM_NAV_TAB, name = "UnifiedInbox")),
)
