// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.embedcommentimages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val COMMENT_HOLDER_CLASS_DESCRIPTOR = "Lcom/onelouder/baconreader/adapters/CommentHolder;"

internal object HandleGifLinkInCommentFingerprint : Fingerprint(
    definingClass = COMMENT_HOLDER_CLASS_DESCRIPTOR,
    name = "handleGifLinkInComment",
    returnType = "V",
)

/** Sets the touch listener of the comment body: this.commentBody, then setOnTouchListener. */
internal object CommentHolderConstructorFingerprint : Fingerprint(
    definingClass = COMMENT_HOLDER_CLASS_DESCRIPTOR,
    name = "<init>",
    filters = listOf(
        fieldAccess(name = "commentBody", opcode = Opcode.IGET_OBJECT),
        methodCall(name = "setOnTouchListener", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterWithin(4)),
    ),
)

internal object CommentHolderUpdateViewFingerprint : Fingerprint(
    definingClass = COMMENT_HOLDER_CLASS_DESCRIPTOR,
    name = "updateView",
    returnType = "V",
    filters = listOf(setText("Landroid/widget/TextView\$BufferType;")),
)

internal object DetailLinkFragmentUpdateSelftextFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/DetailLinkFragment;",
    name = "updateSelftext",
    returnType = "V",
    filters = listOf(setText()),
)

/** In card mode, the post text is shown by this list adapter, in rows of about 1000 characters. */
internal object SelftextAdapterGetViewFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/SelftextAdapter;",
    name = "getView",
    returnType = "Landroid/view/View;",
    filters = listOf(setText()),
)

/** Image, GIF and video posts: shows their text under the media, in an ExpandableTextView. */
internal object PostMediaHandlerConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/PostMediaHandler;",
    name = "<init>",
    filters = listOf(setText(textViewClass = "Lcom/onelouder/baconreader/ExpandableTextView;")),
)

/** A Reddit gallery's viewer offers to download the image it shows on a long press ("Download this media file?"). */
internal object RedditGalleryViewerHandleCurrentItemSavingFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/reddit_gallery/RedditGalleryViewer;",
    name = "handleCurrentItemSaving",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(setOnLongClickListener()),
)

/** An Imgur album's viewer offers to download the image or video it shows on a long press. */
internal object ImgurGalleryViewerHandleCurrentItemSavingFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/imgur_gallery/ImgurGalleryViewer;",
    name = "handleCurrentItemSaving",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/view/View;"),
    filters = listOf(setOnLongClickListener()),
)

private fun setOnLongClickListener() = methodCall(
    opcode = Opcode.INVOKE_VIRTUAL,
    name = "setOnLongClickListener",
    parameters = listOf("Landroid/view/View\$OnLongClickListener;"),
)

/**
 * TextView.setText(CharSequence[, BufferType]).
 *
 * @param bufferTypeParameter The type of the second parameter, or null for setText(CharSequence).
 * @param textViewClass The class of the TextView, or null for any.
 */
private fun setText(bufferTypeParameter: String? = null, textViewClass: String? = null) = methodCall(
    opcode = Opcode.INVOKE_VIRTUAL,
    definingClass = textViewClass,
    name = "setText",
    parameters = listOfNotNull("Ljava/lang/CharSequence;", bufferTypeParameter),
)
