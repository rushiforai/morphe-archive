// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.blockedusers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * Flattens a comment tree into the thread's rows. A comment whose author is blocked is left out with its replies while
 * BaconReader's "Hide Blocked User comments" (Preferences.getHideBlockedUserComments) is on.
 */
internal object ThreadManagerFlattenRepliesFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/data/ThreadManager;",
    name = "flattenReplies",
    returnType = "I",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Lcom/onelouder/baconreader/Preferences;",
            name = "getHideBlockedUserComments",
        ),
    ),
)

/** Draws a comment's row: its author line, its text (body_html) and its awards. */
internal object CommentHolderUpdateViewFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/CommentHolder;",
    name = "updateView",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/reddit/Comment;", "I", "I", "Z", "Z", "Ljava/lang/Object;"),
)
