package app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.PROFILE_SECTION_CLASS
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.SELECTION_OPTION_CLASS
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.commentActionsFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.commentRowFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.commentScoreFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.commentSortFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.commentSortTitleFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.commentsBindingFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.mediaBadgeFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.postBadgesFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.postDescriptionFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.postHeaderFeedFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.postMenuFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.handedOutFingerprints
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.openExternallyFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.postStatsFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.profileKarmaFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.profileSectionFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.profileSectionTitleFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.replyAskedFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.saveButtonFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.sheetTapFingerprints
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.threadNoticeFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.toolbarFilledFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.toolbarNamedFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.toolbarSortFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.votingChipFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.profile.profileChipsDressedFingerprint
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Where the chip that leaves a mirrored profile is wired. */
private const val PROFILE_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredProfile;"

private const val SETTLE_CHIPS_METHOD =
    "settleChips(Ljava/lang/Object;Ljava/lang/String;)V"

/** Where a feed row of every shape is settled, since the six do not share their buttons. */
private const val ROWS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredRows;"

private const val SETTLE_ROW_METHOD = "settleRow(Ljava/lang/Object;Lxa/d;)V"

private const val DRAWS_AS_A_MIRROR_METHOD = "drawsAsAMirror(Lxa/d;)Z"

private const val SAYS_NOTHING_METHOD = "saysNothingOfItsOwn(Lxa/d;)Z"

private const val SETTLE_STATS_METHOD = "settleStats(Ljava/lang/Object;Lxa/d;)V"

private const val BANNER_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredWords;"

private const val WORDING_METHOD =
    "wording(Lya/c;Ljava/lang/String;)Ljava/lang/String;"

private const val CHIPS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredChips;"

private const val SETTLE_CHIP_METHOD = "settle(Ljava/lang/Object;Lxa/d;)V"

private const val SETTLE_SAVE_METHOD = "settleSave(Ljava/lang/Object;Lxa/d;)V"

private const val VIEWS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredViews;"

private const val SETTLE_REPLY_METHOD =
    "settleReplyFab(Ljava/lang/Object;Ljava/lang/Object;)V"

private const val DECLINES_REPLY_METHOD = "declinesReply(Ljava/lang/Object;)Z"

private const val SETTLE_SORT_LABEL_METHOD = "settleSortLabel(Ljava/lang/Object;)V"

private const val SETTLE_BADGE_METHOD = "settleBadge(Ljava/lang/Object;Lxa/d;)Z"

private const val SETTLE_COMMENT_ACTIONS_METHOD =
    "settleCommentActions(Ljava/lang/Object;Lxa/d;)V"

private const val MENUS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredMenus;"

private const val TIDY_MENU_METHOD = "settle(Ljava/lang/Object;Landroid/view/View;)V"

/** What hides them before anything is measured, so the sheet never has to be corrected. */
private const val SETTLE_ROWS_METHOD = "settleRows(Ljava/lang/Object;)V"

private const val DECLINES_METHOD = "declines(Ljava/lang/Object;Ljava/lang/String;)Z"

private const val DECLINES_SECTION_METHOD =
    "declinesSection(Ljava/lang/Object;Ljava/lang/String;)Z"

private const val DECLINES_SORT_METHOD =
    "declinesSort(Ljava/lang/Object;Ljava/lang/String;)Z"

/** The sheet that orders a thread's comments. */
private const val COMMENT_SORT_CLASS = "Lt9/u;"

/** Sync's own closing of a sheet, inherited by every one of them from `Ls9/f;`. */
private const val CLOSE_SHEET = "x3()V"

private const val FEED_PREFIX_METHOD = "feedPrefix(Lxa/d;)Ljava/lang/String;"

private const val KARMA_WORD_METHOD = "karmaWord()Ljava/lang/String;"

/** What shortens the number in front of it, which Sync writes out in full. */
private const val FOLLOWER_COUNT_METHOD = "followerCount(I)Ljava/lang/String;"

private const val STRING_BUILDER = "Ljava/lang/StringBuilder;"

private const val SCORE_WORD_METHOD = "scoreWord(Lxa/d;)Ljava/lang/String;"

