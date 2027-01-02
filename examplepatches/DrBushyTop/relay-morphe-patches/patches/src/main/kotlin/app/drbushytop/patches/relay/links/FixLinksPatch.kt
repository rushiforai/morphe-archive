package app.drbushytop.patches.relay.links

import app.drbushytop.patches.relay.Relay
import app.drbushytop.patches.relay.media.fixVideoCrashesPatch
import app.drbushytop.patches.relay.media.imageLinkFilterPatch
import app.drbushytop.patches.relay.media.openRedditImagesInViewerPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val LINKS = "Lapp/drbushytop/extension/relay/RedditLinks;"
private const val GALLERIES = "Lapp/drbushytop/extension/relay/GalleryLinks;"
private const val POST = "Lreddit/news/oauth/reddit/model/links/RedditLink;"
private const val SEARCH = "Lreddit/news/listings/search/SearchFragmentRecyclerview;"
private const val MANAGER = "Lreddit/news/listings/links/managers/LinksUrlManager;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val GET_ACTIVITY = "$FRAGMENT->getActivity()Landroidx/fragment/app/FragmentActivity;"
private const val STORY = "Lreddit/news/data/DataStory;"
private const val MEDIA_LINKS = "Lapp/drbushytop/extension/relay/RedditMediaLinks;"
private const val PLAYER = "Lreddit/news/previews/ActivityPreview;"
private const val API = "Lreddit/news/oauth/reddit/RedditApi;"

private object PreviewApiFingerprint : Fingerprint(
    definingClass = "Lreddit/news/previews/ActivityPreview_MembersInjector;",
    returnType = "V",
    parameters = listOf(PLAYER, API),
)

private object PreviewBackFingerprint : Fingerprint(
    definingClass = PLAYER,
    name = "onBackPressed",
    returnType = "V",
    parameters = emptyList(),
)

private object CommentsUrlSetupFingerprint : Fingerprint(
    definingClass = "Lreddit/news/WebAndCommentsFragment;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Z"),
    strings = listOf("UrlSetup commentsOnly = "),
)

/** IntentFilterActivity#a routes external links, including the rewrite of v.redd.it to /video/. */
private object ExternalLinkFingerprint : Fingerprint(
    definingClass = "Lreddit/news/IntentFilterActivity;",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("https://www.reddit.com/video/"),
)

private object ListingLinkFingerprint : Fingerprint(
    definingClass = "Lreddit/news/utils/UrlLinkClickManager;",
    parameters = listOf("Ljava/lang/String;", "Landroidx/fragment/app/FragmentActivity;"),
    returnType = "V",
    strings = listOf("SearchFragment", "SubredditFragment"),
)

private object CommentLinkFingerprint : Fingerprint(
    definingClass = "Lreddit/news/WebAndCommentsFragment;",
    parameters = listOf("Ljava/lang/String;", "Z"),
    returnType = "V",
    strings = listOf("SearchFragment", "SubredditFragment"),
)

private object ParsePostFingerprint : Fingerprint(
    definingClass = POST,
    name = "make",
    parameters = emptyList(),
    returnType = "V",
)

