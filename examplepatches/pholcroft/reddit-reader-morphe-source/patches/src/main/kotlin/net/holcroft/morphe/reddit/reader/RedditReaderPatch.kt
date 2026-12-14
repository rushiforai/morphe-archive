package net.holcroft.morphe.reddit.reader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.ad.hideAdsPatch
import app.morphe.patches.reddit.layout.ask.hideAskButtonPatch
import app.morphe.patches.reddit.layout.collapseall.collapseAllCommentsPatch
import app.morphe.patches.reddit.layout.commentflair.hideCommentFlairsAndBadgesPatch
import app.morphe.patches.reddit.layout.commentlines.colorizeCommentIndentLinesPatch
import app.morphe.patches.reddit.layout.communities.hideCommunitiesShelfPatch
import app.morphe.patches.reddit.layout.feedscroll.keepFeedPositionPatch
import app.morphe.patches.reddit.layout.interactive.hideInteractivePostsPatch
import app.morphe.patches.reddit.layout.modern.disableModernHomePatch
import app.morphe.patches.reddit.layout.post.customizePostLayoutPatch
import app.morphe.patches.reddit.layout.postbuttons.hidePostButtonsPatch
import app.morphe.patches.reddit.layout.postswipe.disablePostDetailSwipePatch
import app.morphe.patches.reddit.layout.relatedposts.hideRelatedPostsSectionPatch
import app.morphe.patches.reddit.layout.reply.fullScreenReplyPatch
import app.morphe.patches.reddit.layout.videosforyou.hideVideosForYouShelfPatch
import app.morphe.patches.reddit.misc.collapsedcomments.rememberCollapsedCommentsPatch
import app.morphe.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SETTINGS = "Lapp/morphe/extension/reddit/settings/Settings;"
private const val BOOLEAN_SETTING = "Lapp/morphe/extension/shared/settings/BooleanSetting;"
private const val BOOLEAN = "Ljava/lang/Boolean;"
private val readerVersions = setOf("2026.40.0", "2026.49.0")

private val readerDefaults = setOf(
    "morphe_disable_modern_home",
    "morphe_disable_post_detail_swipe",
    "morphe_full_screen_reply",
    "morphe_hide_ask_button",
    "morphe_hide_comment_avatars",
    "morphe_hide_comment_community_badges",
    "morphe_hide_communities_shelf",
    "morphe_hide_feed_post_mod_badge",
    "morphe_hide_feed_post_subreddit_icon",
    "morphe_hide_feed_post_user_avatar",
    "morphe_hide_interactive_posts",
    "morphe_hide_post_award_button",
    "morphe_hide_post_repost_button",
    "morphe_hide_related_posts_section",
    "morphe_hide_videos_for_you_shelf",
)

@Suppress("unused")
val redditReaderPatch = patch(
    name = "Reddit Reader",
    description = "Defaults to Compact view, simplifies feeds and comments, and enables full-screen replies. " +
        "You can change the individual defaults in Morphe settings."
) {
    compatibleWith(COMPATIBILITY_REDDIT.excluding(
        *COMPATIBILITY_REDDIT.targets.mapNotNull { it.version }.filterNot(readerVersions::contains).toTypedArray(),
    ))

    dependsOn(
        collapseAllCommentsPatch,
        colorizeCommentIndentLinesPatch,
        compactFeedDefaultPatch,
        customizePostLayoutPatch,
        disableModernHomePatch,
        disablePostDetailSwipePatch,
        fullScreenReplyPatch,
        hideAdsPatch,
        hideAskButtonPatch,
        hideCommentFlairsAndBadgesPatch,
        hideCommunitiesShelfPatch,
        hideInteractivePostsPatch,
        hidePostButtonsPatch,
        hideRelatedPostsSectionPatch,
        hideVideosForYouShelfPatch,
        keepFeedPositionPatch,
        rememberCollapsedCommentsPatch,
    )

    execute {
        val initializer = mutableClassDefBy(SETTINGS).methods.single { it.name == "<clinit>" }
        val instructions = initializer.implementation!!.instructions.toList()
        val matched = mutableSetOf<String>()

        // The pinned extension loads each preference key immediately before its constructor.
        // Change only that constructor's fallback, so stored user choices still take precedence.
        for (index in instructions.indices.reversed()) {
            val keyLoad = instructions[index] as? ReferenceInstruction ?: continue
            val key = (keyLoad.reference as? StringReference)?.string ?: continue
            if (key !in readerDefaults) continue

            val constructor = instructions.getOrNull(index + 1) as? Instruction35c
            val reference = constructor?.reference as? MethodReference
            if (constructor == null || constructor.opcode != Opcode.INVOKE_DIRECT ||
                reference?.definingClass != BOOLEAN_SETTING || reference.name != "<init>" ||
                reference.parameterTypes.take(2) != listOf("Ljava/lang/String;", BOOLEAN) ||
                constructor.registerD != (keyLoad as? OneRegisterInstruction)?.registerA ||
                !matched.add(key)
            ) throw PatchException("Unexpected Reddit setting initializer for $key")

            val register = constructor.registerE
            initializer.addInstructions(index + 2, "sget-object v$register, $BOOLEAN->FALSE:$BOOLEAN")
            initializer.addInstructions(index + 1, "sget-object v$register, $BOOLEAN->TRUE:$BOOLEAN")
        }

        if (matched != readerDefaults) {
            throw PatchException("Missing Reddit setting defaults: ${readerDefaults - matched}")
        }
    }
}