private const val HIDDEN_WORD_METHOD = "hiddenWord(Lxa/d;)Ljava/lang/String;"

/** What answers it, so that a score left out does not leave a bullet standing alone. */
private const val DELIMITER_WORD_METHOD = "delimiterWord(Lxa/d;)Ljava/lang/String;"

private fun optionSays(context: BytecodePatchContext): String =
    context.mutableClassDefBy(SELECTION_OPTION_CLASS).methods
        .firstOrNull { method ->
            method.parameters.isEmpty() &&
                    method.returnType == "Ljava/lang/String;" &&
                    method.name != "toString"
        }
        ?.name
        ?: throw PatchException("A row of a sheet will not say what it is")

/** The field Sync binds the floating reply button to, which the minifier left named. */
private const val THE_FAB_FIELD = "mFab"

private const val ARCHIVED_BADGE_METHOD = "archivedBadge(Lxa/d;)Z"

private const val LOCKED_BADGE_METHOD = "lockedBadge(Lxa/d;)Z"

/** Sync's post and comment model. */
private const val POST_CLASS = "Lxa/d;"

/** What Sync asks a post to decide whether to badge it as archived, and as locked. */
private const val POST_IS_ARCHIVED = "d"

private const val POST_IS_LOCKED = "m0"

/** What binds those rows, and so the point at which they exist to be read. */
private const val BUTTER_KNIFE = "Lbutterknife/ButterKnife;"

/** What Sync writes in front of a feed's name. */
private const val A_SUBREDDIT = "r/"

/** What Sync calls the number under a profile's name. */
private const val KARMA = " karma"

/** What Sync calls a comment's score, which is what the wording hook is found by. */
private const val POINTS = " point"

/** The accessor the score is read through, which names the model being drawn. */
private const val READS_THE_SCORE = "L0"

/** What Sync writes where a score is not to be shown. */
private const val SCORE_HIDDEN = "[score hidden]"

/** What Sync writes in front of a score where *Delimit comment scores* is on. */
private const val DELIMITER = "\u2022 "

/** The accessor asked whether a score is hidden, which names the model being drawn. */
private const val ASKS_IF_HIDDEN = "M0"

private const val ARCHIVED_NOTICE =
    "This is an archived post.\nYou will not be able to vote or comment"

/** Everything handed out goes through one place, which asks every mirror in turn. */
private const val OUTWARDS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredOutwards;"

private const val OUTWARDS_TEXT_METHOD =
    "outwards(Ljava/lang/String;)Ljava/lang/String;"

private const val TO_THE_INSTANCE_METHOD =
    "outwardsToTheInstance(Ljava/lang/String;)Ljava/lang/String;"

private const val OUTWARDS_CHARS_METHOD =
    "outwards(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;"

/**
 * Everything a mirrored post changes about Sync's own views.
 *
 * <p>**Shared, because a mirror is a mirror.** Every one of these hooks answers through the
 * `Mirrored*` extension classes, which ask what service a post came from rather than assuming
 * one — so none of it is Instagram's or X's. It lived inside the Instagram patch all the same,
 * which meant a build carrying only the X mirror had none of it: measured in the dex, a build
 * with `Read X posts in Sync` alone held **no** call site for the chip, the toolbar, or the
 * menus, and two for the rows. On a device that is a mirrored post drawn with
 * `0 points • 0 comments`, an `r/` in front of an account's name, arrows where a heart belongs,
 * a sort button that cannot sort, and menu entries that answer with a 404.
 *
 * <p>It has no name, and is not offered on its own; both mirrors depend on it.
 */