private object SharePreviewFingerprint : Fingerprint(
    definingClass = PLAYER,
    name = "G0",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

private object SearchLinkFingerprint : Fingerprint(
    definingClass = "Lreddit/news/listings/search/managers/TopBarManager;",
    name = "<init>",
    filters = listOf(methodCall(definingClass = SEARCH, name = "S")),
)

private object ProfileFingerprint : Fingerprint(
    definingClass = "Lreddit/news/RedditNavigation;",
    name = "L",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(methodCall(definingClass = "Lreddit/news/listings/profile/ProfileFragmentRecyclerview;", name = "Y3")),
)

private object FeedFingerprint : Fingerprint(
    definingClass = "Lreddit/news/listings/links/LinksFragmentRecyclerView;",
    name = "a5",
    parameters = listOf("Lreddit/news/oauth/reddit/model/base/RedditSubscription;"),
    filters = listOf(methodCall(definingClass = MANAGER, name = "m")),
)

@Suppress("unused")
val fixLinksPatch = bytecodePatch(
    name = "Fix links and media",
    description = "Opens shared images, GIFs, videos and galleries in Relay. Back opens the original " +
        "post when available. Opens thread links in comments, preserves searches, feed sorting and " +
        "profile tabs, and fixes video crashes, Imgur albums and share links after login refresh.",
    default = true,
) {
    compatibleWith(*Relay.compatibility)
    dependsOn(
        openRedditImagesInViewerPatch, imageLinkFilterPatch, fixImgurAlbumLinksPatch,
        fixShareLinksAfterLoginRefreshPatch, fixVideoCrashesPatch,
    )
    extendWith(Relay.EXTENSION)
    execute {
        ExternalLinkFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $LINKS->open(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // Relay has separate link handlers in listings and comments.
        listOf(ListingLinkFingerprint, CommentLinkFingerprint).forEach { router ->
            val activity = if (router === ListingLinkFingerprint) {
                "move-object v0, p2"
            } else {
                "invoke-virtual { p0 }, $GET_ACTIVITY\nmove-result-object v0"
            }
            router.method.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        $activity
                        invoke-static { v0, p1 }, $LINKS->openWeb(Landroid/app/Activity;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :original
                        return-void
                    """,
                    ExternalLabel("original", getInstruction(0)),
                )
            }
        }
        ParsePostFingerprint.method.addInstruction(
            0, "invoke-static { p0 }, $GALLERIES->remember($POST)V",
        )
        SharePreviewFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $PLAYER->c:Ljava/lang/String;
                sget v1, $PLAYER->a0:I
                invoke-static { p1, v0, v1 }, $GALLERIES->share(Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;
                move-result-object p1
            """,
        )
        SearchLinkFingerprint.method.apply {
            val index = SearchLinkFingerprint.instructionMatches.last().index
            val call = getInstruction<FiveRegisterInstruction>(index)
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, $LINKS->submitSearch(${SEARCH}Ljava/lang/String;)V",
            )
        }
        // The zero passed for the profile tab is reused as the transition type afterwards.
        ProfileFingerprint.method.apply {
            val index = ProfileFingerprint.instructionMatches.last().index
            val call = getInstruction<FiveRegisterInstruction>(index)
            addInstruction(index + 2, "const/4 v${call.registerD}, 0x0")
            addInstructions(
                index,
                """
                    invoke-static { p0 }, $LINKS->takeSection(Landroid/app/Activity;)I
                    move-result v${call.registerD}
                """,
            )
        }
        // Apply the shared sort after the stored default and before the first label and request.
        FeedFingerprint.method.apply {
            val index = FeedFingerprint.instructionMatches.last().index
            val manager = getInstruction<FiveRegisterInstruction>(index).registerC
            addInstructions(
                index,
                """
                    invoke-virtual { p0 }, $GET_ACTIVITY
                    move-result-object v0
                    invoke-static { v0, v$manager }, $LINKS->applySort(Landroid/app/Activity;$MANAGER)V
                """,
            )
        }
        // Dagger hands the player its Reddit client when the activity starts.
        PreviewApiFingerprint.method.addInstruction(
            0, "invoke-static { p0, p1 }, $MEDIA_LINKS->lookup(Landroid/app/Activity;$API)V",
        )
        PreviewBackFingerprint.method.addInstruction(
            0, "invoke-static { p0 }, $MEDIA_LINKS->onBack(Landroid/app/Activity;)V",
        )
        // After downloading the post Relay calls URL setup again with commentsOnly=false.
        // Keep the comments visible when Back brought us here from an external preview.
        CommentsUrlSetupFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { p0 }, Landroidx/fragment/app/Fragment;->getArguments()Landroid/os/Bundle;
                    move-result-object v0
                    invoke-virtual { p0 }, $GET_ACTIVITY
                    move-result-object v1
                    iget-object v2, p0, Lreddit/news/WebAndCommentsFragment;->currentStory:$STORY
                    invoke-static { v0, v1, v2 }, $LINKS->showComments(Landroid/os/Bundle;Landroid/app/Activity;$STORY)Z
                    move-result v0
                    if-eqz v0, :original
                    const/4 p2, 0x1
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
