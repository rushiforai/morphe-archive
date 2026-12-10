/*
 * Watch history for Instagram 452.1.0.53.64.
 *
 * Records the stories, posts, reels and profiles you open (never ads) and exposes the history through:
 *  - the story "..." menu, right below "Story likes", when the author's gear menu is NOT in the app;
 *  - the gear menu, when it is (it calls WatchHistory.show(Context) by reflection).
 * The gear is detected at runtime by the extension, so no patch dependency is needed and the two
 * bundles stay independent.
 *
 * Hooks (all fail the patch loudly when their anchor is missing, so a broken hook is never silent):
 *  - stories : the method that marks a story as consumed (structural fingerprint, from piko's story-seen
 *              hooks <https://github.com/crimera/piko>, GPLv3; see NOTICE.piko);
 *  - posts   : the feed row binder, found through the `row_feed_button_save` literal (from rex-ig-lite,
 *              see NOTICE.xboyrex). It only exists in the "view" UFI renderer, so the main feed is pinned
 *              to it, exactly like the download-button patch of the main bundle does;
 *  - reels   : the clips viewer pager and its swipe layout (same anchors as "Disable Reels scrolling");
 *  - profiles: the profile screen (UserDetailFragment) lifecycle;
 *  - ads     : Media's own "is ad" predicate, found through the feed ad-insertion method (same way the
 *              main bundle's "Disable ads" does) and compiled into WatchHistory.isAdMedia.
 */

package app.morphe.patches.instagram.watchhistory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.all.misc.resources.ResourceType
import app.morphe.patches.all.misc.resources.getResourceId
import app.morphe.patches.all.misc.resources.resourceMappingPatch
import app.morphe.patches.instagram.common.COMPATIBILITY_INSTAGRAM_452
import app.morphe.patches.instagram.common.EXTENSION_FILE
import app.morphe.patches.instagram.common.hookStoryMenu
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/wagg13/stories/WatchHistory;"
private const val USER_SESSION_CLASS = "Lcom/instagram/common/session/UserSession;"
private const val REEL_ITEM_CLASS = "Lcom/instagram/model/reels/ReelItem;"
private const val MEDIA_CLASS = "Lcom/instagram/feed/media/Media;"
private const val STRING_CLASS = "Ljava/lang/String;"
private const val USER_DETAIL_FRAGMENT = "Lcom/instagram/profile/fragment/UserDetailFragment;"

/** Marks the selected story as seen (fires when a story is shown). Parameters: ReelItem, reel. */
internal object ConsumedStoryFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(REEL_ITEM_CLASS, "L"),
    filters = listOf(
        methodCall(definingClass = REEL_ITEM_CLASS, parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.XOR_INT_LIT8, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        methodCall(parameters = listOf(USER_SESSION_CLASS, REEL_ITEM_CLASS), returnType = "I"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(definingClass = REEL_ITEM_CLASS, parameters = listOf(), returnType = "J"),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        methodCall(parameters = listOf(USER_SESSION_CLASS, "J"), returnType = "V", location = MatchAfterImmediately()),
        methodCall(definingClass = REEL_ITEM_CLASS, parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        methodCall(parameters = listOf(), returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        fieldAccess(type = STRING_CLASS, opcode = Opcode.IGET_OBJECT),
        fieldAccess(
            definingClass = REEL_ITEM_CLASS,
            type = MEDIA_CLASS,
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
        string("itas-android"),
        methodCall(definingClass = MEDIA_CLASS, parameters = listOf(STRING_CLASS, "I")),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)


/** Feed ad-insertion method: the only place that calls Media's boolean "is ad" predicate. */
internal object FeedAdInsertionFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("instagram_ad_async_ad_controller_action_success"),
        string("timeline_request"),
    ),
)

internal object ClipsViewPagerImplGetViewAtIndexFingerprint : Fingerprint(
    strings = listOf("ClipsViewPagerImpl_getViewAtIndex"),
)

internal object ClipsSwipeRefreshLayoutTouchFingerprint : Fingerprint(
    parameters = listOf("Landroid/view/MotionEvent;"),
    definingClass = "Linstagram/features/clips/viewer/ui/ClipsSwipeRefreshLayout;",
)

@Suppress("unused")
val watchHistoryPatch = bytecodePatch(
    name = "Watch history",
    description = "Keeps a local history of the stories, posts, reels and profiles you open, without ads. Open it from the story \"...\" menu, or from the settings gear menu if you enable the related patch.",
    // 452-only layout: keep it opt-in so a newer-target run never aborts on it.
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM_452)

    dependsOn(resourceMappingPatch)
    extendWith(EXTENSION_FILE)

    execute {
        // ---- story "..." menu entry (the extension skips it at runtime when the gear menu exists)
        hookStoryMenu(EXTENSION_CLASS)

        // ---- ads: compile Media's own "is ad" predicate into the extension
        val isAd = FeedAdInsertionFingerprint.matchAll(1..1).single().method.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter { it.definingClass == MEDIA_CLASS && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            .distinctBy { it.toString() }
            .singleOrNull() ?: throw PatchException("Missing unique feed ad predicate")
        Fingerprint(definingClass = EXTENSION_CLASS, name = "isAdMedia").method.addInstructions(
            0,
            """
                check-cast p0, $MEDIA_CLASS
                invoke-virtual {p0}, $isAd
                move-result p0
                return p0
            """.trimIndent(),
        )

        // ---- stories: record the story being shown. The ReelItem is the first declared parameter:
        // p0 in a static method, p1 in an instance method. The method has many registers, so p0/p1 map
        // above v15: the non-range invoke cannot encode them and must be the /range form.
        val consumed = ConsumedStoryFingerprint.method
        val reelItemRegister = if (AccessFlags.STATIC.isSet(consumed.accessFlags)) "p0" else "p1"
        consumed.addInstruction(
            0,
            "invoke-static/range {$reelItemRegister .. $reelItemRegister}, $EXTENSION_CLASS->recordStory(Ljava/lang/Object;)V",
        )

        // ---- posts: feed row binder
        hookFeedMediaBind(
            getResourceId(ResourceType.ID, "row_feed_button_save"),
            "$EXTENSION_CLASS->recordPost(Ljava/lang/Object;)V",
        )
        pinMainFeedToViewUfi()

        // ---- reels: viewer pager bind + swipe layout touches (throttled in the extension)
        val clipsCall = "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onClipsBind(Ljava/lang/Object;)V"
        ClipsViewPagerImplGetViewAtIndexFingerprint.method.addInstruction(0, clipsCall)
        ClipsSwipeRefreshLayoutTouchFingerprint.method.addInstruction(0, clipsCall)

        // ---- profiles: profile screen lifecycle (first one the class declares)
        val profileHook = listOf("onResume", "onViewCreated", "onStart").firstNotNullOfOrNull { name ->
            Fingerprint(definingClass = USER_DETAIL_FRAGMENT, name = name).matchOrNull()?.method
        } ?: throw PatchException("UserDetailFragment declares none of onResume/onViewCreated/onStart")
        profileHook.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onProfileScreen(Ljava/lang/Object;)V",
        )
    }
}