internal val mirroredViewsPatch = bytecodePatch(
    description = "Draws a post mirrored from another service as that service's own.",
) {
    compatibleWith(*SyncForRedditCompatible)

    dependsOn(sharedExtensionPatch)

    execute {
        requireExtensionMethods(
            "$OUTWARDS_CLASS_DESCRIPTOR->$OUTWARDS_TEXT_METHOD",
            "$OUTWARDS_CLASS_DESCRIPTOR->$OUTWARDS_CHARS_METHOD",
            "$OUTWARDS_CLASS_DESCRIPTOR->$TO_THE_INSTANCE_METHOD",
            "$PROFILE_CLASS_DESCRIPTOR->$SETTLE_CHIPS_METHOD",
            "$ROWS_CLASS_DESCRIPTOR->$SETTLE_ROW_METHOD",
            "$ROWS_CLASS_DESCRIPTOR->$DRAWS_AS_A_MIRROR_METHOD",
            "$ROWS_CLASS_DESCRIPTOR->$SAYS_NOTHING_METHOD",
            "$ROWS_CLASS_DESCRIPTOR->$SETTLE_STATS_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$SCORE_WORD_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$FEED_PREFIX_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$KARMA_WORD_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$FOLLOWER_COUNT_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$HIDDEN_WORD_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$DELIMITER_WORD_METHOD",
            "$MENUS_CLASS_DESCRIPTOR->$DECLINES_METHOD",
            "$MENUS_CLASS_DESCRIPTOR->$TIDY_MENU_METHOD",
            "$MENUS_CLASS_DESCRIPTOR->$SETTLE_ROWS_METHOD",
            "$MENUS_CLASS_DESCRIPTOR->$DECLINES_SORT_METHOD",
            "$MENUS_CLASS_DESCRIPTOR->$DECLINES_SECTION_METHOD",
            "$CHIPS_CLASS_DESCRIPTOR->$SETTLE_CHIP_METHOD",
            "$CHIPS_CLASS_DESCRIPTOR->$SETTLE_SAVE_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$SETTLE_REPLY_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$DECLINES_REPLY_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$SETTLE_SORT_LABEL_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$SETTLE_BADGE_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$SETTLE_COMMENT_ACTIONS_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$ARCHIVED_BADGE_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$LOCKED_BADGE_METHOD",
            "$BANNER_CLASS_DESCRIPTOR->$WORDING_METHOD",
        )

        // What a mirrored post cannot do, taken out of both kinds of menu Sync has. A sheet's
        // entry is answered as it is tapped and the reader told why; a row in the post's own
        // menu, which is a layout, is simply not drawn.
        val rowSays = optionSays(this)
        sheetTapFingerprints.forEach { fingerprint ->
            fingerprint.method.apply {
                val registers = implementation!!.registerCount
                if (registers < 3) {
                    throw PatchException("A sheet answers a tap with no register to borrow")
                }
                val sheet = registers - 2
                val row = registers - 1
                if (row > 15) {
                    throw PatchException("The row is in v$row, which a call cannot reach")
                }
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-virtual { v$row }, $SELECTION_OPTION_CLASS->$rowSays()Ljava/lang/String;
                        move-result-object v0
                        invoke-static { v$sheet, v0 }, $MENUS_CLASS_DESCRIPTOR->$DECLINES_METHOD
                        move-result v0
                        if-eqz v0, :sync
                        return-void
                    """,
                    ExternalLabel("sync", getInstruction(0)),
                )
            }
        }

        // And which part of a profile to show, where a mirrored account has no comments of its
        // own: the instance knows its posts and nothing about comments it left elsewhere, so
        // that entry answered with `Error loading page: 404`. Its own sheet rather than the
        // list above, so the word `Comments` can never decline an entry in another one.
        if (profileSectionTitleFingerprint.method.definingClass != PROFILE_SECTION_CLASS) {
            throw PatchException("$PROFILE_SECTION_CLASS is not the profile's section sheet")
        }
        profileSectionFingerprint.method.apply {
            val registers = implementation!!.registerCount
            val sheet = registers - 2
            val row = registers - 1
            if (row > 15) {
                throw PatchException("The row is in v$row, which a call cannot reach")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { v$row }, $SELECTION_OPTION_CLASS->$rowSays()Ljava/lang/String;
                    move-result-object v0
                    invoke-static { v$sheet, v0 }, $MENUS_CLASS_DESCRIPTOR->$DECLINES_SECTION_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }

        // And the order of the comments, which on a mirror is not a choice.
        if (commentSortTitleFingerprint.method.definingClass != COMMENT_SORT_CLASS) {
            throw PatchException("$COMMENT_SORT_CLASS is not the sheet that orders comments")
        }
        commentSortFingerprint.method.apply {
            val registers = implementation!!.registerCount
            val sheet = registers - 2
            val row = registers - 1
            if (row > 15) {
                throw PatchException("The row is in v$row, which a call cannot reach")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { v$row }, $SELECTION_OPTION_CLASS->$rowSays()Ljava/lang/String;
                    move-result-object v0
                    invoke-static { v$sheet, v0 }, $MENUS_CLASS_DESCRIPTOR->$DECLINES_SORT_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    invoke-virtual { v$sheet }, $COMMENT_SORT_CLASS->$CLOSE_SHEET
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }

        // And the post's own menu, which is a layout: a row that cannot work is not drawn at
        // all. At the top, where `p1` is still the view that was handed in — it is reused as a
        // scratch local two instructions later, which once handed a patch the wrong object.
        postMenuFingerprint.method.apply {
            addInstructions(
                0,
                "invoke-static { p0, p1 }, $MENUS_CLASS_DESCRIPTOR->$TIDY_MENU_METHOD",
            )

            // And again, synchronously, the moment ButterKnife has bound the rows — before
            // anything has been measured. Hiding a row after that leaves Material settling the
            // sheet to the height it no longer has, so the menu opened tall and snapped down a
            // moment later. Every word this matches on is in the layout, under `rowTitle`, so
            // the rows can be read here; the feed row, whose words are written in code, is
            // reached by its field name instead. The deferred call above then finds its work
            // already done and only renames the author's row, which changes no heights.
            val bound = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_STATIC &&
                        getReference<MethodReference>()?.definingClass == BUTTER_KNIFE
            }
            addInstructions(
                bound + 1,
                "invoke-static { p0 }, $MENUS_CLASS_DESCRIPTOR->$SETTLE_ROWS_METHOD",
            )
        }

        // Every shape of feed row, settled where its description is written. That is the one
        // view all six holders bind and it is handed the post, so it is the way to reach a row
        // without knowing which of the six it is — the vote, save and reply buttons are
        // different classes on a card from the ones on a simple row, which is why the earlier
        // work reached only three of the six.
        //
        // The last of the five parameters is what decides whether Sync writes the score and the
        // comment count into the description at all: it is handed straight through to the
        // builder, where one `if-eqz` skips the line break, the score, the bullet and the count
        // together. Answering it is the whole of taking `0 points • 0 comments` off a mirror.
        postDescriptionFingerprint.method.apply {
            // **An instance method keeps `this` in a register of its own**, in front of the
            // parameters, and `parameters` does not count it — so the first register is one
            // lower than it is on a static. Reading it as a static put the flag at v14 of 14
            // and the class would not verify, which takes down every feed there is.
            val writes = implementation!!.registerCount - parameters.size - 1
            val post = writes + 1
            // The third parameter gates the subreddit and the fifth the counts. Both are handed
            // straight to the builder, where each is read in exactly one place.
            val feed = writes + 3
            val counts = writes + 5
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { v$writes, v$post }, $ROWS_CLASS_DESCRIPTOR->$SETTLE_ROW_METHOD
                    invoke-static { v$post }, $ROWS_CLASS_DESCRIPTOR->$DRAWS_AS_A_MIRROR_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    const/4 v$feed, 0x0
                    invoke-static { v$post }, $ROWS_CLASS_DESCRIPTOR->$SAYS_NOTHING_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    const/4 v$counts, 0x0
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }

        // And the view a card or a slide keeps its counts in, which is not the description. It
        // is written last, so this goes in front of the return rather than at the top: the
        // words are read back and corrected, and there is only one return and nothing branching
        // to it.
        postStatsFingerprint.method.apply {
            val writes = implementation!!.registerCount - parameters.size - 1
            val returns = indexOfFirstInstructionOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructions(
                returns,
                "invoke-static { v$writes, v${writes + 2} }, " +
                        "$ROWS_CLASS_DESCRIPTOR->$SETTLE_STATS_METHOD",
            )
        }

        // And the chip that leaves a mirrored profile, wired as the row is dressed. At the
        // top, because `p1` is overwritten with the section chip's own text a few instructions
        // in; the row is dressed again on every change of sort, so this runs more than once.
        profileChipsDressedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $PROFILE_CLASS_DESCRIPTOR->$SETTLE_CHIPS_METHOD",
        )

        // And the `r/` a feed row writes in front of the name, which on a mirror is an
        // Instagram account rather than a subreddit.
        postHeaderFeedFingerprint.method.apply {
            val says = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == A_SUBREDDIT
            }
            val into = (getInstruction(says) as OneRegisterInstruction).registerA
            // The third parameter is the post. A static method keeps its parameters in the
            // registers above its locals, so they begin where the locals end.
            val post = implementation!!.registerCount - parameters.size + 2
            addInstructions(
                says + 1,
                "invoke-static/range { v$post .. v$post }, " +
                        "$BANNER_CLASS_DESCRIPTOR->$FEED_PREFIX_METHOD\n" +
                        "move-result-object v$into",
            )
        }

        // And the thread's own sheet, where Reply is the one thing that cannot work.
        commentActionsFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $MENUS_CLASS_DESCRIPTOR->$TIDY_MENU_METHOD",
        )

        // And `karma` under a profile's name, which an Instagram account has none of.
        profileKarmaFingerprint.method.apply {
            val says = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == KARMA
            }
            val into = (getInstruction(says) as OneRegisterInstruction).registerA
            addInstructions(
                says + 1,
                "invoke-static { }, $BANNER_CLASS_DESCRIPTOR->$KARMA_WORD_METHOD\n" +
                        "move-result-object v$into",
            )

            // And the number in front of it, which this method appends raw. Right for karma
            // and unreadable for followers, so it is handed to Sync's own formatter first and
            // appended as a string instead. The register the count arrived in is written over,
            // since the method has none to spare — nothing reads it as a number afterwards.
            val appends = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_VIRTUAL &&
                        getReference<MethodReference>()?.let {
                            it.definingClass == STRING_BUILDER &&
                                    it.name == "append" &&
                                    it.parameterTypes.singleOrNull() == "I"
                        } == true
            }
            val builder = (getInstruction(appends) as FiveRegisterInstruction).registerC
            val count = (getInstruction(appends) as FiveRegisterInstruction).registerD
            replaceInstruction(
                appends,
                "invoke-virtual { v$builder, v$count }, " +
                        "$STRING_BUILDER->append(Ljava/lang/String;)$STRING_BUILDER",
            )
            addInstructions(
                appends,
                "invoke-static { v$count }, " +
                        "$BANNER_CLASS_DESCRIPTOR->$FOLLOWER_COUNT_METHOD\n" +
                        "move-result-object v$count",
            )
        }

        // The chip under a mirrored post, which should not look like something to press.
        // **At index 0, not before the return.** By the end of this method the register the
        // post arrived in holds a `Drawable`, so a call placed there is handed one where a post
        // is declared — which fails verification and takes the app down the moment any feed is
        // drawn, not at patch time. The extension defers its own work by a frame instead.
        votingChipFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $CHIPS_CLASS_DESCRIPTOR->$SETTLE_CHIP_METHOD",
        )

        // The button that floats over the comments asking for a reply — the most inviting
        // control in the thread, for a reply that has nowhere to go. Taken away the moment it
        // is bound, which is the first point at which it exists: the thread was set while the
        // fragment was being created, so there is nothing to wait for.
        commentsBindingFingerprint.method.apply {
            val bound = indexOfFirstInstructionOrThrow {
                opcode == Opcode.IPUT_OBJECT &&
                    getReference<FieldReference>()?.name == THE_FAB_FIELD
            }
            val assignment = getInstruction<TwoRegisterInstruction>(bound)
            val fab = assignment.registerA
            val comments = assignment.registerB
            if (fab > 15 || comments > 15) {
                throw PatchException("The button is in v$fab, which a call cannot reach")
            }
            addInstructions(
                bound + 1,
                "invoke-static { v$comments, v$fab }, " +
                    "$VIEWS_CLASS_DESCRIPTOR->$SETTLE_REPLY_METHOD",
            )
        }

        // And the asking itself answered, since the navigation bar along the bottom raises the
        // same event from a view built somewhere else entirely.
        //
        // **The answer goes in `p1`, not `v0`.** The method holds two registers, so `v0` *is*
        // `p0` — writing a boolean there replaces the fragment itself and the class will not
        // verify. `p1` is the event, which Sync overwrites with its own first result two
        // instructions later, so it is free.
        replyAskedFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $VIEWS_CLASS_DESCRIPTOR->$DECLINES_REPLY_METHOD
                    move-result p1
                    if-eqz p1, :sync
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }

        // The badges that follow the title. A mirrored post is marked locked and archived to
        // make Sync withhold voting, and then says so beside its own title — about a post that
        // nothing archived and nothing locked.
        //
        // **Each question is replaced, rather than the drawing skipped.** The method draws the
        // title first and the badges after, so a guard would have to sit between them — and the
        // branch that reaches that point is adjusted past whatever is inserted there, so a
        // guard put in the middle is jumped straight over. A call of the same shape in place of
        // the question leaves every branch exactly where it was.
        postBadgesFingerprint.method.apply {
            for ((asks, answer) in listOf(
                POST_IS_ARCHIVED to ARCHIVED_BADGE_METHOD,
                POST_IS_LOCKED to LOCKED_BADGE_METHOD,
            )) {
                val question = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                        getReference<MethodReference>()?.let {
                            it.definingClass == POST_CLASS && it.name == asks
                        } == true
                }
                val post = getInstruction<FiveRegisterInstruction>(question).registerC
                replaceInstruction(
                    question,
                    "invoke-static { v$post }, $VIEWS_CLASS_DESCRIPTOR->$answer",
                )
            }
        }

        // The badge drawn over the picture, which on a mirrored video reads "reddit" — the
        // price of handing the video to Sync under Reddit's own host so that it is played
        // rather than drawn as a link. At the top, before any of Sync's own tests.
        mediaBadgeFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $VIEWS_CLASS_DESCRIPTOR->$SETTLE_BADGE_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }

        // The strip of buttons under a comment, which offers a vote, a save and a reply that
        // a mirror cannot carry.
        commentRowFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, " +
                "$VIEWS_CLASS_DESCRIPTOR->$SETTLE_COMMENT_ACTIONS_METHOD",
        )

        // The line under a feed's name saying how it is sorted, which above a mirrored post's
        // comments said "Top" — an order Instagram does not answer in. Every method that
        // writes the toolbar is covered, since any of them may be the last to run: a thread
        // says the feed it was opened from until its post arrives and is renamed afterwards.
        for (fills in listOf(
            toolbarFilledFingerprint,
            toolbarSortFingerprint,
            toolbarNamedFingerprint,
        )) {
            fills.method.addInstructions(
                0,
                "invoke-static { p0 }, $VIEWS_CLASS_DESCRIPTOR->$SETTLE_SORT_LABEL_METHOD",
            )
        }

        // And the save beside it, which Reddit stores against the account and so cannot hold.
        saveButtonFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $CHIPS_CLASS_DESCRIPTOR->$SETTLE_SAVE_METHOD",
        )

        // The strip above the post, which says a mirrored one is archived. True about what the
        // reader cannot do and wrong about why, so the words are answered with the post in hand
        // and anything genuinely archived keeps Sync's own.
        threadNoticeFingerprint.method.apply {
            val says = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == ARCHIVED_NOTICE
            }
            val into = (getInstruction(says) as OneRegisterInstruction).registerA
            val thread = implementation!!.registerCount - parameters.size
            if (into != thread) {
                throw PatchException(
                    "The notice is built in v$into rather than over the thread in v$thread, " +
                            "so this no longer needs to keep it and the registers should be read " +
                            "again",
                )
            }

            // **The words are written over the thread's own register.** `const-string` here
            // targets the very register the thread arrived in, so a call placed after it is
            // handed the string twice and the class fails to verify — which takes the app down
            // the moment a thread is opened, not at patch time. The thread is copied into a
            // local that the branch just above has finished with, and the call reads that.
            val kept = 0
            addInstructions(says, "move-object v$kept, v$thread")
            val written = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == ARCHIVED_NOTICE
            }
            addInstructions(
                written + 1,
                "invoke-static { v$kept, v$into }, " +
                        "$BANNER_CLASS_DESCRIPTOR->$WORDING_METHOD\n" +
                        "move-result-object v$into",
            )
        }

        // A comment's score is written as "points", and a mirrored one carries likes. The same
        // method also writes what stands in where a score is not shown, which is where a
        // mirrored comment ends up when the instance has no session to read likes with.
        commentScoreFingerprint.method.apply {
            val hidden = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == SCORE_HIDDEN
            }
            val saidInstead = (getInstruction(hidden) as OneRegisterInstruction).registerA
            val about = (hidden downTo 0).firstNotNullOfOrNull { at ->
                val instruction = getInstruction(at)
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    instruction.getReference<MethodReference>()?.name == ASKS_IF_HIDDEN
                ) {
                    (instruction as RegisterRangeInstruction).startRegister
                } else {
                    null
                }
            } ?: throw PatchException("Nothing asks whether the score is hidden")
            addInstructions(
                hidden + 1,
                "invoke-static/range { v$about .. v$about }, " +
                        "$BANNER_CLASS_DESCRIPTOR->$HIDDEN_WORD_METHOD\n" +
                        "move-result-object v$saidInstead",
            )
        }

        // And the bullet Sync writes in front of that score, which must go wherever the score
        // does. `Delimit comment scores` puts one there, and a mirrored comment with no likes
        // to show read `@name •  • 1h` — a bullet with nothing after it. Written over rather
        // than skipped, so the branch that already skips it when the setting is off stays
        // pointed exactly where it was.
        commentScoreFingerprint.method.apply {
            val delimits = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == DELIMITER
            }
            val into = (getInstruction(delimits) as OneRegisterInstruction).registerA
            val about = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                        getReference<MethodReference>()?.name == ASKS_IF_HIDDEN
            }.let { (getInstruction(it) as RegisterRangeInstruction).startRegister }
            addInstructions(
                delimits + 1,
                "invoke-static/range { v$about .. v$about }, " +
                        "$BANNER_CLASS_DESCRIPTOR->$DELIMITER_WORD_METHOD\n" +
                        "move-result-object v$into",
            )
        }

        commentScoreFingerprint.method.apply {
            val says = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == POINTS
            }
            // The model being drawn, taken from the instruction that reads its score rather
            // than from the parameters: the method is handed both the comment and its parent
            // and nothing says which way round they come.
            val drawn = (says downTo 0).firstNotNullOfOrNull { at ->
                val instruction = getInstruction(at)
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    instruction.getReference<MethodReference>()?.name == READS_THE_SCORE
                ) {
                    (instruction as RegisterRangeInstruction).startRegister
                } else {
                    null
                }
            } ?: throw PatchException("Nothing reads the score before it is written")

            val into = (getInstruction(says) as OneRegisterInstruction).registerA
            // Range form, since the model sits well above v15 in a method of this size.
            addInstructions(
                says + 1,
                "invoke-static/range { v$drawn .. v$drawn }, " +
                        "$BANNER_CLASS_DESCRIPTOR->$SCORE_WORD_METHOD\n" +
                        "move-result-object v$into",
            )
        }

        // And the way out of the app, which *Open in browser* reaches. Rewritten rather than
        // blocked: an Instagram address handed over with no package named is taken by
        // Instagram's own app where it is installed, which is what the reader wanted.
        openExternallyFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $OUTWARDS_CLASS_DESCRIPTOR->$TO_THE_INSTANCE_METHOD
                move-result-object p1
            """,
        )

        // And the other way: an address of ours names a post Reddit has never had, so it is
        // useless to whoever it is sent to. Every way Sync hands one out gets Instagram's own
        // address instead.
        handedOutFingerprints.forEach { (fingerprint, texts) ->
            val method = fingerprint.method
            val chars = method.parameters.map { it.type == "Ljava/lang/CharSequence;" }
            method.addInstructions(
                0,
                texts.joinToString("\n") { nth ->
                    val call = if (chars[nth]) OUTWARDS_CHARS_METHOD else OUTWARDS_TEXT_METHOD
                    """
                        invoke-static { p$nth }, $OUTWARDS_CLASS_DESCRIPTOR->$call
                        move-result-object p$nth
                    """
                },
            )
        }
    }
}
